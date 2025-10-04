package com.fitmate.user.controller;

import com.fitmate.user.helper.ResponseHelper;
import com.fitmate.user.model.ResponseEntity;
import com.fitmate.user.model.UserProfile;
import com.fitmate.user.service.UserService;
import com.fitmate.user.valdator.UserServiceValidator;
import org.apache.commons.collections4.MapUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("api/v1")
public class UserServiceController<T> {

    private final UserServiceValidator<T> userServiceValidator;
    private final UserService<T> userService;
    private final ResponseHelper<T> responseHelper;

    public UserServiceController(final UserServiceValidator<T> userServiceValidator, final UserService<T> userService, final ResponseHelper<T> responseHelper) {
        this.userServiceValidator = userServiceValidator;
        this.responseHelper = responseHelper;
        this.userService = userService;
    }

    @GetMapping("user/{email}")
    public ResponseEntity<T> getUserProfile(@PathVariable final String email) {
        return userService.getUserProfile(email);
    }

    @GetMapping("/all/grouped")
    public ResponseEntity<T> getAllUsers() {
        return userService.getAllUsers();
    }

    @PostMapping("/user")
    public ResponseEntity<T> createUserProfile(@RequestBody final UserProfile userProfile) {
        final Map<String, String> errorMap = userServiceValidator.createUserProfileValidator(userProfile);
        if (MapUtils.isNotEmpty(errorMap)) {
            return responseHelper.getBadRequestResponse(errorMap);
        }
        return userService.createUserProfile(userProfile);
    }

    @PutMapping("updateUser/{email}")
    public ResponseEntity<T> updateUserProfile(@RequestBody final UserProfile updatedProfile) {
        final Map<String, String> errorMap = userServiceValidator.updateUserProfile(updatedProfile);
        if (MapUtils.isNotEmpty(errorMap)) {
            return  responseHelper.getBadRequestResponse(errorMap);
        }
        return userService.updateUserProfile(updatedProfile);
    }

    @PutMapping("assignPlan/{email}")
    public ResponseEntity<T> assignPlan(@PathVariable final String email, @RequestBody final Map<String, String> request) {
        return userService.assignPlan(email, request);
    }

    @GetMapping("getWorkoutAndNutritionPlanForUser/{email}")
    public ResponseEntity<T> getWorkoutAndNutritionPlanForUser(@PathVariable final String email) {
        return userService.getWorkoutAndNutritionPlanForUser(email);
    }

    @GetMapping("getWorkoutAndNutritionPlanByGoal/{goal}")
    public ResponseEntity<T> getWorkoutAndNutritionPlanByGoal(@PathVariable final String goal) {
        return userService.getWorkoutAndNutritionPlanByGoal(goal);
    }

    // for testing
    @PutMapping("deleteMetadata/{email}")
    public ResponseEntity<T> deleteMetadata(@PathVariable final String email) {
        return userService.deleteMetadata(email);
    }
}
