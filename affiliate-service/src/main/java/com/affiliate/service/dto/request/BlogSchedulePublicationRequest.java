package com.affiliate.service.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record BlogSchedulePublicationRequest(
        @NotNull @Future Instant scheduledPublishAt
) {
}
