package com.innovaid.subscriptionmanager.model;

import java.time.OffsetDateTime;

public class Activity {
    private String activity;
    private OffsetDateTime time;
    private int seconds;
    private String managedBy;

    public Activity(){}

    // Getters
    public String getActivity(){
        return this.activity;
    }
    public OffsetDateTime getTime(){
        return this.time;
    }
    public int getSeconds(){
        return this.seconds;
    }
    public String getManagedBy(){
        return this.managedBy;
    }
    // Setters
    public void setActivity(String activity){
        this.activity = activity;
    }
    public void setTime(OffsetDateTime time){
        this.time = time;
    }
    public void setSeconds(int seconds){
        this.seconds = seconds;
    }
    public void setManagedBy(String managedBy){
        this.managedBy = managedBy;
    }


}
