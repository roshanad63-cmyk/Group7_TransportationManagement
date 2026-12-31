package model;

import java.time.LocalDate;

/** One staff member: a row of the users table whose role is STAFF. */
public class StaffMember {

    public static final String ACTIVE = "ACTIVE";
    public static final String INACTIVE = "INACTIVE";

    private int id;
    private String fullName;
    private String email;
    private String phone;
    private String status = ACTIVE;
    private LocalDate joined;

    // Used only for drivers and helpers.
    private String role;
    private String address = "";
    private String licenceNumber = "";
    private String availability = "AVAILABLE";

    public StaffMember() {
    }

    public StaffMember(String fullName, String email, String phone, String status) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getJoined() { return joined; }
    public void setJoined(LocalDate joined) { this.joined = joined; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getLicenceNumber() { return licenceNumber; }
    public void setLicenceNumber(String licenceNumber) { this.licenceNumber = licenceNumber; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    /** "ACTIVE" -> "Active" (what the table and the dropdown show). */
    public String getStatusLabel() {
        return statusLabel(status);
    }

    public static String statusLabel(String status) {
        if (status == null || status.isEmpty()) {
            return "";
        }
        return status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();
    }
    
    private String address = "";
    private String role = "DRIVER";
    private String licenceNumber = "";
    private String availability = "AVAILABLE";

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getLicenceNumber() { return licenceNumber; }
    public void setLicenceNumber(String licenceNumber) { this.licenceNumber = licenceNumber; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
}
