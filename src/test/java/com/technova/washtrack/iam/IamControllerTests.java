package com.technova.washtrack.iam;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

/** End-to-end checks of the IAM context through real JSON Web Tokens (no mocked users). */
@SpringBootTest
@AutoConfigureMockMvc
class IamControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void apiRejectsRequestsWithoutAValidToken() throws Exception {
        mockMvc.perform(get("/api/v1/plans")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/plans").header("Authorization", "Bearer not-a-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void signInReturnsATokenThatOpensTheApi() throws Exception {
        signIn("admin@washtrack.com", "admin123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin@washtrack.com"))
                .andExpect(jsonPath("$.token").isNotEmpty());
        mockMvc.perform(withToken(get("/api/v1/plans"), token("admin@washtrack.com", "admin123")))
                .andExpect(status().isOk());
    }

    @Test
    void signInRejectsWrongPasswordAndUnknownUser() throws Exception {
        signIn("admin@washtrack.com", "wrong").andExpect(status().isBadRequest());
        signIn("nobody@washtrack.com", "admin123").andExpect(status().isNotFound());
    }

    @Test
    void signUpStoresAHashedPasswordAndTheDefaultRole() throws Exception {
        signUp("new.client@email.com", "secret123")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roles[0]").value("ROLE_USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
        signIn("new.client@email.com", "secret123").andExpect(status().isOk());
        signUp("new.client@email.com", "other123").andExpect(status().isConflict());
    }

    @Test
    void onlyAdministratorsManageRoles() throws Exception {
        long userId = userIdOf(signUp("future.driver@email.com", "secret123"));
        String assignment = "{\"userId\":" + userId + ",\"roleId\":4}";

        mockMvc.perform(withToken(post("/api/v1/roleAssignments"), token("operator@washtrack.com", "operator123"))
                        .contentType(MediaType.APPLICATION_JSON).content(assignment))
                .andExpect(status().isForbidden());

        String admin = token("admin@washtrack.com", "admin123");
        String created = mockMvc.perform(withToken(post("/api/v1/roleAssignments"), admin)
                        .contentType(MediaType.APPLICATION_JSON).content(assignment))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andReturn().getResponse().getContentAsString();
        int assignmentId = JsonPath.read(created, "$.id");

        mockMvc.perform(withToken(patch("/api/v1/roleAssignments/" + assignmentId), admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"REVOKE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REVOKE"));
    }

    @Test
    void usersChangeOnlyTheirOwnPassword() throws Exception {
        long userId = userIdOf(signUp("owner@email.com", "secret123"));
        String owner = token("owner@email.com", "secret123");

        changePassword(userId, owner, "wrong123", "renewed123").andExpect(status().isBadRequest());
        changePassword(userId, owner, "secret123", "renewed123").andExpect(status().isNoContent());
        signIn("owner@email.com", "renewed123").andExpect(status().isOk());

        changePassword(userId, token("admin@washtrack.com", "admin123"), "renewed123", "stolen123")
                .andExpect(status().isForbidden());
    }

    @Test
    void blockedAccountsCannotSignIn() throws Exception {
        long userId = userIdOf(signUp("to.block@email.com", "secret123"));
        mockMvc.perform(withToken(patch("/api/v1/users/" + userId), token("admin@washtrack.com", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"to.block@email.com\",\"firstName\":\"To\",\"lastName\":\"Block\","
                                + "\"status\":\"BLOCKED\"}"))
                .andExpect(status().isOk());
        signIn("to.block@email.com", "secret123").andExpect(status().isUnprocessableContent());
    }

    private ResultActions signIn(String username, String password) throws Exception {
        return mockMvc.perform(post("/api/v1/tokens").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"));
    }

    private ResultActions signUp(String username, String password) throws Exception {
        return mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\","
                        + "\"firstName\":\"Test\",\"lastName\":\"User\",\"accountType\":\"CLIENT\"}"));
    }

    private ResultActions changePassword(long userId, String token, String current, String next) throws Exception {
        return mockMvc.perform(withToken(patch("/api/v1/users/" + userId + "/password"), token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"" + current + "\",\"newPassword\":\"" + next + "\"}"));
    }

    private String token(String username, String password) throws Exception {
        return JsonPath.read(signIn(username, password).andReturn().getResponse().getContentAsString(), "$.token");
    }

    private static long userIdOf(ResultActions signUp) throws Exception {
        return ((Number) JsonPath.read(signUp.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    private static MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token);
    }
}
