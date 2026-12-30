package com.example;

import java.time.Clock;
import java.util.Date;
import java.util.Objects;

public final class Appointment {
    private final String id;
    private final Clock clock;
    private Date date;
    private String description;
    public Appointment(String id, Date date, String description) {
        this(id, date, description, Clock.systemUTC());
    }
    public Appointment(String id, Date date, String description, Clock clock) {
        this.id = Validation.text(id, 10, "ID");
        this.clock = Objects.requireNonNull(clock, "clock");
        setDate(date);
        setDesc(description);
    }
    private Appointment(Appointment source) {
        id = source.id; clock = source.clock;
        date = new Date(source.date.getTime()); description = source.description;
    }
    public String getId() { return id; }
    public Date getDate() { return new Date(date.getTime()); }
    public String getDesc() { return description; }
    public void setDate(Date value) {
        if (value == null || value.toInstant().isBefore(clock.instant()))
            throw new IllegalArgumentException("Appointment date cannot be null or in the past.");
        date = new Date(value.getTime());
    }
    public void setDesc(String value) { description = Validation.text(value, 50, "Description"); }
    Appointment copy() { return new Appointment(this); }
    @Override public String toString() { return "Appointment[" + id + ", " + date.toInstant() + ", " + description + "]"; }
}
