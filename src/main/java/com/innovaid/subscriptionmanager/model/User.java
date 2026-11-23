package com.innovaid.subscriptionmanager.model;

import java.time.LocalDateTime;

public class User {
    private int id;
    private int customerId;
    private String managedBy; // Skal måske ændres til en type eller liste
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    User(
        int id,
        int customerId,
        String managedBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ){
        this.id = id;
        this.customerId = customerId;
        this.managedBy = managedBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public User(){};

    // Getters
    public int getId(){
        return this.id;
    }
    public int getCustomerId(){
        return this.customerId;
    }
    public String getManagedBy(){
        return this.managedBy;
    }
    public LocalDateTime getCreatedAt(){
        return this.createdAt;
    }
    public LocalDateTime getUpdatedAt(){
        return this.updatedAt;
    }

    // Setters
    public void setId(int id){
        this.id = id;
    }
    public void setCustomerId(int customerId){
        this.customerId = customerId;
    }
    public void setManagedBy(String managedBy){
        this.managedBy = managedBy;
    }
    public void setCreatedAt(LocalDateTime createdAt){
        this.createdAt = createdAt;
    }
    public void setUpdatedAt(LocalDateTime updatedAt){
        this.updatedAt = updatedAt;
    }

}
