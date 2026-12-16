package com.wscholars.scholarship.dto.api;

/**
 * JSON representation of the authenticated user returned to the React SPA.
 */
public record AuthUserDto(
        Long id,
        String userCode,
        String fullName,
        String email,
        String role
) {
}
