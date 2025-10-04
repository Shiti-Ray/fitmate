package com.fitmate.user.service.rest;

import com.auth0.client.mgmt.ManagementAPI;
import com.auth0.json.mgmt.users.User;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitmate.user.model.UserProfile;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class Auth0RestService {

    private static final Logger LOGGER = LoggerFactory.getLogger(Auth0RestService.class);

    @Value("${auth0.domain}")
    private String domain;

    @Value("${auth0.clientId}")
    private String clientId;

    @Value("${auth0.clientSecret}")
    private String clientSecret;

    @Value("${auth0.audience}")
    private String audience;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final ManagementAPI managementApi;

    public Auth0RestService(final ManagementAPI managementApi) {
        this.managementApi = managementApi;
    }

    public List<User> getUserByEmail(final String email) {
        try {
            return managementApi.users().listByEmail(email, null).execute().getBody();
        } catch (Exception exception) {
            LOGGER.info("Exception occurred while fetching user details by email: {}, stack trace: {}",
                    email, ExceptionUtils.getStackTrace(exception));
            throw new RuntimeException("Exception occurred while fetching user details by email", exception);
        }
    }

    public JsonNode getAllUsers() throws Exception {
        final HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(getManagementToken());
        final HttpEntity<Void> entity = new HttpEntity<>(headers);
        final ResponseEntity<JsonNode> response = restTemplate.exchange(getAuth0Url("/api/v2/users"),
                HttpMethod.GET, entity, JsonNode.class);
        return response.getBody();
    }

    public JsonNode createUserProfile(final UserProfile userProfile) throws Exception {
        final HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(getManagementToken());
        headers.setContentType(MediaType.APPLICATION_JSON);
        final Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("email", userProfile.getEmail());
        requestBody.put("password", userProfile.getPassword());
        requestBody.put("connection", "FitMate-DB");
        requestBody.put("given_name", userProfile.getFirstName());
        requestBody.put("family_name", userProfile.getLastName());
        requestBody.put("username", userProfile.getUserId());
        final Map<String, Object> metadata = new HashMap<>();
        metadata.put("role", userProfile.getRole());
        metadata.put("height", userProfile.getHeight());
        metadata.put("weight", userProfile.getWeight());
        metadata.put("goal", userProfile.getGoal());
        metadata.put("plan", userProfile.getPlan());
        requestBody.put("user_metadata", metadata);
        final HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        final ResponseEntity<JsonNode> response = restTemplate.exchange(getAuth0Url("/api/v2/users/"),
                HttpMethod.POST, entity, JsonNode.class);
        final JsonNode user = response.getBody();
        if(ObjectUtils.isEmpty(user)) throw new Exception("Exception occurred while creating user!");
        return user;
    }

    public Map<String, Object> getUserMetadata(final String userId) {
        try {
            User user = managementApi.users().get(userId, null).execute().getBody();
            return user.getUserMetadata();
        } catch (Exception exception) {
            LOGGER.info("Exception occurred while fetching metadata for userId: {}, stack trace: {}",
                    userId, ExceptionUtils.getStackTrace(exception));
            throw new RuntimeException("Exception occurred while fetching metadata", exception);
        }
    }

    public void updateUserMetadata(final String userId, final Map<String, Object> metadata) {
        try {
            final User user = new User();
            user.setUserMetadata(metadata);
            managementApi.users().update(userId, user).execute().getBody();
        } catch (Exception exception) {
            LOGGER.info("Exception occurred while updating metadata for userId: {}, stack trace: {}",
                    userId, ExceptionUtils.getStackTrace(exception));
            throw new RuntimeException("Exception occurred while updating metadata", exception);
        }
    }

    private String getManagementToken() throws Exception {
        final Map<String, String> body = new HashMap<>();
        body.put("client_id", clientId);
        body.put("client_secret", clientSecret);
        body.put("audience", audience);
        body.put("grant_type", "client_credentials");
        final ResponseEntity<JsonNode> response = restTemplate.postForEntity(getAuth0Url("/oauth/token"), body, JsonNode.class);
        if(ObjectUtils.isEmpty(response)) {
            LOGGER.error("Failed to fetch Auth0 token!");
            throw new Exception("Failed to fetch Auth0 token!");
        }
        if(ObjectUtils.isEmpty(response.getBody().get("access_token"))) {
            LOGGER.error("access_token is empty!");
            throw new Exception("access_token is empty!");
        }
        return response.getBody().get("access_token").asText();
    }

    private String getAuth0Url(final String pathVariable) {
        return StringUtils.join("https://", domain, pathVariable);
    }
}
