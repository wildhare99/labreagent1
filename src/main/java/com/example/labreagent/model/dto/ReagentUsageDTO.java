package com.example.labreagent.model.dto;

import java.time.LocalDate;
import java.util.UUID;

public class ReagentUsageDTO {
    private UUID reagentId;
    private String reagentName;
    private Double totalUsed;
    private Double averageUsagePerDay;
    private LocalDate firstUsage;
    private LocalDate lastUsage;
    private Integer usageCount;
    private Double costPerUnit;

    public ReagentUsageDTO() {}

    public UUID getReagentId() { return reagentId; }
    public void setReagentId(UUID reagentId) { this.reagentId = reagentId; }

    public String getReagentName() { return reagentName; }
    public void setReagentName(String reagentName) { this.reagentName = reagentName; }

    public Double getTotalUsed() { return totalUsed; }
    public void setTotalUsed(Double totalUsed) { this.totalUsed = totalUsed; }

    public Double getAverageUsagePerDay() { return averageUsagePerDay; }
    public void setAverageUsagePerDay(Double averageUsagePerDay) { this.averageUsagePerDay = averageUsagePerDay; }

    public LocalDate getFirstUsage() { return firstUsage; }
    public void setFirstUsage(LocalDate firstUsage) { this.firstUsage = firstUsage; }

    public LocalDate getLastUsage() { return lastUsage; }
    public void setLastUsage(LocalDate lastUsage) { this.lastUsage = lastUsage; }

    public Integer getUsageCount() { return usageCount; }
    public void setUsageCount(Integer usageCount) { this.usageCount = usageCount; }

    public Double getCostPerUnit() { return costPerUnit; }
    public void setCostPerUnit(Double costPerUnit) { this.costPerUnit = costPerUnit; }

    public double getUsageFrequency() {
        if (firstUsage == null || lastUsage == null || usageCount == null || usageCount <= 1) {
            return 0;
        }
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(firstUsage, lastUsage);
        if (daysBetween == 0) return usageCount;
        return (double) usageCount / daysBetween;
    }

    public Double getTotalCost() {
        if (totalUsed != null && costPerUnit != null) {
            return totalUsed * costPerUnit;
        }
        return 0.0;
    }
}