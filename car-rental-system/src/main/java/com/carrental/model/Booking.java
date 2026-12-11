package com.carrental.model;

public class Booking {
    private final int id;
    private final int vehicleId;
    private final String vehicleName;
    private final String customerName;
    private final String customerEmail;
    private final String customerPhone;
    private final int days;
    private final double totalCost;
    private final String status;

    public Booking(int id, int vehicleId, String vehicleName, String customerName,
                   String customerEmail, String customerPhone, int days, double totalCost, String status) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.vehicleName = vehicleName;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.days = days;
        this.totalCost = totalCost;
        this.status = status;
    }

    public int getId() { return id; }
    public int getVehicleId() { return vehicleId; }
    public String getVehicleName() { return vehicleName; }
    public String getCustomerName() { return customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public String getCustomerPhone() { return customerPhone; }
    public int getDays() { return days; }
    public double getTotalCost() { return totalCost; }
    public String getStatus() { return status; }
}
