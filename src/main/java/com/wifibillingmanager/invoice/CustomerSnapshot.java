package com.wifibillingmanager.invoice;

public class CustomerSnapshot {

    private String name;
    private String address;
    private String connectionId;
    private String phoneNumber;
    private String internetSpeed;
    private String existingCustomerId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getConnectionId() {
        return connectionId;
    }

    public void setConnectionId(String connectionId) {
        this.connectionId = connectionId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getInternetSpeed() {
        return internetSpeed;
    }

    public void setInternetSpeed(String internetSpeed) {
        this.internetSpeed = internetSpeed;
    }

    public String getExistingCustomerId() {
        return existingCustomerId;
    }

    public void setExistingCustomerId(String existingCustomerId) {
        this.existingCustomerId = existingCustomerId;
    }
}
