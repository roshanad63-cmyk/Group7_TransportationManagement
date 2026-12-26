package model;

import java.time.LocalDate;

/** A staff member, driver or helper account. */
public class StaffInfo {

    public int id;
    public String fullName;
    public String email;
    public String phone;
    public String role;          // STAFF, DRIVER, HELPER
    public String licenseNo;
    public String availability;  // AVAILABLE, UNAVAILABLE
    public String status;        // ACTIVE, SUSPENDED, INACTIVE
    public LocalDate createdAt;
}
