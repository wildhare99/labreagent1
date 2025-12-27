package com.example.labreagent.model.entity;

import java.io.Serializable;
import java.time.LocalDate;

public class Reagent extends BaseEntity implements Serializable {
    private String name;
    private String description;
    private Double quantity;
    private String unit;
    private LocalDate expiryDate;
    private Double minQuantity;
    private Double cost;
    private String chemicalFormula;
    private String storageConditions;
    private String hazardClass;
    private Double criticality; // Критичность для лаборатории (0-1)

    public Reagent() {
        super();
    }

    public Reagent(String name, Double quantity, String unit) {
        this();
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    // Геттеры и сеттеры
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public Double getMinQuantity() { return minQuantity; }
    public void setMinQuantity(Double minQuantity) { this.minQuantity = minQuantity; }

    public Double getCost() { return cost; }
    public void setCost(Double cost) { this.cost = cost; }

    public String getChemicalFormula() { return chemicalFormula; }
    public void setChemicalFormula(String chemicalFormula) { this.chemicalFormula = chemicalFormula; }

    public String getStorageConditions() { return storageConditions; }
    public void setStorageConditions(String storageConditions) { this.storageConditions = storageConditions; }

    public String getHazardClass() { return hazardClass; }
    public void setHazardClass(String hazardClass) { this.hazardClass = hazardClass; }

    public Double getCriticality() { return criticality; }
    public void setCriticality(Double criticality) { this.criticality = criticality; }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public boolean isLowStock() {
        return minQuantity != null && quantity != null && quantity <= minQuantity;
    }

    @Override
    public String toString() {
        return name + " (" + quantity + " " + unit + ")";
    }
}