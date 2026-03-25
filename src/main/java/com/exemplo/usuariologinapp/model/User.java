package com.exemplo.usuariologinapp.model;

import java.util.Set;

public record User(Long id, String username, String password, String nome, String email, boolean enabled, String preferredLanguage, Set<String> roles) {
	
	
	public User withEncryptedPassword(String encryptedPassword) {
		return new User(id, username, encryptedPassword, nome, email, enabled, preferredLanguage, roles);
	}
}