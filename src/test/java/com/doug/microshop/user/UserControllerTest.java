package com.doug.microshop.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import com.doug.microshop.user.domain.User;
import com.doug.microshop.user.infrastructure.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void clearUsers(){
        userRepository.deleteAll();
    }

    @Test
    @WithMockUser
    void listUsersAsJson() throws Exception{
        userRepository.save(new User("Ana Silva", "ana@example.com"));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ana Silva"))
                .andExpect(jsonPath("$[0].email").value("ana@example.com"));

    }

    @Test
    @WithMockUser
    void createUser() throws Exception{
        mockMvc.perform(post("/api/users")
                        .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                        {
                            "name": "Ana Silva",
                            "email": "ana@example.com"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Ana Silva"))
                .andExpect(jsonPath("$.email").value("ana@example.com"));

    }

    @Test
    @WithMockUser
    void getsUserById() throws Exception
    {
        User user = userRepository.save(
                new User("Ana Silva", "ana@example.com"));

        mockMvc.perform(get("/api/users/" + user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana Silva"))
                .andExpect(jsonPath("$.email").value("ana@example.com"));

    }

    @Test
    @WithMockUser
    void returnsNotFoundUser() throws Exception{
        mockMvc.perform(get("/api/users/-999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void updatesUser() throws Exception{
        User user = userRepository.save(
                new User("Ana Silva", "ana@example.com"));

        mockMvc.perform(put("/api/users/" + user.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Ana Souza",
                                    "email": "ana.souza@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId()))
                .andExpect(jsonPath("$.name").value("Ana Souza"))
                .andExpect(jsonPath("$.email").value("ana.souza@example.com"));

    }

    @Test
    @WithMockUser
    void returnsNotFoundWhenUpdatingUnknownUser() throws Exception{
        mockMvc.perform(put("/api/users/-999")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Ana Souza",
                            "email": "ana.souza@example.com"
                        }
                        """))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deleteUser() throws Exception{
        User user = userRepository.save(
                new User("Ana Silva", "ana@example.com"));

        mockMvc.perform(delete("/api/users/" + user.getId())
                .with(csrf()))
                .andExpect(status().isNoContent());

        Assertions.assertFalse(userRepository.existsById(user.getId()));
    }

    @Test
    @WithMockUser
    void returnsNotFoundWhenDeletingUnknownUser() throws Exception{
        mockMvc.perform(delete("/api/users/-999")
                .with(csrf()))
                .andExpect(status().isNotFound());

    }

    @Test
    @WithMockUser
    void rejectsInvalidUserData() throws Exception {
        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name":" ","email":"email-invalido"
                            }
                            """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void returnsConflictWhenEmailAlreadyExists() throws Exception{
        userRepository.save( new User("Ana Silva", "ana@example.com"));

        mockMvc.perform(post("/api/users")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Outra Ana",
                            "email": "ana@example.com"
                        }
                        """))
                .andExpect(status().isConflict());
    }

}
