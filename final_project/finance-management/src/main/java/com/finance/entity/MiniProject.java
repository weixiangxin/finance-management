package com.finance.entity;

import java.util.Date;

public class MiniProject {
    private Integer miniprojectId;
    private Integer contractId;
    private String userId;
    private String workerId;
    private String reason;
    private Double rent;
    private String status;
    private Date date;


    public Integer getMiniprojectId() {
        return miniprojectId;
    }
    public void setMiniprojectId(Integer miniprojectId) {
        this.miniprojectId = miniprojectId;
    }
    public Integer getContractId() {
        return contractId;
    }
    public void setContractId(Integer contractId) {
        this.contractId = contractId;
    }
    public String getUserId() {
        return userId;
    }
    public void setUserId(String userId) {
        this.userId = userId; 
    }
    public String getWorkerId() {
        return workerId;
    }
    public void setWorkerId(String workerId) {
        this.workerId = workerId;
    }
    public String getReason() {
        return reason;
    }
    public void setReason(String reason) {
        this.reason = reason;
    }
    public Double getRent() {
        return rent;
    }
    public void setRent(Double rent) {
        this.rent = rent;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public Date getDate() {
        return date;
    }
    public void setDate(Date date) {
        this.date = date;
    }   

    }