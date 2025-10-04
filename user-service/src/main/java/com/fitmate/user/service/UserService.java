package com.fitmate.user.service;

import com.auth0.json.mgmt.users.User;
import com.fasterxml.jackson.databind.JsonNode;
import com.fitmate.user.helper.WorkoutAndNutritionHelper;
import com.fitmate.user.model.ResponseEntity;
import com.fitmate.user.model.UserProfile;
import com.fitmate.user.service.rest.Auth0RestService;
import com.fitmate.user.helper.ResponseHelper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserService<T> {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);

    private final Auth0RestService auth0RestService;
    private final ResponseHelper<T> responseHelper;
    private final WorkoutAndNutritionHelper workoutAndNutritionHelper;

    public UserService(final Auth0RestService auth0RestService, final ResponseHelper<T> responseHelper, WorkoutAndNutritionHelper workoutAndNutritionHelper) {
        this.auth0RestService = auth0RestService;
        this.responseHelper = responseHelper;
        this.workoutAndNutritionHelper = workoutAndNutritionHelper;
    }

    @SuppressWarnings("unchecked")
    public ResponseEntity<T> getUserProfile(final String email) {
        final User user = auth0RestService.getUserByEmail(email).get(0);
        final String userId = user.getId();
        try {
            final Map<String, Object> metadata = auth0RestService.getUserMetadata(userId);
            final UserProfile profile = new UserProfile();
            if (ObjectUtils.isEmpty(user)) {
                return responseHelper.getSuccessResponse((T) profile);
            }
            profile.setUserId(user.getUsername());
            profile.setFirstName(user.getGivenName());
            profile.setLastName(user.getFamilyName());
            profile.setEmail(user.getEmail());
            profile.setAuth0UserId(user.getId());
            profile.setHeight(Objects.toString(metadata.get("height"), null));
            profile.setWeight(Objects.toString(metadata.get("weight"), null));
            profile.setGoal(Objects.toString(metadata.get("goal"), null));
            profile.setRole(Objects.toString(metadata.get("role"), null));
            profile.setPlan((Map<String, Object>) metadata.get("plan"));
            return responseHelper.getSuccessResponse((T) profile);
        } catch (Exception exception) {
            LOGGER.info("Exception occurred while fetching user profile for userId: {}, stack trace: {}",
                    email, ExceptionUtils.getStackTrace(exception));
            return responseHelper.getFailureResponse("Exception occurred while fetching user profile!");
        }
    }

    @SuppressWarnings("unchecked")
    public ResponseEntity<T> getAllUsers() {
        try {
            final JsonNode users = auth0RestService.getAllUsers();
            if (ObjectUtils.isEmpty(users)) {
                return responseHelper.getSuccessResponse((T) Collections.emptyMap());
            }
            final Map<String, Object> roleMap = new HashMap<>();
            roleMap.put("ADMIN", new ArrayList<>());
            roleMap.put("TRAINER", new ArrayList<>());
            roleMap.put("USER", new ArrayList<>());
            for (JsonNode user : users) {
                final JsonNode metadata = user.get("user_metadata");
                String role = "USER";
                if (ObjectUtils.isNotEmpty(metadata) && metadata.has("role")) {
                    role = metadata.get("role").asText();
                }
                final Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("username", user.get("username").asText());
                userInfo.put("email", user.get("email").asText());
                userInfo.put("name", StringUtils.join(user.get("given_name").asText(), " ", user.get("family_name").asText()));
                ((List<Map<String, Object>>) roleMap.get(role)).add(userInfo);
            }
            return responseHelper.getSuccessResponse((T) roleMap);
        } catch (Exception exception) {
            LOGGER.info("Exception occurred while fetching all users, stack trace: {}", ExceptionUtils.getStackTrace(exception));
            return responseHelper.getFailureResponse("Exception occurred while fetching all users!");
        }
    }

    @SuppressWarnings("unchecked")
    public ResponseEntity<T> createUserProfile(final UserProfile userProfile) {
        LOGGER.info("Initiating the progress to create user profile for request: {}", userProfile);
        try {
            final Random random = new Random();
            final int number = 10 + random.nextInt(90);
            userProfile.setUserId(StringUtils.join(StringUtils.lowerCase(userProfile.getFirstName()), number));
            userProfile.setPlan(workoutAndNutritionHelper.assignWorkoutAndNutritionWrtGoal(userProfile.getGoal()));
            final JsonNode body = auth0RestService.createUserProfile(userProfile);
            LOGGER.info("Successfully created user profile for request: {}", userProfile);
            return responseHelper.getSuccessResponse((T) "👍 User profile created successfully!");
        } catch (Exception exception) {
            LOGGER.info("Exception occurred while creating user profile for userId: {}, stack trace: {}",
                    userProfile.getUserId(), ExceptionUtils.getStackTrace(exception));
            return responseHelper.getFailureResponse("👎 Something went wrong while creating user profile!");
        }
    }

    @SuppressWarnings("unchecked")
    public ResponseEntity<T> updateUserProfile(final UserProfile updatedProfile) {
        LOGGER.info("Initiating the progress to update user profile for request: {}", updatedProfile);
        try {
            final Map<String, Object> metadata = new HashMap<>();
            if(StringUtils.isNotBlank(updatedProfile.getHeight())) {
                metadata.put("height", updatedProfile.getHeight());
            }
            if(StringUtils.isNotBlank(updatedProfile.getWeight())) {
                metadata.put("weight", updatedProfile.getWeight());
            }
            final String goal = StringUtils.isNotBlank(updatedProfile.getGoal()) ? updatedProfile.getGoal() : "Home workout";
            metadata.put("goal", goal);
            metadata.put("plan", workoutAndNutritionHelper.assignWorkoutAndNutritionWrtGoal((String) metadata.get("goal")));
            auth0RestService.updateUserMetadata(getAuth0UserId(updatedProfile.getEmail()), metadata);
            LOGGER.info("Successfully updated user profile for request: {}", updatedProfile);
            return responseHelper.getSuccessResponse((T) "👍 User profile updated successfully!");
        } catch (Exception exception) {
            LOGGER.info("Exception occurred while updating user profile for userId: {}, stack trace: {}",
                    getUsername(updatedProfile.getEmail()), ExceptionUtils.getStackTrace(exception));
            return responseHelper.getFailureResponse("👎 Something went wrong while updating user profile!");
        }
    }

    @SuppressWarnings("unchecked")
    public ResponseEntity<T> assignPlan(final String email, final Map<String, String> request) {
        LOGGER.info("Initiating the progress to assign plan: {} for: {}", request, email);
        try {
            final Map<String, Object> metadata = getUserMetadata(getAuth0UserId(email));
            final String goal;
            if (StringUtils.isBlank(request.get("goal"))) {
                LOGGER.info("Assigning default home workout plan");
                goal = "Home workout";
            } else {
                goal = request.get("goal");
            }
            metadata.put("goal", goal);
            metadata.put("plan", workoutAndNutritionHelper.assignWorkoutAndNutritionWrtGoal((String) metadata.get("goal")));
            auth0RestService.updateUserMetadata(getAuth0UserId(email), metadata);
            LOGGER.info("Successfully assigned plan: {} for: {}", request, email);
            return responseHelper.getSuccessResponse((T) "👍 Plan assigned successfully!");
        } catch (final Exception exception) {
            LOGGER.info("Exception occurred while assigning plan: {}, stack trace: {}",
                    getUsername(email), ExceptionUtils.getStackTrace(exception));
            return responseHelper.getFailureResponse("👎 Something went wrong while assigning plan!");
        }
    }

    @SuppressWarnings("unchecked")
    public ResponseEntity<T> getWorkoutAndNutritionPlanForUser(final String email) {
        LOGGER.info("Initiating the call to fetch workout and nutrition plan for: {}", email);
        try {
            final Map<String, Object> response = new HashMap<>();
            final Map<String, Object> metadata = getUserMetadata(email);
            if (ObjectUtils.isNotEmpty(metadata.get("plan"))) {
                final Map<String, Object> plan = (Map<String, Object>) metadata.get("plan");
                final Map<String, Object> workout = (Map<String, Object>) plan.get("workout");
                final Map<String, Object> nutrition = (Map<String, Object>) plan.get("nutrition");
                response.put("workout", workout);
                response.put("nutrition", nutrition);
            }
            LOGGER.info("Successfully fetched workout and nutrition plan for: {}", email);
            return responseHelper.getSuccessResponse((T) response);
        } catch (final Exception exception) {
            LOGGER.info("Exception occurred while fetching workout plan: {}, stack trace: {}",
                    getUsername(email), ExceptionUtils.getStackTrace(exception));
            return responseHelper.getFailureResponse("Exception occurred while fetching workout plan!");
        }
    }

    @SuppressWarnings("unchecked")
    public ResponseEntity<T> getWorkoutAndNutritionPlanByGoal(final String goal) {
        try {
            final Map<String, Object> response = new HashMap<>();
            response.put("plan", workoutAndNutritionHelper.assignWorkoutAndNutritionWrtGoal(goal));
            return responseHelper.getSuccessResponse((T) response);
        } catch (final Exception exception) {
            LOGGER.info("Exception occurred while fetching workout and nutrition plan by goal: {}, stack trace: {}",
                    goal, ExceptionUtils.getStackTrace(exception));
            return responseHelper.getFailureResponse("Exception occurred while fetching workout and nutrition plan by goal!");
        }
    }

    @SuppressWarnings("unchecked")
    public ResponseEntity<T> deleteMetadata(final String email) {
        try {
            final String userId = getAuth0UserId(email);
            auth0RestService.updateUserMetadata(userId, new HashMap<>());
            auth0RestService.updateUserMetadata(userId, Map.of("role", "USER"));
            return responseHelper.getSuccessResponse((T) new HashMap<>());
        } catch (final Exception exception) {
            LOGGER.info("Exception occurred while deleting metadata for user: {}, stack trace: {}",
                    getUsername(email), ExceptionUtils.getStackTrace(exception));
            return responseHelper.getFailureResponse("Exception occurred while deleting metadata!");
        }
    }

    public User getUserByEmail(final String email) {
        return CollectionUtils.isNotEmpty(auth0RestService.getUserByEmail(email)) ? auth0RestService.getUserByEmail(email).get(0) : new User();
    }

    public String getAuth0UserId(final String email) {
        return getUserByEmail(email).getId();
    }

    public String getUsername(final String email) {
        return getUserByEmail(email).getUsername();
    }

    public Map<String, Object> getUserMetadata(final String userId) {
        return auth0RestService.getUserMetadata(userId);
    }
}
