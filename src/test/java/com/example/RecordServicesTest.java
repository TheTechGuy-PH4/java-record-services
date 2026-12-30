package com.example;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class RecordServicesTest {
    private static final Instant NOW = Instant.parse("2030-01-01T00:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private Contact contact() { return new Contact("C1", "Alex", "River", "2025550142", "10 Example Lane"); }
    private Task task() { return new Task("T1", "Review", "Review the sample"); }
    @ParameterizedTest @NullAndEmptySource @ValueSource(strings={" ","12345678901"})
    void rejectsInvalidIds(String id) {
        assertThrows(IllegalArgumentException.class, () -> new Contact(id,"Alex","River","2025550142","Lane"));
        assertThrows(IllegalArgumentException.class, () -> new Task(id,"Review","Sample"));
        assertThrows(IllegalArgumentException.class, () -> new Appointment(id,Date.from(NOW),"Review",CLOCK));
    }
    @Test void contactAcceptsExactLimits() {
        Contact c = new Contact("1".repeat(10),"F".repeat(10),"L".repeat(10),"0123456789","A".repeat(30));
        assertEquals(10,c.getId().length()); assertEquals("0123456789",c.getNumber()); assertEquals(30,c.getAddress().length());
    }
    @ParameterizedTest @NullAndEmptySource @ValueSource(strings={" ","123456789", "12345678901", "12345x7890", "１２３４５６７８９０"})
    void rejectsNonTenDigitPhones(String value) { Contact c=contact(); assertThrows(IllegalArgumentException.class,()->c.setNumber(value)); assertEquals("2025550142",c.getNumber()); }
    @Test void invalidContactUpdatesLeaveOriginalValues() {
        Contact c=contact();
        assertThrows(IllegalArgumentException.class,()->c.setFirstName("x".repeat(11)));
        assertThrows(IllegalArgumentException.class,()->c.setLastName(null));
        assertThrows(IllegalArgumentException.class,()->c.setAddress("x".repeat(31)));
        assertEquals("Alex",c.getFirstName()); assertEquals("River",c.getLastName()); assertEquals("10 Example Lane",c.getAddress());
    }
    @Test void validContactSettersStoreValues() {
        Contact c=contact();c.setFirstName("Sam");c.setLastName("Lake");c.setNumber("2025550184");c.setAddress("20 Sample Way");
        assertEquals("Sam",c.getFirstName());assertEquals("Lake",c.getLastName());assertEquals("2025550184",c.getNumber());assertEquals("20 Sample Way",c.getAddress());
    }
    @Test void taskBoundariesAndFailedChanges() {
        Task t=new Task("1".repeat(10),"n".repeat(20),"d".repeat(50));
        assertEquals(20,t.getTaskName().length());assertEquals(50,t.getTaskDesc().length());
        assertThrows(IllegalArgumentException.class,()->t.setTaskName("x".repeat(21)));
        assertThrows(IllegalArgumentException.class,()->t.setTaskDesc("x".repeat(51)));
        assertEquals(50,t.getTaskDesc().length());
    }
    @ParameterizedTest @NullAndEmptySource @ValueSource(strings={" "})
    void taskFieldsMustHaveContent(String value) { Task t=task(); assertThrows(IllegalArgumentException.class,()->t.setTaskName(value)); assertThrows(IllegalArgumentException.class,()->t.setTaskDesc(value)); }
    @Test void appointmentAcceptsNowAndFutureRejectsPast() {
        assertEquals(Date.from(NOW),new Appointment("A1",Date.from(NOW),"Now",CLOCK).getDate());
        assertDoesNotThrow(()->new Appointment("A2",Date.from(NOW.plusSeconds(1)),"Future",CLOCK));
        assertThrows(IllegalArgumentException.class,()->new Appointment("A3",Date.from(NOW.minusMillis(1)),"Past",CLOCK));
        assertThrows(IllegalArgumentException.class,()->new Appointment("A4",null,"Missing",CLOCK));
    }
    @Test void appointmentDateIsDefensivelyCopiedBothWays() {
        Date input=Date.from(NOW.plusSeconds(60));Appointment a=new Appointment("A1",input,"Review",CLOCK);
        input.setTime(0);Date returned=a.getDate();returned.setTime(0);
        assertEquals(NOW.plusSeconds(60),a.getDate().toInstant());
        assertThrows(IllegalArgumentException.class,()->a.setDate(Date.from(NOW.minusSeconds(1))));
        assertEquals(NOW.plusSeconds(60),a.getDate().toInstant());
    }
    @Test void appointmentDescriptionBoundaries() {
        Appointment a=new Appointment("A1",Date.from(NOW),"d".repeat(50),CLOCK);
        assertThrows(IllegalArgumentException.class,()->a.setDesc("x".repeat(51)));
        assertThrows(IllegalArgumentException.class,()->a.setDesc(" "));
        a.setDesc("Updated");assertEquals("Updated",a.getDesc());
    }
    @Test void contactServiceRejectsDuplicateIdsAndDerivesSize() {
        ContactService s=new ContactService();assertTrue(s.addContact("C1","Alex","River","2025550142","Lane"));
        assertFalse(s.addContact("C1","Sam","Lake","2025550184","Other"));assertEquals(1,s.size());assertEquals("Alex",s.find("C1").orElseThrow().getFirstName());
        assertFalse(s.deleteContact("XX"));assertEquals(1,s.size());assertTrue(s.deleteContact("C1"));assertEquals(0,s.size());assertFalse(s.deleteContact("C1"));
    }
    @Test void contactServiceUpdatesValuesAndPreservesOnFailure() {
        ContactService s=new ContactService();s.addContact("C1","Alex","River","2025550142","Lane");
        assertTrue(s.updateContactFirstName("C1","Sam"));assertTrue(s.updateContactLastName("C1","Lake"));assertTrue(s.updateContactNumber("C1","2025550184"));assertTrue(s.updateContactAddress("C1","Other"));
        assertThrows(IllegalArgumentException.class,()->s.updateContactNumber("C1","wrong"));
        Contact c=s.find("C1").orElseThrow();assertEquals("Sam",c.getFirstName());assertEquals("Lake",c.getLastName());assertEquals("2025550184",c.getNumber());assertEquals("Other",c.getAddress());
        assertFalse(s.updateContactFirstName("XX","Sam"));assertTrue(s.find("XX").isEmpty());
    }
    @Test void contactReadResultsCannotMutateStoredRecords() {
        ContactService s=new ContactService();s.addContact("C1","Alex","River","2025550142","Lane");
        s.find("C1").orElseThrow().setFirstName("Changed");s.list().getFirst().setLastName("Changed");
        assertEquals("Alex",s.find("C1").orElseThrow().getFirstName());assertEquals("River",s.find("C1").orElseThrow().getLastName());assertThrows(UnsupportedOperationException.class,()->s.list().clear());
    }
    @Test void taskServiceDuplicateUpdateDeleteAndIsolation() {
        TaskService s=new TaskService();assertTrue(s.addTask("T1","Review","Sample"));assertFalse(s.addTask("T1","Other","Other"));assertEquals(1,s.size());
        assertTrue(s.updateTaskName("T1","Updated"));assertTrue(s.updateTaskDescription("T1","Updated description"));
        assertThrows(IllegalArgumentException.class,()->s.updateTaskDescription("T1",""));assertEquals("Updated description",s.find("T1").orElseThrow().getTaskDesc());
        s.list().getFirst().setTaskName("Outside");assertEquals("Updated",s.find("T1").orElseThrow().getTaskName());
        assertFalse(s.updateTaskName("XX","Name"));assertTrue(s.find("XX").isEmpty());assertTrue(s.deleteTask("T1"));assertFalse(s.deleteTask("T1"));assertEquals(0,s.size());
    }
    @Test void appointmentServiceDuplicateDeleteAndDateIsolation() {
        AppointmentService s=new AppointmentService(CLOCK);Date date=Date.from(NOW.plusSeconds(1));
        assertTrue(s.addAppointment("A1",date,"Review"));assertFalse(s.addAppointment("A1",date,"Other"));date.setTime(0);
        assertEquals(1,s.size());assertEquals(NOW.plusSeconds(1),s.find("A1").orElseThrow().getDate().toInstant());
        s.list().getFirst().setDesc("Outside");assertEquals("Review",s.find("A1").orElseThrow().getDesc());assertTrue(s.find("XX").isEmpty());
        assertTrue(s.deleteAppointment("A1"));assertFalse(s.deleteAppointment("A1"));assertEquals(0,s.size());
    }
    @Test void readingAnExistingAppointmentDoesNotRevalidateItAgainstLaterTime() {
        class MovingClock extends Clock {
            private Instant now=NOW;
            @Override public ZoneId getZone() { return ZoneOffset.UTC; }
            @Override public Clock withZone(ZoneId zone) { return Clock.fixed(now,zone); }
            @Override public Instant instant() { return now; }
        }
        MovingClock clock=new MovingClock();AppointmentService s=new AppointmentService(clock);
        s.addAppointment("A1",Date.from(NOW.plusSeconds(1)),"Review");clock.now=NOW.plusSeconds(2);
        assertEquals(NOW.plusSeconds(1),s.find("A1").orElseThrow().getDate().toInstant());
        assertThrows(IllegalArgumentException.class,()->s.addAppointment("A2",Date.from(NOW.plusSeconds(1)),"Past"));
    }
    @Test void serviceInstancesAreIndependent() {
        TaskService first=new TaskService(),second=new TaskService();first.addTask("T1","Review","Sample");assertEquals(0,second.size());
    }
}
