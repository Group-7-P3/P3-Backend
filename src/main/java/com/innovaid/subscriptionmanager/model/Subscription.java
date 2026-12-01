package com.innovaid.subscriptionmanager.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;


// Dummy data
public class Subscription{

    private int licenseKey;
    private int userId;
    private SubscriptionType type;
    private int maxDevices;
    private OffsetDateTime createdAt; // 
    private OffsetDateTime updatedAt;
    private LocalDate expiresAt;
    private int customerId;

    Subscription(
        int licenseKey,
        int userId,
        SubscriptionType type,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        LocalDate expiresAt,
        int customerId
    ){
        this.licenseKey = licenseKey;
        this.userId = userId;
        this.type = type;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.expiresAt = expiresAt;
        this.customerId = customerId;
    }

    // Parameter-less constructor for setting values with spring
    public Subscription(){}

    // Getter functions to keep fields private;

    public int getLicenseKey(){
        return this.licenseKey;
    }

    public int getUserId(){
        return this.userId;
    }

    public SubscriptionType getType(){
        return this.type;
    }

    public OffsetDateTime getCreatedAt(){
        return this.createdAt;
    }

    public OffsetDateTime getUpdatedAt(){
        return this.updatedAt;
    }

    public LocalDate getExpiresAt(){
        return this.expiresAt;
    }

    public int getCustomerId(){
        return this.customerId;
    }

    // Setter functions to keep fields private;

    public void setLicenseKey(int licenseKey){
        this.licenseKey = licenseKey;
    }

    public void setUserId(int userId){
        this.userId = userId;
    }

    public void setType(SubscriptionType type){
        this.type = type;
    }

    public void setCreatedAt(OffsetDateTime createdAt){
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt){
        this.updatedAt = updatedAt;
    }

    public void setExpiresAt(LocalDate expiresAt){
        this.expiresAt = expiresAt;
    }

    public void setCustomerId(int customerId){
        this.customerId = customerId;
    }

}

