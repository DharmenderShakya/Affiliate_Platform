package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.MediaFolderRequest;
import com.affiliate.service.dto.response.MediaFolderResponse;
import com.affiliate.service.entity.MediaFolder;
import com.affiliate.service.exception.InvalidMediaException;
import com.affiliate.service.exception.MediaFolderAlreadyExistsException;
import com.affiliate.service.exception.MediaFolderNotFoundException;
import com.affiliate.service.mapper.MediaFolderMapper;
import com.affiliate.service.repository.MediaFolderRepository;
import com.affiliate.service.service.MediaFolderService;
import com.affiliate.service.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MediaFolderServiceImpl implements MediaFolderService {

    private final MediaFolderRepository mediaFolderRepository;
    private final MediaFolderMapper mediaFolderMapper;

    @Override
    public MediaFolderResponse createFolder(MediaFolderRequest request) {
        MediaFolder parent = resolveParent(request.parentFolderId());
        String folderPath = buildFolderPath(parent, request.folderName());
        if (mediaFolderRepository.existsByFolderPath(folderPath)) {
            throw new MediaFolderAlreadyExistsException(folderPath);
        }

        MediaFolder folder = MediaFolder.builder()
                .folderName(request.folderName().trim())
                .folderPath(folderPath)
                .parentFolder(parent)
                .active(request.active() == null || request.active())
                .build();

        return mediaFolderMapper.toResponse(mediaFolderRepository.save(folder));
    }

    @Override
    public MediaFolderResponse updateFolder(Long id, MediaFolderRequest request) {
        MediaFolder folder = findFolderOrThrow(id);
        MediaFolder parent = resolveParent(request.parentFolderId());

        if (parent != null && liesWithinSubtree(parent, folder)) {
            throw new InvalidMediaException("Cannot move a folder into itself or one of its own subfolders");
        }

        String folderPath = buildFolderPath(parent, request.folderName());
        if (!folderPath.equals(folder.getFolderPath()) && mediaFolderRepository.existsByFolderPath(folderPath)) {
            throw new MediaFolderAlreadyExistsException(folderPath);
        }

        folder.setFolderName(request.folderName().trim());
        folder.setFolderPath(folderPath);
        folder.setParentFolder(parent);
        if (request.active() != null) {
            folder.setActive(request.active());
        }

        return mediaFolderMapper.toResponse(mediaFolderRepository.save(folder));
    }

    // Subfolders are promoted to root and media loses its folder assignment
    // (both via ON DELETE SET NULL) - nothing here is destroyed, matching the
    // rest of this codebase's non-cascading-delete philosophy.
    @Override
    public void deleteFolder(Long id) {
        MediaFolder folder = findFolderOrThrow(id);
        mediaFolderRepository.delete(folder);
    }

    @Override
    @Transactional(readOnly = true)
    public MediaFolderResponse getFolder(Long id) {
        return mediaFolderMapper.toResponse(findFolderOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MediaFolderResponse> getRootFolders() {
        return mediaFolderRepository.findByParentFolderIsNullOrderByFolderNameAsc().stream()
                .map(mediaFolderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MediaFolderResponse> getSubfolders(Long parentId) {
        return mediaFolderRepository.findByParentFolderIdOrderByFolderNameAsc(parentId).stream()
                .map(mediaFolderMapper::toResponse)
                .toList();
    }

    private MediaFolder resolveParent(Long parentFolderId) {
        if (parentFolderId == null) {
            return null;
        }
        return mediaFolderRepository.findById(parentFolderId)
                .orElseThrow(() -> new MediaFolderNotFoundException(parentFolderId));
    }

    private String buildFolderPath(MediaFolder parent, String folderName) {
        String slug = SlugUtil.toSlug(folderName);
        return parent != null ? parent.getFolderPath() + "/" + slug : "/" + slug;
    }

    // Walks candidateParent up toward the root; if folderBeingMoved is
    // encountered along the way (or is candidateParent itself), candidateParent
    // lies within folderBeingMoved's own subtree - reparenting there would
    // create a cycle.
    private boolean liesWithinSubtree(MediaFolder candidateParent, MediaFolder folderBeingMoved) {
        MediaFolder current = candidateParent;
        while (current != null) {
            if (current.getId().equals(folderBeingMoved.getId())) {
                return true;
            }
            current = current.getParentFolder();
        }
        return false;
    }

    private MediaFolder findFolderOrThrow(Long id) {
        return mediaFolderRepository.findById(id)
                .orElseThrow(() -> new MediaFolderNotFoundException(id));
    }
}
