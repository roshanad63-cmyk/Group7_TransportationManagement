package model;

import java.time.LocalDate;

/** A passenger account with its booking count (staff view-only list). */
public class PassengerInfo {

    public int id;
    public String fullName;
    public String email;
    public String phone;
    public String dob;
    public String status;
    public LocalDate createdAt;
    public int bookings;
}
