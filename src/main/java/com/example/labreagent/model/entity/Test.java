package com.example.labreagent.model.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class Test extends BaseEntity implements Serializable {
    private UUID experimentId;
    private UUID reagentId;
    private Double quantityUsed;
    private String result;
    private LocalDateTime testDate;
    private String technician;
    private TestStatus status;
    private String notes;
    private Double temperature;
    private Double humidity;

    public enum TestStatus {
        SCHEDULED,
        IN_PROGRESS,
        COMPLETED,
        FAILED,
        CANCELLED
    }

    public Test() {
        super();
        this.testDate = LocalDateTime.now();
        this.status = TestStatus.SCHEDULED;
    }

    public Test(UUID experimentId, UUID reagentId) {
        this();
        this.experimentId = experimentId;
        this.reagentId = reagentId;
    }

    public UUID getExperimentId() { return experimentId; }
    public void setExperimentId(UUID experimentId) { this.experimentId = experimentId; }

    public UUID getReagentId() { return reagentId; }
    public void setReagentId(UUID reagentId) { this.reagentId = reagentId; }

    public Double getQuantityUsed() { return quantityUsed; }
    public void setQuantityUsed(Double quantityUsed) {
        this.quantityUsed = quantityUsed;
        if (quantityUsed != null && quantityUsed > 0) {
            this.status = TestStatus.COMPLETED;
        }
    }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public LocalDateTime getTestDate() { return testDate; }
    public void setTestDate(LocalDateTime testDate) { this.testDate = testDate; }

    public String getTechnician() { return technician; }
    public void setTechnician(String technician) { this.technician = technician; }

    public TestStatus getStatus() { return status; }
    public void setStatus(TestStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }

    public Double getHumidity() { return humidity; }
    public void setHumidity(Double humidity) { this.humidity = humidity; }

    public boolean isSuccessful() {
        return status == TestStatus.COMPLETED && result != null && !result.trim().isEmpty();
    }

    public boolean isFailed() {
        return status == TestStatus.FAILED || (status == TestStatus.COMPLETED &&
                (result == null || result.trim().isEmpty() || "FAIL".equalsIgnoreCase(result)));
    }
}