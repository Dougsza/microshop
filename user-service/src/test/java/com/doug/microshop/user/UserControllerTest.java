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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

@SpringBootTest(properties = {
        "USER_SERVICE_USERNAME=test-admin",
        "USER_SERVICE_PASSWORD=test-password"
})
@ActiveProfiles("test")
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

    @Test
    @WithMockUser
    void rejectsEmailAlreadyUsedByAnotherUserWhenUpdating() throws Exception{
        User ana = userRepository.save(new User("Ana Silva", "ana@example.com"));
        userRepository.save(new User("Bruno", "bruno@example.com"));

        mockMvc.perform(put("/api/users/" + ana.getId())
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "ana",
                            "email": "BRUNO@example.com"
                        }
                        """))
                .andExpect(status().isConflict());

    }

    @Test
    @WithMockUser
    void allowUserToKeepOwnEmailWhenUpdating() throws Exception{
        User ana = userRepository.save(new User("Ana Silva", "ana@example.com"));

        mockMvc.perform(put("/api/users/" + ana.getId())
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Ana Souza",
                            "email": "ANA@EXAMPLE.COM"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@example.com"));
    }

    @Test
    @WithMockUser
    void rejectsNameLongerThan120Characters() throws Exception {
        String name = "A".repeat(121);
        String body = """
            {"name":"%s","email":"ana@example.com"}
            """.formatted(name);

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }


    @Test
    void rejectsUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void acceptsValidBasicCredentials() throws Exception {
        mockMvc.perform(get("/api/users")
                        .with(httpBasic("test-admin", "test-password")))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void rejectsBlankNameOnCreation() throws Exception {
        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": " ",
                                    "email": "ana@example.com"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void rejectsBlankEmailOnCreation() throws Exception {
        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Ana Silva",
                                    "email": " "
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void rejectsMalformedEmailOnCreation() throws Exception {
        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Ana Silva",
                                    "email": "email-invalido"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void rejectsInvalidEmailWhenUpdating() throws Exception {
        User user = userRepository.save(
                new User("Ana Silva", "ana@example.com"));

        mockMvc.perform(put("/api/users/" + user.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Ana Souza",
                                    "email": "email-invalido"
                                }
                                """))
                .andExpect(status().isBadRequest());

        User unchanged = userRepository.findById(user.getId()).orElseThrow();
        Assertions.assertEquals("ana@example.com", unchanged.getEmail());
    }

    @Test
    @WithMockUser
    void acceptsNameAtMaximumLength() throws Exception {
        String name = "A".repeat(120);
        String body = """
                {"name":"%s","email":"ana@example.com"}
                """.formatted(name);

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name));
    }

    @Test
    @WithMockUser
    void rejectsEmailLongerThan300Characters() throws Exception {
        String domain = "a".repeat(63) + "."
                + "b".repeat(63) + "."
                + "c".repeat(63) + "."
                + "d".repeat(44);
        String email = "u".repeat(64) + "@" + domain;
        String body = """
                {"name":"Ana Silva","email":"%s"}
                """.formatted(email);

        Assertions.assertEquals(301, email.length());

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

}
