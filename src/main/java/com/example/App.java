package com.example;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;

/** Deterministic demonstration with fictional contact details and an explicit clock. */
public final class App {
    private App() {}
    public static void main(String[] args) {
        ContactService contacts = new ContactService();
        contacts.addContact("C001", "Alex", "River", "2025550142", "10 Example Lane");
        System.out.println("Contact added; count = " + contacts.size());
        System.out.println("Duplicate ID accepted = " + contacts.addContact("C001", "Sam", "Lake", "2025550184", "20 Sample Way"));
        contacts.updateContactFirstName("C001", "Avery");
        System.out.println("Updated contact: " + contacts.find("C001").orElseThrow());
        TaskService tasks = new TaskService();
        tasks.addTask("T001", "Review catalog", "Check the sample course list");
        tasks.updateTaskDescription("T001", "Complete review and record findings");
        System.out.println("Task: " + tasks.find("T001").orElseThrow());
        Clock clock = Clock.fixed(Instant.parse("2030-01-01T12:00:00Z"), ZoneOffset.UTC);
        AppointmentService appointments = new AppointmentService(clock);
        appointments.addAppointment("A001", Date.from(clock.instant().plusSeconds(3600)), "Portfolio review");
        System.out.println("Appointment (fixed demonstration clock): " + appointments.find("A001").orElseThrow());
        contacts.deleteContact("C001");
        System.out.println("Contact deleted; count = " + contacts.size());
        System.out.println("All records are in memory and are discarded when the process exits.");
    }
}
