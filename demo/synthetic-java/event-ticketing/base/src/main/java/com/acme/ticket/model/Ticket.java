package com.acme.ticket.model;

import java.time.LocalDateTime;

public class Ticket {

    public enum State { ISSUED, CHECKED_IN, REFUNDED }

    private long id;
    private long eventId;
    private String code;
    private String holderName;
    private String holderEmail;
    private State state;
    private LocalDateTime checkedInAt;
    private String gate;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getEventId() { return eventId; }
    public void setEventId(long eventId) { this.eventId = eventId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
    public String getHolderEmail() { return holderEmail; }
    public void setHolderEmail(String holderEmail) { this.holderEmail = holderEmail; }
    public State getState() { return state; }
    public void setState(State state) { this.state = state; }
    public LocalDateTime getCheckedInAt() { return checkedInAt; }
    public void setCheckedInAt(LocalDateTime checkedInAt) { this.checkedInAt = checkedInAt; }
    public String getGate() { return gate; }
    public void setGate(String gate) { this.gate = gate; }
}
