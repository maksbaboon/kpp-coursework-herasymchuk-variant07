package com.waste.client.model;

public class ContainerSite {
    private Long id;
    private String code;
    private String address;
    private String district;
    private int containersCount;

    public ContainerSite() {}

    public ContainerSite(Long id, String code, String address, String district, int containersCount) {
        this.id = id;
        this.code = code;
        this.address = address;
        this.district = district;
        this.containersCount = containersCount;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public int getContainersCount() { return containersCount; }
    public void setContainersCount(int containersCount) { this.containersCount = containersCount; }
}