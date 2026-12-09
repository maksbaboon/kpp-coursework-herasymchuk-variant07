package com.waste.server.model;

public class Trip {
    private Long id;
    private long requestId;
    private long vehicleId;
    private String scheduledDate;
    private String driverName;

    public Trip() {}

    public Trip(Long id, long requestId, long vehicleId, String scheduledDate, String driverName) {
        this.id = id;
        this.requestId = requestId;
        this.vehicleId = vehicleId;
        this.scheduledDate = scheduledDate;
        this.driverName = driverName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getRequestId() { return requestId; }
    public void setRequestId(long requestId) { this.requestId = requestId; }

    public long getVehicleId() { return vehicleId; }
    public void setVehicleId(long vehicleId) { this.vehicleId = vehicleId; }

    public String getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(String scheduledDate) { this.scheduledDate = scheduledDate; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
}