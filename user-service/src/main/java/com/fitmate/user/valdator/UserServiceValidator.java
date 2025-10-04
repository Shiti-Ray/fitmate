package com.fitmate.user.valdator;

import com.fitmate.user.model.UserProfile;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class UserServiceValidator<T> {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserServiceValidator.class);

    private static final String EMAIL_PATTERN = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z](2,)$";
    final Pattern pattern = Pattern.compile(EMAIL_PATTERN);

    public Map<String, String> createUserProfileValidator(final UserProfile userProfile) {
        Map<String, String> errorMap = new HashMap<>();
        if (StringUtils.isBlank(userProfile.getEmail())) {
            errorMap.put("EMAIL_MISSING", "🤷 Please enter email!");
        }
        if (StringUtils.isNotBlank(userProfile.getEmail())) {
            final String email = userProfile.getEmail();
            final Matcher matcher = pattern.matcher(email);
            if (!matcher.matches()) {
                errorMap.put("EMAIL_MISSING", "🙆 Please enter valid email someone@example.com!");
            }
        }
        if (StringUtils.isBlank(userProfile.getFirstName())) {
            errorMap.put("FIRST_NAME_MISSING", "🤷 Please enter first name!");
        }
        if (StringUtils.isBlank(userProfile.getLastName())) {
            errorMap.put("LAST_NAME_MISSING", "🤷 Please enter last name!");
        }
        if (StringUtils.isBlank(userProfile.getRole())) {
            errorMap.put("ROLE_MISSING", "🤷 Please enter role!");
        }
        if (StringUtils.isBlank(userProfile.getGoal())) {
            LOGGER.info("CREATE_USER_PROFILE: Goal is blank default goal and plan will be set for user: {}", userProfile.getEmail());
        }
        return errorMap;
    }

    public Map<String, String> updateUserProfile(final UserProfile userProfile) {
        Map<String, String> errorMap = new HashMap<>();
        if (StringUtils.isBlank(userProfile.getEmail())) {
            errorMap.put("EMAIL_MISSING", "🤷 Please enter email!");
        }
        if (StringUtils.isNotBlank(userProfile.getEmail()) && StringUtils.isBlank(userProfile.getGoal())) {
            LOGGER.info("UPDATE_USER_PROFILE: Goal is blank default goal and plan will be set for user: {}", userProfile.getEmail());
        }
        return errorMap;
    }

}
