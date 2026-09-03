package com.finance.entity;

/**
 * 管理员信息
 */
public class Worker extends Account {
    private String workerId;
    private String name;
    private String password;
    private String department;
    private String phone;
    private String role;

    //非数据字段
    private String ids;
    private String[] idsArr;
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

    public String[] getIdsArr() {
        return idsArr;
    }

    public void setIdsArr(String[] idsArr) {
        this.idsArr = idsArr;
    }

    public String getIds() {
        return ids;
    }

    public void setIds(String ids) {
        this.ids = ids;
    }

    public String getWorkerId() {
        return workerId;
    }

    public void setWorkerId(String workerId) {
        this.workerId = workerId;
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

    public String getDepartment() {return department;}

    public void setDepartment(String department) {
        this.department = department;
    }
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String getRole() {return role;}

    public void setRole(String role) {this.role = role;}

}