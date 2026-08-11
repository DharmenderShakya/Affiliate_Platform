package com.affiliate.service.service;

import com.affiliate.service.dto.request.RedirectRequest;
import com.affiliate.service.dto.response.RedirectChainIssue;
import com.affiliate.service.dto.response.RedirectResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface RedirectService {

    RedirectResponse createRedirect(RedirectRequest request);

    RedirectResponse updateRedirect(UUID id, RedirectRequest request);

    void deleteRedirect(UUID id);

    RedirectResponse getRedirect(UUID id);

    Page<RedirectResponse> listRedirects(Pageable pageable);

    RedirectResponse resolveRedirect(String sourcePath);

    List<RedirectChainIssue> detectRedirectChains();
}
