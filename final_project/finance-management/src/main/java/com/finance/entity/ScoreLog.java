package com.finance.entity;

import java.util.Date;

public class ScoreLog {
    private Integer id;
    private String userId;
    private String type; // 'INCREASE' or 'DECREASE'
    private Double amount;
    private String reason;
    private Date time;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Date getTime() { return time; }
    public void setTime(Date time) { this.time = time; }
}
