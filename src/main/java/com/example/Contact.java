package com.example;

public final class Contact {
    private final String id;
    private String firstName;
    private String lastName;
    private String number;
    private String address;

    public Contact(String id, String firstName, String lastName, String number, String address) {
        this.id = Validation.text(id, 10, "ID");
        setFirstName(firstName);
        setLastName(lastName);
        setNumber(number);
        setAddress(address);
    }
    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String value) { firstName = Validation.text(value, 10, "firstName"); }
    public String getLastName() { return lastName; }
    public void setLastName(String value) { lastName = Validation.text(value, 10, "lastName"); }
    public String getNumber() { return number; }
    public void setNumber(String value) { number = Validation.phone(value); }
    public String getAddress() { return address; }
    public void setAddress(String value) { address = Validation.text(value, 30, "address"); }
    /** Compatibility alias for the coursework spelling. */
    @Deprecated public String getAddres() { return getAddress(); }
    Contact copy() { return new Contact(id, firstName, lastName, number, address); }
    @Override public String toString() { return "Contact[" + id + ", " + firstName + "]"; }
}
