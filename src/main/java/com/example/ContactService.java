package com.example;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Single-process, in-memory service. Returned records are independent copies. */
public final class ContactService {
    private final Map<String, Contact> data = new LinkedHashMap<>();
    public boolean addContact(String id, String firstName, String lastName, String number, String address) {
        Contact candidate = new Contact(id, firstName, lastName, number, address);
        return data.putIfAbsent(id, candidate) == null;
    }
    public boolean deleteContact(String id) { return data.remove(Validation.text(id, 10, "ID")) != null; }
    public Optional<Contact> find(String id) {
        return Optional.ofNullable(data.get(Validation.text(id, 10, "ID"))).map(Contact::copy);
    }
    public List<Contact> list() { return data.values().stream().map(Contact::copy).toList(); }
    public int size() { return data.size(); }
    public boolean updateContactFirstName(String id, String value) {
        Contact item = data.get(Validation.text(id, 10, "ID"));
        if (item == null) return false;
        item.setFirstName(value);
        return true;
    }
    public boolean updateContactLastName(String id, String value) {
        Contact item = data.get(Validation.text(id, 10, "ID"));
        if (item == null) return false;
        item.setLastName(value);
        return true;
    }
    public boolean updateContactNumber(String id, String value) {
        Contact item = data.get(Validation.text(id, 10, "ID"));
        if (item == null) return false;
        item.setNumber(value);
        return true;
    }
    public boolean updateContactAddress(String id, String value) {
        Contact item = data.get(Validation.text(id, 10, "ID"));
        if (item == null) return false;
        item.setAddress(value);
        return true;
    }
    public void printContacts() { list().forEach(System.out::println); }
}
