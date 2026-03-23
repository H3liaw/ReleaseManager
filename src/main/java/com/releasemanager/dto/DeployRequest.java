package com.releasemanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * Request body for POST /deploy
 *
 * Example JSON:
 * {
 *   "serviceName": "Service A",
 *   "serviceVersionNumber": 2
 * }
 */
public record DeployRequest(

        @NotBlank(message = "serviceName must not be blank")
        String serviceName,

        @Positive(message = "serviceVersionNumber must be a positive integer")
        int serviceVersionNumber
) {}
