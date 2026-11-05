package com.doug.microshop.user.application;

import com.doug.microshop.user.domain.exception.EmailAlreadyExistsException;
import com.doug.microshop.user.infrastructure.UserRepository;
import com.doug.microshop.user.domain.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public User create(String name, String email) {
        String normalizedEmail = normalizeEmail(email);

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        return userRepository.save(new User(name, normalizedEmail));
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> update(Long id, String name, String email) {
        String normalizedEmail = normalizeEmail(email);

        return userRepository.findById(id).map(user -> {
            if (userRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
                throw new EmailAlreadyExistsException(normalizedEmail);
            }

            user.update(name, normalizedEmail);
            return userRepository.save(user);
        });
    }

    public boolean delete(Long id) {
        return userRepository.findById(id)
                .map(user -> {
                    userRepository.delete(user);
                    return true;
                })
                .orElse(false);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
