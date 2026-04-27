package be.ucll.cloudnative.groep9.user.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import be.ucll.cloudnative.groep9.user.dto.UserInput;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User u1;
    private User u2;
    private String userId1;
    private UUID randomUuid;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        randomUuid = UUID.randomUUID();

        u1 = new User("Raf", "raf@cloudnative.com",
                passwordEncoder.encode("@Raf1234567"));
        u2 = new User("Robin", "robin@cloudnative.com",
                passwordEncoder.encode("@Robin1234567"));

        u1 = userRepository.save(u1);
        u2 = userRepository.save(u2);

        userId1 = u1.getId();
    }

    @Test
    void given_valid_userInput_when_signup_then_user_is_created() throws Exception {
        // given
        UserInput input = new UserInput("Raf New", "raf.new@cloudnative.com", "@Raf1234567", List.of(), null);

        // when
        mockMvc.perform(post("/users/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Raf New")))
                .andExpect(content().string(containsString("raf.new@cloudnative.com")));

        // then
        assertEquals(3, userRepository.count());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative.com")
    void given_multiple_users_when_getAllUsers_then_all_users_are_returned() throws Exception {
        // given

        // when
        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Raf")))
                .andExpect(content().string(containsString("Robin")));

        // then
        assertEquals(2, userRepository.count());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative.com")
    void given_existing_userId_when_getUserById_then_user_is_returned() throws Exception {
        // given

        // when + then
        mockMvc.perform(get("/users/" + userId1))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Raf")))
                .andExpect(content().string(containsString("raf@cloudnative.com")));
    }

    @Test
    @WithMockUser(username = "raf@cloudnative.com")
    void given_non_existing_userId_when_getUserById_then_404_is_returned() throws Exception {
        // given

        // when + then
        mockMvc.perform(get("/users/" + randomUuid)).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative.com")
    void given_existing_name_when_searchByName_then_users_are_returned() throws Exception {
        // given

        // when + then
        mockMvc.perform(get("/users/search/name")
                .param("name", "Raf"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Raf")))
                .andExpect(content().string(containsString("raf@cloudnative.com")));
    }

    @Test
    @WithMockUser(username = "raf@cloudnative.com")
    void given_existing_email_when_searchByEmail_then_user_is_returned() throws Exception {
        // given

        // when + then
        mockMvc.perform(get("/users/search/email")
                .param("email", "raf@cloudnative.com"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Raf")))
                .andExpect(content().string(containsString("raf@cloudnative.com")));
    }

    @Test
    @WithMockUser(username = "raf@cloudnative.com")
    void given_non_existing_email_when_searchByEmail_then_404_is_returned() throws Exception {
        // given
        String nonExistingEmail = "unknown@example.com";

        // when + then
        mockMvc.perform(get("/users/search/email").param("email", nonExistingEmail)).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative.com")
    void given_existing_user_when_updateUser_then_user_is_updated() throws Exception {
        // given
        UserInput update = new UserInput("Raf Updated", "raf.updated@cloudnative.com", "@Raf1234567", List.of(),
                userId1.toString());

        // when
        mockMvc.perform(put("/users/" + userId1)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Raf Updated")))
                .andExpect(content().string(containsString("raf.updated@cloudnative.com")));

        User dbUser = userRepository.findById(userId1.toString()).orElseThrow();

        // then
        assertEquals("Raf Updated", dbUser.getName());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative.com")
    void given_non_existing_user_when_updateUser_then_404_is_returned() throws Exception {
        // given
        UserInput updatedUser = new UserInput("New", "new@example.com",
                "@Raf1234567", List.of(), null);

        // when
        mockMvc.perform(put("/users/" + randomUuid).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedUser)))

                // then
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative.com")
    void given_existing_user_when_deleteUser_then_user_is_removed() throws Exception {
        // given + when
        mockMvc.perform(delete("/users/" + userId1)).andExpect(status().isOk())
                .andExpect(content().string(containsString("deleted")));

        // then
        assertEquals(1, userRepository.count());
    }

    @Test
    void given_invalid_email_when_signup_then_bad_request_is_returned() throws Exception {
        // given
        UserInput input = new UserInput("Raf", "invalid-email", "@Raf1234567", List.of(), null);

        // when
        mockMvc.perform(post("/users/signup").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))

                // then
                .andExpect(status().isBadRequest());
    }

    @Test
    void given_blank_name_when_signup_then_bad_request_is_returned() throws Exception {
        // given
        UserInput input = new UserInput("", "raf@cloudnative.com", "@Raf1234567", List.of(), null);

        // when
        mockMvc.perform(post("/users/signup").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))

                // then
                .andExpect(status().isBadRequest());
    }
}