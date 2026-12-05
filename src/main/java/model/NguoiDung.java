package model;

import java.sql.Timestamp;

/**
 * Tài khoản người dùng. role = QUAN_TRI | NGUOI_THUE, status = 1 (hoạt động) | 0 (bị khóa).
 */
public class NguoiDung {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String phone;
    private String email;
    private String address;
    private String role;
    private boolean status;
    private Timestamp createdAt;

    public NguoiDung() {
    }

    public NguoiDung(int id, String username, String fullName, String phone, String email, String address,
            String role, boolean status, Timestamp createdAt) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    /** Dùng trong EL: ${sessionScope.currentUser.admin} */
    public boolean isAdmin() {
        return "QUAN_TRI".equalsIgnoreCase(role);
    }

    public boolean isTenant() {
        return "NGUOI_THUE".equalsIgnoreCase(role);
    }

    public boolean isActive() {
        return status;
    }

    @Override
    public String toString() {
        return "NguoiDung [id=" + id + ", username=" + username + ", fullName=" + fullName + ", role=" + role + "]";
    }
}
