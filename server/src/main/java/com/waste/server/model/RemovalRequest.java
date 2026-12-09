package com.waste.server.model;

public class RemovalRequest {
    private Long id;
    private long siteId;
    private RequestState state;
    private double fillLevel;      // F1: рівень заповнення (0-100)
    private double sanitaryRisk;   // F2: санітарний ризик (0-100)
    private double overdueScore;   // F3: прострочення (0-100)
    private double integralIndex;  // I: інтегральний показник
    private String createdAt;

    public RemovalRequest() {}

    public RemovalRequest(Long id, long siteId, RequestState state, double fillLevel,
                          double sanitaryRisk, double overdueScore, double integralIndex, String createdAt) {
        this.id = id;
        this.siteId = siteId;
        this.state = state;
        this.fillLevel = fillLevel;
        this.sanitaryRisk = sanitaryRisk;
        this.overdueScore = overdueScore;
        this.integralIndex = integralIndex;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getSiteId() { return siteId; }
    public void setSiteId(long siteId) { this.siteId = siteId; }

    public RequestState getState() { return state; }
    public void setState(RequestState state) { this.state = state; }

    public double getFillLevel() { return fillLevel; }
    public void setFillLevel(double fillLevel) { this.fillLevel = fillLevel; }

    public double getSanitaryRisk() { return sanitaryRisk; }
    public void setSanitaryRisk(double sanitaryRisk) { this.sanitaryRisk = sanitaryRisk; }

    public double getOverdueScore() { return overdueScore; }
    public void setOverdueScore(double overdueScore) { this.overdueScore = overdueScore; }

    public double getIntegralIndex() { return integralIndex; }
    public void setIntegralIndex(double integralIndex) { this.integralIndex = integralIndex; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}