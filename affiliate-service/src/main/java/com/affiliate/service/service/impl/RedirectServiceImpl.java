package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.RedirectRequest;
import com.affiliate.service.dto.response.RedirectChainIssue;
import com.affiliate.service.dto.response.RedirectResponse;
import com.affiliate.service.entity.Redirect;
import com.affiliate.service.entity.RedirectType;
import com.affiliate.service.exception.InvalidRedirectException;
import com.affiliate.service.exception.RedirectAlreadyExistsException;
import com.affiliate.service.exception.RedirectNotFoundException;
import com.affiliate.service.mapper.RedirectMapper;
import com.affiliate.service.repository.RedirectRepository;
import com.affiliate.service.service.RedirectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RedirectServiceImpl implements RedirectService {

    private static final int MAX_CHAIN_DEPTH = 10;

    private final RedirectRepository redirectRepository;
    private final RedirectMapper redirectMapper;

    @Override
    public RedirectResponse createRedirect(RedirectRequest request) {
        String sourcePath = normalizePath(request.sourcePath());
        String targetPath = normalizePath(request.targetPath());

        validateNotSelfRedirect(sourcePath, targetPath);

        if (redirectRepository.existsBySourcePath(sourcePath)) {
            throw new RedirectAlreadyExistsException(sourcePath);
        }
        validateNoChain(sourcePath, targetPath, null);

        Redirect redirect = Redirect.builder()
                .sourcePath(sourcePath)
                .targetPath(targetPath)
                .redirectType(request.redirectType() != null ? request.redirectType() : RedirectType.PERMANENT_301)
                .active(request.active() == null || request.active())
                .hitCount(0)
                .build();

        return redirectMapper.toResponse(redirectRepository.save(redirect));
    }

    @Override
    public RedirectResponse updateRedirect(UUID id, RedirectRequest request) {
        Redirect redirect = findRedirectOrThrow(id);

        String sourcePath = normalizePath(request.sourcePath());
        String targetPath = normalizePath(request.targetPath());

        validateNotSelfRedirect(sourcePath, targetPath);

        if (!sourcePath.equals(redirect.getSourcePath())
                && redirectRepository.findBySourcePath(sourcePath)
                        .filter(existing -> !existing.getId().equals(id))
                        .isPresent()) {
            throw new RedirectAlreadyExistsException(sourcePath);
        }
        validateNoChain(sourcePath, targetPath, id);

        redirect.setSourcePath(sourcePath);
        redirect.setTargetPath(targetPath);
        redirect.setRedirectType(request.redirectType() != null ? request.redirectType() : redirect.getRedirectType());
        if (request.active() != null) {
            redirect.setActive(request.active());
        }

        return redirectMapper.toResponse(redirectRepository.save(redirect));
    }

    @Override
    public void deleteRedirect(UUID id) {
        Redirect redirect = findRedirectOrThrow(id);
        redirectRepository.delete(redirect);
    }

    @Override
    @Transactional(readOnly = true)
    public RedirectResponse getRedirect(UUID id) {
        return redirectMapper.toResponse(findRedirectOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RedirectResponse> listRedirects(Pageable pageable) {
        return redirectRepository.findAll(pageable).map(redirectMapper::toResponse);
    }

    // The runtime lookup a public-facing middleware calls per request - resolves
    // an incoming path to its target and records a hit. Only active redirects
    // resolve; a disabled redirect behaves as if it doesn't exist.
    @Override
    public RedirectResponse resolveRedirect(String sourcePath) {
        String normalized = normalizePath(sourcePath);
        Redirect redirect = redirectRepository.findBySourcePath(normalized)
                .filter(Redirect::isActive)
                .orElseThrow(() -> new RedirectNotFoundException(normalized));

        redirect.setHitCount(redirect.getHitCount() + 1);
        return redirectMapper.toResponse(redirectRepository.save(redirect));
    }

    // Walks every redirect's target forward looking for a hop that is itself
    // another redirect's source. Chain creation is already blocked at
    // create/update time (validateNoChain) - this exists to surface chains that
    // slipped in some other way (e.g. direct data load/migration) so they can be
    // cleaned up.
    @Override
    @Transactional(readOnly = true)
    public List<RedirectChainIssue> detectRedirectChains() {
        List<Redirect> all = redirectRepository.findAll();
        List<RedirectChainIssue> issues = new ArrayList<>();

        for (Redirect redirect : all) {
            if (!redirect.isActive()) {
                continue;
            }
            List<String> chain = new ArrayList<>();
            chain.add(redirect.getSourcePath());
            chain.add(redirect.getTargetPath());

            Set<String> visited = new LinkedHashSet<>(chain);
            String currentTarget = redirect.getTargetPath();
            for (int depth = 0; depth < MAX_CHAIN_DEPTH; depth++) {
                String next = currentTarget;
                Optional<Redirect> nextHop = redirectRepository.findBySourcePath(next).filter(Redirect::isActive);
                if (nextHop.isEmpty()) {
                    break;
                }
                String nextTarget = nextHop.get().getTargetPath();
                if (!visited.add(nextTarget)) {
                    chain.add(nextTarget + " (cycle)");
                    break;
                }
                chain.add(nextTarget);
                currentTarget = nextTarget;
            }

            if (chain.size() > 2) {
                issues.add(new RedirectChainIssue(redirect.getSourcePath(), chain));
            }
        }

        return issues;
    }

    private void validateNotSelfRedirect(String sourcePath, String targetPath) {
        if (sourcePath.equalsIgnoreCase(targetPath)) {
            throw new InvalidRedirectException("sourcePath and targetPath must differ ('" + sourcePath + "')");
        }
    }

    // Blocks the two ways a new redirect could immediately create a chain:
    // its target is already someone else's source (S -> T -> X), or its source
    // is already someone else's target (Y -> S -> T).
    private void validateNoChain(String sourcePath, String targetPath, UUID excludingId) {
        redirectRepository.findBySourcePath(targetPath)
                .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                .ifPresent(existing -> {
                    throw new InvalidRedirectException("targetPath '" + targetPath + "' is itself the source of "
                            + "another redirect ('" + existing.getTargetPath() + "'); this would create a redirect chain");
                });

        redirectRepository.findByTargetPath(sourcePath).stream()
                .filter(existing -> excludingId == null || !existing.getId().equals(excludingId))
                .findFirst()
                .ifPresent(existing -> {
                    throw new InvalidRedirectException("sourcePath '" + sourcePath + "' is itself the target of "
                            + "another redirect ('" + existing.getSourcePath() + "'); this would create a redirect chain");
                });
    }

    private String normalizePath(String path) {
        String trimmed = path.trim();
        String withLeadingSlash = trimmed.startsWith("/") ? trimmed : "/" + trimmed;
        return withLeadingSlash.length() > 1 && withLeadingSlash.endsWith("/")
                ? withLeadingSlash.substring(0, withLeadingSlash.length() - 1)
                : withLeadingSlash;
    }

    private Redirect findRedirectOrThrow(UUID id) {
        return redirectRepository.findById(id)
                .orElseThrow(() -> new RedirectNotFoundException(id));
    }
}
