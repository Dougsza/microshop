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

}
