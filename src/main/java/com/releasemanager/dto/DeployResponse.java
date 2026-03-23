package com.releasemanager.dto;

/**
 * Response body for POST /deploy
 *
 * Example JSON:
 * { "systemVersionNumber": 3 }
 */
public record DeployResponse(int systemVersionNumber) {}
