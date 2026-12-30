package com.example;

import java.time.Clock;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class AppointmentService {
    private final Map<String, Appointment> data = new LinkedHashMap<>();
    private final Clock clock;
    public AppointmentService() { this(Clock.systemUTC()); }
    public AppointmentService(Clock clock) { this.clock = Objects.requireNonNull(clock, "clock"); }
    public boolean addAppointment(String id, Date date, String description) {
        Appointment candidate = new Appointment(id, date, description, clock);
        return data.putIfAbsent(id, candidate) == null;
    }
    public boolean deleteAppointment(String id) { return data.remove(Validation.text(id, 10, "ID")) != null; }
    public Optional<Appointment> find(String id) {
        return Optional.ofNullable(data.get(Validation.text(id, 10, "ID"))).map(Appointment::copy);
    }
    public List<Appointment> list() { return data.values().stream().map(Appointment::copy).toList(); }
    public int size() { return data.size(); }
    public void printApps() { list().forEach(System.out::println); }
}
