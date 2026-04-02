package com.nitin.finance_dashboard.dto.request;

import com.nitin.finance_dashboard.model.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull(message = "Status is required (ACTIVE or INACTIVE)")
        UserStatus status
) {}

