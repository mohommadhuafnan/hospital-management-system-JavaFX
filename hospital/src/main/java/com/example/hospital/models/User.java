package com.example.hospital.models;

import com.example.hospital.enums.UserRole;
import java.time.LocalDateTime;
import java.sql.Date;

public class User {
    private int id;
    private String username;
    private String password;
    private UserRole role;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String gender;
    private Date dateOfBirth;
    private LocalDateTime createdAt;
    private LocalDateTime registrationDate;
    private LocalDateTime lastLogin;
    private boolean isActive;
    private String profilePicture;

    // Constructors
    public User() {
        this.isActive = true;
        this.role = UserRole.USER; // Default role
        this.createdAt = LocalDateTime.now();
    }

    public User(int id, String username, String password, UserRole role,
                String fullName, String email, String phone) {
        this();
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    // Constructor with all fields
    public User(int id, String username, String password, UserRole role,
                String fullName, String email, String phone, String address,
                String gender, Date dateOfBirth, LocalDateTime createdAt,
                LocalDateTime registrationDate, LocalDateTime lastLogin,
                boolean isActive, String profilePicture) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.createdAt = createdAt;
        this.registrationDate = registrationDate;
        this.lastLogin = lastLogin;
        this.isActive = isActive;
        this.profilePicture = profilePicture;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Date getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(Date dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDateTime registrationDate) { this.registrationDate = registrationDate; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }

    // Helper methods
    public String getDisplayName() {
        return fullName != null && !fullName.trim().isEmpty() ? fullName : username;
    }

    public int getAge() {
        if (dateOfBirth == null) return 0;
        java.time.LocalDate birthDate = dateOfBirth.toLocalDate();
        java.time.LocalDate now = java.time.LocalDate.now();
        return java.time.Period.between(birthDate, now).getYears();
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public boolean isDoctor() {
        return role == UserRole.DOCTOR;
    }

    public boolean isPatient() {
        return role == UserRole.PATIENT;
    }

    public boolean isStaff() {
        return role == UserRole.STAFF;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role=" + role +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", isActive=" + isActive +
                '}';
    }

    // Builder pattern for easy object creation (optional)
    public static class Builder {
        private int id;
        private String username;
        private String password;
        private UserRole role = UserRole.USER;
        private String fullName;
        private String email;
        private String phone;
        private String address;
        private String gender;
        private Date dateOfBirth;
        private boolean isActive = true;

        public Builder withUsername(String username) {
            this.username = username;
            return this;
        }

        public Builder withPassword(String password) {
            this.password = password;
            return this;
        }

        public Builder withRole(UserRole role) {
            this.role = role;
            return this;
        }

        public Builder withFullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder withEmail(String email) {
            this.email = email;
            return this;
        }

        public Builder withPhone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder withAddress(String address) {
            this.address = address;
            return this;
        }

        public Builder withGender(String gender) {
            this.gender = gender;
            return this;
        }

        public Builder withDateOfBirth(Date dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }

        public Builder withActive(boolean isActive) {
            this.isActive = isActive;
            return this;
        }

        public User build() {
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setRole(role);
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setAddress(address);
            user.setGender(gender);
            user.setDateOfBirth(dateOfBirth);
            user.setActive(isActive);
            return user;
        }
    }

    // Static factory method
    public static Builder builder() {
        return new Builder();
    }
}