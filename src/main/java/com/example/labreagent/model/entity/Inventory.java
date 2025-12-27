package com.example.labreagent.model.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class Inventory extends BaseEntity implements Serializable {
    private UUID reagentId;
    private Double quantity;
    private LocalDateTime lastRestockDate;
    private Double reorderPoint;
    private Double optimalQuantity;
    private String storageLocation;
    private String batchNumber;
    private LocalDateTime lastAuditDate;

    public Inventory() {
        super();
        this.lastRestockDate = LocalDateTime.now();
    }

    public Inventory(UUID reagentId, Double quantity) {
        this();
        this.reagentId = reagentId;
        this.quantity = quantity;
    }

    public UUID getReagentId() { return reagentId; }
    public void setReagentId(UUID reagentId) { this.reagentId = reagentId; }

    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }

    public LocalDateTime getLastRestockDate() { return lastRestockDate; }
    public void setLastRestockDate(LocalDateTime lastRestockDate) { this.lastRestockDate = lastRestockDate; }

    public Double getReorderPoint() { return reorderPoint; }
    public void setReorderPoint(Double reorderPoint) { this.reorderPoint = reorderPoint; }

    public Double getOptimalQuantity() { return optimalQuantity; }
    public void setOptimalQuantity(Double optimalQuantity) { this.optimalQuantity = optimalQuantity; }

    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public LocalDateTime getLastAuditDate() { return lastAuditDate; }
    public void setLastAuditDate(LocalDateTime lastAuditDate) { this.lastAuditDate = lastAuditDate; }

    public boolean needsRestock() {
        return reorderPoint != null && quantity <= reorderPoint;
    }

    public void restock(Double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество пополнения должно быть положительным");
        }
        this.quantity += amount;
        this.lastRestockDate = LocalDateTime.now();
    }

    public void use(Double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество использования должно быть положительным");
        }
        if (amount > quantity) {
            throw new IllegalArgumentException("Недостаточно реактива в инвентаре");
        }
        this.quantity -= amount;
    }
}