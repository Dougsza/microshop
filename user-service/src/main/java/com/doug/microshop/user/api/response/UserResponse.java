package com.doug.microshop.user.api.response;

import com.doug.microshop.user.domain.User;

public record UserResponse(
        Long id,
        String name,
        String email
) {
    public static UserResponse from(User user){
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
