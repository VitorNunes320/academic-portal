package br.com.academicportal.dto;

import br.com.academicportal.domain.entity.AppUser;
import br.com.academicportal.domain.enums.Role;

public record UserProfileResponse(
        Long id,
        String name,
        String email,
        Role role
) {
    public static UserProfileResponse from(AppUser user) {
        return new UserProfileResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
