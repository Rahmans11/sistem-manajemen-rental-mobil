package com.enigma.camp.teammate_scoring.security;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class CustomUserDetails extends org.springframework.security.core.userdetails.User {
    private final String userId;

    public CustomUserDetails(String userId, String username, String password,
                             Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.userId = userId;
    }

    // Tambahkan getter
    public String getUserId() {
        return userId;
    }
}

