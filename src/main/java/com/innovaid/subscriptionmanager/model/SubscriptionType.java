package com.innovaid.subscriptionmanager.model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum SubscriptionType {
    HOME("home", 6),
    HOME_PLUS("home+", 6),
    PRO("pro", 24),
    PRO_PLUS("pro+", 24);
    
    private final String type;
    private final int maxDevices;

    SubscriptionType(String type, int maxDevices){
        this.type = type;
        this.maxDevices = maxDevices;
    }

    @JsonValue // Får Spring til at bruge funktionen når 
    public String getDbTypeValue(){
        return this.type;
    }

    public int getMaxDevices(){
        return this.maxDevices;
    }

    public static SubscriptionType getTypeFromString(String text){
        for (SubscriptionType value : SubscriptionType.values()){
            if (value.type.equals(text)){
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown subscription type: " + text);
    }
}
