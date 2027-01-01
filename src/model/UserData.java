package model;

import java.time.LocalDate;

public class UserData {

    private int id;
    private String fullName;
    private String email;
    private String passwordHash;
    private String dob;      // yyyy-MM-dd, may be null
    private String phone;    // may be null
    private String role = "USER";
    private String status = "ACTIVE";
    private boolean locked;
    private LocalDate createdAt;
    private java.time.LocalDateTime lockUntil;
    private byte[] profilePicture;
    private boolean emailVerified;
    private int failedAttempts;
    private boolean notifyBooking = true;
    private boolean notifyTrips = true;

    public UserData() {
    }

    /** Used for sign up (passwordHash must already be hashed). */
    public UserData(String fullName, String email, String passwordHash, String dob, String phone) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.dob = dob;
        this.phone = phone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isLocked() { return locked; }
    public void setLocked(boolean locked) { this.locked = locked; }
    public java.time.LocalDateTime getLockUntil() { return lockUntil; }
    public void setLockUntil(java.time.LocalDateTime lockUntil) { this.lockUntil = lockUntil; }
    public byte[] getProfilePicture() { return profilePicture; }
    public void setProfilePicture(byte[] profilePicture) { this.profilePicture = profilePicture; }
    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }

    public int getFailedAttempts() { return failedAttempts; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }

    public boolean isNotifyBooking() { return notifyBooking; }
    public void setNotifyBooking(boolean notifyBooking) { this.notifyBooking = notifyBooking; }

    public boolean isNotifyTrips() { return notifyTrips; }
    public void setNotifyTrips(boolean notifyTrips) { this.notifyTrips = notifyTrips; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    /** "USER" -> "Passenger", "ADMIN" -> "Admin", ... */
    public String getRoleLabel() {
        if (role == null || role.isEmpty()) {
            return "";
        }
        if ("USER".equals(role)) {
            return "Passenger";
        }
        if ("ADMIN".equals(role)) {
            return "Administrator";
        }
        return role.substring(0, 1) + role.substring(1).toLowerCase();
    }

    /** "Sita Gurung" -> "SG" */
    public String getInitials() {
        if (fullName == null || fullName.isBlank()) {
            return "?";
        }
        String[] parts = fullName.trim().split("\\s+");
        String s = parts[0].substring(0, 1);
        if (parts.length > 1) {
            s += parts[parts.length - 1].substring(0, 1);
        }
        return s.toUpperCase();
    }
}
