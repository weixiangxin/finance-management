package com.finance.entity;

/**
 * 用户信息
 */
public class User extends Account {
    private String userId;
    private String name;
    private String password;
    private String department;
    private String phone;
    private String type;
    private Double money;
    private String attach;
    private Double score;
    private Double defaultsScore;
    private String role;
    private String avatar;
    private String token;
    private String status; // 审核状态: 正常, 待审核
    private String auditInfo; // 存储待审核信息的 JSON 字符串

    @Override
    public String getAvatar() {
        return avatar;
    }

    @Override
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    @Override
    public String getToken() {
        return token;
    }

    @Override
    public void setToken(String token) {
        this.token = token;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAuditInfo() { return auditInfo; }
    public void setAuditInfo(String auditInfo) { this.auditInfo = auditInfo; }

    public String getUserId() {return userId;}
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getMoney() {
        return money;
    }

    public void setMoney(Double money) {
        this.money = money;
    }

    public String getAttach() {
        return attach;
    }

    public void setAttach(String attach) {
        this.attach = attach;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public Double getDefaultsScore() {
        return defaultsScore;
    }

    public void setDefaultsScore(Double defaultsScore) {
        this.defaultsScore = defaultsScore;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}