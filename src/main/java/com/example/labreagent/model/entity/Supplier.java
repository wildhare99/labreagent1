package com.example.labreagent.model.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Supplier extends BaseEntity implements Serializable {
    private String name;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String website;
    private List<String> suppliedReagents = new ArrayList<>();
    private Double rating;
    private String paymentTerms;
    private Double deliveryTime; // Дни
    private String reliability; // Надежность поставщика

    public Supplier() {
        super();
    }

    public Supplier(String name, String contactPerson, String phone) {
        this();
        this.name = name;
        this.contactPerson = contactPerson;
        this.phone = phone;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public List<String> getSuppliedReagents() { return suppliedReagents; }
    public void setSuppliedReagents(List<String> suppliedReagents) { this.suppliedReagents = suppliedReagents; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public String getPaymentTerms() { return paymentTerms; }
    public void setPaymentTerms(String paymentTerms) { this.paymentTerms = paymentTerms; }

    public Double getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(Double deliveryTime) { this.deliveryTime = deliveryTime; }

    public String getReliability() { return reliability; }
    public void setReliability(String reliability) { this.reliability = reliability; }

    public void addSuppliedReagent(String reagentName) {
        if (!suppliedReagents.contains(reagentName)) {
            suppliedReagents.add(reagentName);
        }
    }

    @Override
    public String toString() {
        return name + " - " + contactPerson + " (" + phone + ")";
    }
}