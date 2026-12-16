package com.innovaid.subscriptionmanager.repository;

import com.innovaid.subscriptionmanager.model.Activity;
import com.innovaid.subscriptionmanager.model.CreateActivityRequest;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ActivityRepository {

    private final JdbcTemplate jdbcTemplate;

    public ActivityRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    private Activity activityRowMapper(ResultSet rs, int rowNum) throws SQLException {
        Activity activity = new Activity();
        activity.setActivity(rs.getString("activity"));
        activity.setTime(rs.getObject("time", OffsetDateTime.class));
        activity.setSeconds(rs.getInt("seconds"));
        activity.setManagedBy(rs.getString("managed_by"));
        return activity;
    }

    public Activity createActivity(CreateActivityRequest request){
        return jdbcTemplate.queryForObject(
            "INSERT INTO activity (activity, time, seconds, managed_by) VALUES (?, ?, ?, COALESCE(?::text, 'INNOVAID')) RETURNING *",
            this::activityRowMapper,
            request.activity(),
            request.time(),
            request.seconds(),
            request.managedBy()
        );
    }

    
}