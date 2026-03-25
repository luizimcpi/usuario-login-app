package com.exemplo.usuariologinapp.dto;

import com.exemplo.usuariologinapp.model.User;

public record UserRequest(String nome, String username, String email, String password) {

	public User toUser() {
		return new User(null, username, password, nome, email, true, "pt", null);
	}

}
