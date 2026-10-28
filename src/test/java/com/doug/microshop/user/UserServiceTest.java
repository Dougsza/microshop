package com.doug.microshop.user;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Test
    void createUserAndSavesIt(){
        User savedUser = new User("Ana Silva", "ana@example.com");
        Mockito.when(repository.save(Mockito.any(User.class))).thenReturn(savedUser);

        UserService service = new UserService(repository);

        User result = service.create("Ana Silva", "ana@example.com");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        Mockito.verify(repository).save(captor.capture());
        Assertions.assertEquals("Ana Silva", captor.getValue().getName());
        Assertions.assertEquals("ana@example.com", captor.getValue().getEmail());
        Assertions.assertSame(savedUser, result);
    }

    @Test
    void findUserById(){
        User expected = new User("Ana Silva","ana@example.com ");
        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(expected));

        UserService service = new UserService(repository);

        User result = service.findById(1L).orElseThrow();

        Assertions.assertSame(expected, result);
        Mockito.verify(repository).findById(1L);

    }


    @Test
    void returnsEmptyWhenUserDoesNotExist() {
        Mockito.when(repository.findById(99L)).thenReturn(Optional.empty());

        UserService service = new UserService(repository);

        Assertions.assertTrue(service.findById(99L).isEmpty());
    }

    @Test
    void listsUsers() {
        List<User> expected = List.of(
                new User("Ana Silva", "ana@example.com"),
                new User("João Souza", "joao@example.com"));
        Mockito.when(repository.findAll()).thenReturn(expected);

        UserService service = new UserService(repository);

        Assertions.assertEquals(expected, service.findAll());
        Mockito.verify(repository).findAll();
    }
}
