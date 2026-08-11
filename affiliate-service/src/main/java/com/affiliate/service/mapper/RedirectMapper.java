package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.RedirectResponse;
import com.affiliate.service.entity.Redirect;
import org.springframework.stereotype.Component;

@Component
public class RedirectMapper {

    public RedirectResponse toResponse(Redirect redirect) {
        return new RedirectResponse(
                redirect.getId(),
                redirect.getSourcePath(),
                redirect.getTargetPath(),
                redirect.getRedirectType(),
                redirect.isActive(),
                redirect.getHitCount(),
                redirect.getCreatedAt(),
                redirect.getUpdatedAt()
        );
    }
}
