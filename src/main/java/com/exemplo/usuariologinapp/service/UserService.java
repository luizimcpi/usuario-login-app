package com.exemplo.usuariologinapp.service;

import java.util.Optional;
import java.util.Set;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.exemplo.usuariologinapp.model.User;
import com.exemplo.usuariologinapp.repository.UserRepository;

@Service
public class UserService {
	
    private UserRepository userRepository;
    
    private UserService(UserRepository userRepository) {
    	this.userRepository = userRepository;
    }

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public boolean register(User user) {
        if (userRepository.findByUsername(user.username()).isPresent() ||
            userRepository.findByEmail(user.email()).isPresent()) {
            return false;
        }
        User userToSave = user.withEncryptedPassword(passwordEncoder.encode(user.password()));
        userToSave = new User(
            userToSave.id(),
            userToSave.username(),
            userToSave.password(),
            userToSave.nome(),
            userToSave.email(),
            userToSave.enabled(),
            userToSave.preferredLanguage() != null ? userToSave.preferredLanguage() : "pt",
            Set.of("USER")
        );
        userRepository.save(userToSave);
        return true;
    }

    public Optional<User> authenticate(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent() && passwordEncoder.matches(password, userOpt.get().password())) {
            return userOpt;
        }
        return Optional.empty();
    }

    public void updatePreferredLanguage(Long userId, String lang) {
        userRepository.updatePreferredLanguage(userId, lang);
    }
}