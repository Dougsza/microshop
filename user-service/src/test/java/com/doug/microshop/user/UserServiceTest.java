package com.doug.microshop.user;


import com.doug.microshop.user.application.UserService;
import com.doug.microshop.user.domain.User;
import com.doug.microshop.user.domain.exception.EmailAlreadyExistsException;
import com.doug.microshop.user.infrastructure.UserRepository;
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

    @Test
    void updatesExistingUser(){
        User user = new User("Ana Silva", "ana@example.com");
        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(user));
        Mockito.when(repository.save(user)).thenReturn(user);

        UserService service = new UserService(repository);

        User updated = service.update(1L, "Ana Souza", "ana.souza@example.com")
                .orElseThrow();

        Assertions.assertEquals("Ana Souza", updated.getName());
        Assertions.assertEquals("ana.souza@example.com", updated.getEmail());
        Mockito.verify(repository).save(user);

    }

    @Test
    void doesNotSaveWhenUserDoesNotExist() {
        Mockito.when(repository.findById(99L)).thenReturn(Optional.empty());

        UserService service = new UserService(repository);

        Assertions.assertTrue(
                service.update(99L, "Ana", "ana@example.com").isEmpty());

        Mockito.verify(repository, Mockito.never()).save(Mockito.any(User.class));
    }

    @Test
    void deletesExistingUser(){
        User user = new User("Ana Silva", "ana@example.com");
        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(user));

        UserService service = new UserService(repository);

        Assertions.assertTrue(service.delete(1L));
        Mockito.verify(repository).delete(user);
    }

    @Test
    void doesNotDeleteWhenUserDoesNotExist(){
        Mockito.when(repository.findById(99L)).thenReturn(Optional.empty());

        UserService service = new UserService(repository);

        Assertions.assertFalse(service.delete(99L));

        Mockito.verify(repository, Mockito.never()).delete(Mockito.any(User.class));

    }

    @Test
    void normalizesEmailBeforeCheckingAndSaving(){
        Mockito.when(repository.existsByEmailIgnoreCase("ana@example.com"))
                .thenReturn(false);
        Mockito.when(repository.save(Mockito.any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserService service = new UserService(repository);
        User result = service.create("Ana", "  ANA@EXAMPLE.COM  ");

        Assertions.assertEquals("ana@example.com", result.getEmail());
        Mockito.verify(repository)
                .existsByEmailIgnoreCase("ana@example.com");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        Mockito.verify(repository).save(captor.capture());
        Assertions.assertEquals("ana@example.com", captor.getValue().getEmail());
    }

    @Test
    void normalizesEmailBeforeCheckingAndSavingWhenUpdating() {
        User user = new User("Ana Silva", "ana@example.com");

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(user));
        Mockito.when(repository.existsByEmailIgnoreCaseAndIdNot(
                        "ana.souza@example.com", 1L))
                .thenReturn(false);
        Mockito.when(repository.save(Mockito.any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserService service = new UserService(repository);

        User updated = service.update(
                        1L, "Ana Souza", "  ANA.SOUZA@EXAMPLE.COM  ")
                .orElseThrow();

        Assertions.assertEquals("ana.souza@example.com", updated.getEmail());

        Mockito.verify(repository).existsByEmailIgnoreCaseAndIdNot(
                "ana.souza@example.com", 1L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        Mockito.verify(repository).save(captor.capture());
        Assertions.assertEquals(
                "ana.souza@example.com", captor.getValue().getEmail());
    }

    @Test
    void rejectsUpdateWhenEmailBelongsToAnotherUser() {
        User ana = new User("Ana Silva", "ana@example.com");

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(ana));
        Mockito.when(repository.existsByEmailIgnoreCaseAndIdNot(
                        "rodrigo@example.com", 1L))
                .thenReturn(true);

        UserService service = new UserService(repository);

        Assertions.assertThrows(
                EmailAlreadyExistsException.class,
                () -> service.update(1L, "Ana Souza", "RODRIGO@example.com"));

        Assertions.assertEquals("Ana Silva", ana.getName());
        Assertions.assertEquals("ana@example.com", ana.getEmail());
        Mockito.verify(repository, Mockito.never())
                .save(Mockito.any(User.class));
    }

    @Test
    void rejectsCreationWhenEmailAlreadyExists() {
        Mockito.when(repository.existsByEmailIgnoreCase("ana@example.com"))
                .thenReturn(true);

        UserService service = new UserService(repository);

        Assertions.assertThrows(
                EmailAlreadyExistsException.class,
                () -> service.create("Outra Ana", "ANA@example.com"));

        Mockito.verify(repository)
                .existsByEmailIgnoreCase("ana@example.com");
        Mockito.verify(repository, Mockito.never())
                .save(Mockito.any(User.class));
    }

}
