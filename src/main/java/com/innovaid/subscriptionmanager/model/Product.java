package com.innovaid.subscriptionmanager.model;

import java.time.OffsetDateTime;

import org.springframework.cglib.core.Local;

public class Product {
    private int serialNumber;
    private ProductStatusType statusType;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private boolean archived;

    Product(
        int serialNumber,
        ProductStatusType statusType,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        boolean archived
    ){
        this.serialNumber = serialNumber;
        this.statusType = statusType;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.archived = archived;
    }

    public Product(){};

    public int getSerialNumber(){
        return this.serialNumber;
    }

    public ProductStatusType getStatusType(){
        return this.statusType;
    }

    public OffsetDateTime getCreatedAt(){
        return this.createdAt;
    }
    
    public OffsetDateTime getUpdatedAt(){
        return this.updatedAt;
    }

    public boolean getArchived(){
        return this.archived;
    }

    public void setSerialNumber(int serialNumber){
        this.serialNumber = serialNumber;
    }

    public void setStatusType(ProductStatusType statusType){
        this.statusType = statusType;
    }

    public void setCreatedAt(OffsetDateTime createdAt){
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt){
        this.updatedAt = updatedAt;
    }

    public void setArchived(boolean archived){
        this.archived = archived;
    }
}
