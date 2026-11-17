package com.doug.microshop.user;

import com.doug.microshop.user.domain.User;
import com.doug.microshop.user.infrastructure.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
public class UserRepositoryTests {

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesAndFindsUser(){
        User user = userRepository.saveAndFlush(
          new User("Ana Silva", "ana@example.com"));

        Assertions.assertNotNull(user.getId());

        User found = userRepository.findById(user.getId()).orElseThrow();

        Assertions.assertEquals("Ana Silva", found.getName());
        Assertions.assertEquals("ana@example.com", found.getEmail());


    }

    @Test
    void findsEmailIgnoringCase() {
        userRepository.saveAndFlush(
                new User("Ana Silva", "ana@example.com"));

        Assertions.assertTrue(
                userRepository.existsByEmailIgnoreCase("ANA@EXAMPLE.COM"));

        Assertions.assertFalse(
                userRepository.existsByEmailIgnoreCase("rodrigo@example.com"));
    }

    @Test
    void findsEmailBelongingToAnotherUserButExcludesGivenId() {
        User ana = userRepository.saveAndFlush(
                new User("Ana Silva", "ana@example.com"));
        userRepository.saveAndFlush(
                new User("Rodrigo Souza", "rodrigo@example.com"));

        Assertions.assertTrue(
                userRepository.existsByEmailIgnoreCaseAndIdNot(
                        "RODRIGO@EXAMPLE.COM", ana.getId()));

        Assertions.assertFalse(
                userRepository.existsByEmailIgnoreCaseAndIdNot(
                        "ANA@EXAMPLE.COM", ana.getId()));

        Assertions.assertFalse(
                userRepository.existsByEmailIgnoreCaseAndIdNot(
                        "carla@example.com", ana.getId()));
    }

}
