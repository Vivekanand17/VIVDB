package nl2sql.nl2sql.dto.auth;

import nl2sql.nl2sql.model.AppUser;

public record UserResponse(Long id, String name, String email, String role, boolean emailVerified) {
    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name(), user.isEmailVerified());
    }
}
