
package com.amrita.online_bookstore.user.dto;

public record AuthResponse(
        Long userId,
        String name,
        String email,
        String token,
        String tokenType
) {}
