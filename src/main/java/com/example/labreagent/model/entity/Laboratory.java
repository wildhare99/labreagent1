package com.example.labreagent.model.entity;

import java.io.Serializable;

public class Laboratory extends BaseEntity implements Serializable {
    private String name;
    private String location;
    private String manager;
    private String phone;
    private String email;
    private String department;
    private Integer capacity;
    private String equipment;

    public Laboratory() {
        super();
    }

    public Laboratory(String name, String location, String manager) {
        this();
        this.name = name;
        this.location = location;
        this.manager = manager;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getManager() { return manager; }
    public void setManager(String manager) { this.manager = manager; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }

    @Override
    public String toString() {
        return name + " (" + location + ")";
    }
}