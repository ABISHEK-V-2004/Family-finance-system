package com.familyfinance.common.dto;

import java.io.Serializable;

/** Published to Kafka by auth-service whenever a user is created/updated. */
public class UserEvent implements Serializable {
    private Long userId;
    private String email;
    private String name;
    private String eventType; // USER_CREATED, USER_UPDATED

    public UserEvent() {}

    public UserEvent(Long userId, String email, String name, String eventType) {
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.eventType = eventType;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
}
