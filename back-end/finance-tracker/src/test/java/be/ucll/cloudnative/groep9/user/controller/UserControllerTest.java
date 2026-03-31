package be.ucll.cloudnative.groep9.user.controller;

import be.ucll.cloudnative.groep9.user.dto.UserDTO;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    private UserDTO u1Dto;
    private User u1;
    private User u2;
    private UUID id;
    private UUID randomId;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();

        u1 = userRepository.save(new User("Raf", "raf@cloudnative.com", "@Raf1234567"));
        u2 = userRepository.save(new User("Robin", "robin@cloudnative.com", "@Robin1234567"));
        u1Dto = new UserDTO("Raf","raf@cloudnative.com","@Raf1234567");
        id = u1.getId().id(); 
        randomId = UUID.randomUUID();
    }

    @Test 
    void given_valid_user_when_createUser_then_user_is_created() {
        // given + when
        UserDTO userDTO = new UserDTO("Raf","raf@cloudnative.com","@Raf1234567");

        // then
        User savedUser = userRepository.findAll().get(0);
        assertEquals("Raf", savedUser.getName());
        assertEquals("raf@cloudnative.com", savedUser.getEmail());
    }

    @Test 
    void given_multiple_users_when_getAllUsers_then_all_users_are_returned() {
        // given
        userRepository.save(u1);
        userRepository.save(u2);

        // when
        ResponseEntity<String> response = restTemplate.getForEntity("/users", String.class);

        // then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Raf"));
        assertTrue(response.getBody().contains("Robin"));
        assertEquals(2, userRepository.count());
    }

    @Test 
    void given_existing_userId_when_getUserById_then_user_is_returned() {
        // given + when
        ResponseEntity<String> response = restTemplate.getForEntity("/users/" + id, String.class);

        // then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Raf"));
        assertTrue(response.getBody().contains("raf@cloudnative.com"));
    }

    @Test 
    void given_non_existing_userId_when_getUserById_then_404_is_returned() {
        // given + when
        ResponseEntity<User> response = restTemplate.getForEntity("/users/" + randomId, User.class);

        // then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test 
    void given_existing_name_when_searchByName_then_users_are_returned() {
        // given
        userRepository.save(u1);

        // when
        ResponseEntity<String> response = restTemplate.getForEntity("/users/search/name?name=Raf", String.class);

        // then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("raf@cloudnative.com"));
        assertTrue(response.getBody().contains("Raf"));
    }

    @Test 
    void given_existing_email_when_searchByEmail_then_user_is_returned() {
        // given
        userRepository.save(u1);

        // when
        ResponseEntity<String> response = restTemplate.getForEntity("/users/search/email?email=raf@cloudnative.com", String.class);

        // then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        // Verify expected fields
        assertTrue(response.getBody().contains("Raf"));
        assertTrue(response.getBody().contains("raf@cloudnative.com"));
    }

    @Test 
    void given_non_existing_email_when_searchByEmail_then_404_is_returned() {
        // given + when
        ResponseEntity<User> response = restTemplate.getForEntity("/users/search/email?email=unknown@example.com", User.class);

        // then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test 
    void given_existing_user_when_updateUser_then_user_is_updated() {
        // given
        UserDTO updatedUser = new UserDTO("Raf Updated","raf.updated@cloudnative.com","@Raf1234567");

        HttpEntity<UserDTO> request = new HttpEntity<>(updatedUser);

        // when
        ResponseEntity<String> response = restTemplate.exchange(
                "/users/" + id,
                HttpMethod.PUT,
                request,
                String.class
        );

        // then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Raf Updated"));
        assertTrue(response.getBody().contains("raf.updated@cloudnative.com"));
    }

    @Test 
    void given_non_existing_user_when_updateUser_then_404_is_returned() {
        // given
        UserDTO updatedUser = new UserDTO("New","new@example.com","@Raf1234567");
        HttpEntity<UserDTO> request = new HttpEntity<>(updatedUser);

        // when
        ResponseEntity<User> response = restTemplate.exchange(
                "/users/" + randomId,
                HttpMethod.PUT,
                request,
                User.class
        );

        // then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test 
    void given_existing_user_when_deleteUser_then_user_is_removed() {
        // given
        userRepository.deleteAll();

        // when
        ResponseEntity<Void> response = restTemplate.exchange(
                "/users/" + id,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // then
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertEquals(0, userRepository.count());
    }

    @Test 
    void given_invalid_email_when_createUser_then_bad_request_is_returned() {
        // given
        UserDTO userDTO = new UserDTO("Raf","invalid-email","@Raf1234567");

        // when
        ResponseEntity<String> response = restTemplate.postForEntity("/users", userDTO, String.class);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void given_blank_name_when_createUser_then_bad_request_is_returned() {
        // given
        UserDTO userDTO = new UserDTO("","raf@cloudnative.com","@Raf1234567");

        // when
        ResponseEntity<String> response = restTemplate.postForEntity("/users", userDTO, String.class);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void given_blank_password_when_createUser_then_bad_request_is_returned() {
        // given
        UserDTO userDTO = new UserDTO("Raf","raf@cloudnative.com","");

        // when
        ResponseEntity<String> response = restTemplate.postForEntity("/users", userDTO, String.class);

        // then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}