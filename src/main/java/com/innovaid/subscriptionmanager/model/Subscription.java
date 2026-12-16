package com.innovaid.subscriptionmanager.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;




// Dummy data
public class Subscription{

    private int id;
    private String licenseKey;
    private int userId;
    private SubscriptionType type;
    private OffsetDateTime createdAt; // 
    private OffsetDateTime updatedAt;
    private LocalDate expiresAt;
    private int customerId;
    private boolean autoRenew;
    private String paymentProvider;
    private String externalPaymentReference;
    private boolean archived;

    Subscription(
        int id,
        String licenseKey,
        int userId,
        SubscriptionType type,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        LocalDate expiresAt,
        int customerId,
        boolean autoRenew,
        String paymentProvider,
        String externalPaymentReference,
        boolean archived
    ){
        this.id = id;
        this.licenseKey = licenseKey;
        this.userId = userId;
        this.type = type;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.expiresAt = expiresAt;
        this.customerId = customerId;
        this.autoRenew = autoRenew;
        this.paymentProvider = paymentProvider;
        this.externalPaymentReference = externalPaymentReference;
        this.archived = archived;

    }

    // Parameter-less constructor for setting values with spring
    public Subscription(){}

    // Getter functions to keep fields private;

    public int getId(){
        return this.id;
    }

    public String getLicenseKey(){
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

    public boolean isAutoRenew(){
        return this.autoRenew;
    }

    public String getPaymentProvider(){
        return this.paymentProvider;
    }

    public String getExternalPaymentReference(){
        return this.externalPaymentReference;
    }

    public boolean getArchived(){
        return this.archived;
    }

    // Setter functions to keep fields private;

    public void setId(int id){
        this.id = id;
    }

    public void setLicenseKey(String licenseKey){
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

    public void setAutoRenew(boolean autoRenew){
        this.autoRenew = autoRenew;
    }

    public void setPaymentProvider(String paymentProvider){
        this.paymentProvider = paymentProvider;
    }

    public void setExternalPaymentReference(String externalPaymentReference){
        this.externalPaymentReference = externalPaymentReference;
    }

    public void setArchived(boolean archived){
        this.archived = archived;
    }

}

