package com.innovaid.subscriptionmanager.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.innovaid.subscriptionmanager.model.CreateUserRequest;
import com.innovaid.subscriptionmanager.model.User;

@Repository 
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate; 
    }

    private User userRowMapper(ResultSet rs, int rowNum) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setManagedBy(rs.getString("managed_by"));
        user.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        user.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        user.setArchived(rs.getBoolean("archived"));           
        return user;
    }

    public User getUser(int id){
        User user = jdbcTemplate.queryForObject(
            "SELECT * FROM \"user\" WHERE id = ?",
            this::userRowMapper,
            id
        );
        return user;
    }

    public User createUser(CreateUserRequest createUserRequest){
        User user = jdbcTemplate.queryForObject(
            "INSERT INTO \"user\" (managed_by) VALUES (?) RETURNING *",
            this::userRowMapper,
            createUserRequest.managedBy()
        );
        return user;
    }

    public List<String> getGroups(){
        List<String> groups = 
        jdbcTemplate.queryForList(
            "SELECT name FROM \"group\"",
            String.class);
        return groups;
    }



    
}
