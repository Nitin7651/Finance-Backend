package com.nitin.finance_dashboard.dto.request;

import com.nitin.finance_dashboard.security.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(
        @NotNull(message = "Role is required (VIEWER, ANALYST, or ADMIN)")
        Role role
) {}

