package com.doug.microshop.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.doug.microshop.user.domain.User;
import org.junit.jupiter.api.Test;

public class UsersTests {

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> new User(" ", "ana@example.com"));
    }

    @Test
    void rejectsBlankEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> new User("Ana", " "));
    }

    @Test
    void rejectsNullName() {
        assertThrows(IllegalArgumentException.class,
                () -> new User(null, "ana@example.com"));
    }

    @Test
    void rejectsNullEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> new User("Ana", null));
    }

    @Test
    void trimsNameAndEmail() {
        User user = new User(" Ana ", " ana@example.com ");

        assertEquals("Ana", user.getName());
        assertEquals("ana@example.com", user.getEmail());
    }
}
