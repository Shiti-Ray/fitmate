package com.fitmate.user.model;

import java.util.Map;

public class WeeklyPlan {

    private String weekStartDate;
    private String weekEndDate;
    private Map<String, Object> dailyWorkouts;

    public String getWeekStartDate() {
        return weekStartDate;
    }

    public String getWeekEndDate() {
        return weekEndDate;
    }

    public Map<String, Object> getDailyWorkouts() {
        return dailyWorkouts;
    }

    public void setWeekStartDate(String weekStartDate) {
        this.weekStartDate = weekStartDate;
    }

    public void setWeekEndDate(String weekEndDate) {
        this.weekEndDate = weekEndDate;
    }

    public void setDailyWorkouts(Map<String, Object> dailyWorkouts) {
        this.dailyWorkouts = dailyWorkouts;
    }

    @Override
    public String toString() {
        return "WeeklyPlan{" + "weekStartDate='" + weekStartDate + '\'' + ", weekEndDate='" + weekEndDate + '\'' + ", dailyWorkouts=" + dailyWorkouts + '}';
    }
}
