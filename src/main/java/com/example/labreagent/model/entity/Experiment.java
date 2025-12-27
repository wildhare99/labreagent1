package com.example.labreagent.model.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Experiment extends BaseEntity implements Serializable {
    private String name;
    private UUID laboratoryId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private ExperimentStatus status;
    private List<ReagentUsage> usedReagents = new ArrayList<>();
    private String description;
    private String researcher;

    public enum ExperimentStatus {
        PLANNED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED,
        FAILED
    }

    public static class ReagentUsage implements Serializable {
        private UUID reagentId;
        private Double quantityUsed;

        public ReagentUsage() {}

        public ReagentUsage(UUID reagentId, Double quantityUsed) {
            this.reagentId = reagentId;
            this.quantityUsed = quantityUsed;
        }

        public UUID getReagentId() { return reagentId; }
        public void setReagentId(UUID reagentId) { this.reagentId = reagentId; }
        public Double getQuantityUsed() { return quantityUsed; }
        public void setQuantityUsed(Double quantityUsed) { this.quantityUsed = quantityUsed; }
    }

    public Experiment() {
        super();
        this.status = ExperimentStatus.PLANNED;
    }

    public Experiment(String name, UUID laboratoryId) {
        this();
        this.name = name;
        this.laboratoryId = laboratoryId;
        this.startDate = LocalDateTime.now();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public UUID getLaboratoryId() { return laboratoryId; }
    public void setLaboratoryId(UUID laboratoryId) { this.laboratoryId = laboratoryId; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
        if (endDate != null && status == ExperimentStatus.IN_PROGRESS) {
            this.status = ExperimentStatus.COMPLETED;
        }
    }

    public ExperimentStatus getStatus() { return status; }
    public void setStatus(ExperimentStatus status) { this.status = status; }

    public List<ReagentUsage> getUsedReagents() { return usedReagents; }
    public void setUsedReagents(List<ReagentUsage> usedReagents) { this.usedReagents = usedReagents; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getResearcher() { return researcher; }
    public void setResearcher(String researcher) { this.researcher = researcher; }

    public void addReagentUsage(UUID reagentId, Double quantity) {
        this.usedReagents.add(new ReagentUsage(reagentId, quantity));
    }

    public Double getTotalReagentCost() {
        return usedReagents.stream()
                .mapToDouble(ReagentUsage::getQuantityUsed)
                .sum();
    }

    public Long getDurationInDays() {
        if (startDate != null && endDate != null) {
            return java.time.Duration.between(startDate, endDate).toDays();
        }
        return null;
    }
}