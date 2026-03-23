package com.releasemanager.dto;

/**
 * One entry in the response list for GET /services?systemVersion=<n>
 *
 * Example JSON element:
 * { "name": "Service A", "version": 2 }
 */
public record ServiceVersionDto(String name, int version) {}
