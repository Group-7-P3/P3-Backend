package com.innovaid.subscriptionmanager.model;

import java.time.OffsetDateTime;

public class User {
    private int id;
    private String managedBy; // Skal måske ændres til en type eller liste
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    User(
        int id,
        String managedBy,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
    ){
        this.id = id;
        this.managedBy = managedBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public User(){};

    // Getters
    public int getId(){
        return this.id;
    }
    public String getManagedBy(){
        return this.managedBy;
    }
    public OffsetDateTime getCreatedAt(){
        return this.createdAt;
    }
    public OffsetDateTime getUpdatedAt(){
        return this.updatedAt;
    }

    // Setters
    public void setId(int id){
        this.id = id;
    }
    public void setManagedBy(String managedBy){
        this.managedBy = managedBy;
    }
    public void setCreatedAt(OffsetDateTime createdAt){
        this.createdAt = createdAt;
    }
    public void setUpdatedAt(OffsetDateTime updatedAt){
        this.updatedAt = updatedAt;
    }

}
