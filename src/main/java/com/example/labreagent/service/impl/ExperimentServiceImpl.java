package com.example.labreagent.service.impl;

import com.example.labreagent.model.entity.Experiment;
import com.example.labreagent.model.entity.Reagent;
import com.example.labreagent.repository.impl.RepositoryFactory;
import com.example.labreagent.repository.interfaces.CrudRepository;
import com.example.labreagent.service.interfaces.ExperimentService;
import com.example.labreagent.service.interfaces.ReagentService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ExperimentServiceImpl implements ExperimentService {
    private final CrudRepository<Experiment> repository;
    private final ReagentService reagentService;

    public ExperimentServiceImpl() {
        this.repository = RepositoryFactory.getInstance().getExperimentRepository();
        this.reagentService = new ReagentServiceImpl();
    }

    @Override
    public Experiment createExperiment(Experiment experiment) {
        validateExperiment(experiment);

        if (experiment.getStartDate() == null) {
            experiment.setStartDate(LocalDateTime.now());
        }
        if (experiment.getStatus() == null) {
            experiment.setStatus(Experiment.ExperimentStatus.PLANNED);
        }

        return repository.save(experiment);
    }

    @Override
    public boolean addReagentToExperiment(UUID experimentId, UUID reagentId, Double quantity) {
        Optional<Experiment> experimentOpt = repository.findById(experimentId);
        Reagent reagent = reagentService.getReagentById(reagentId);

        if (experimentOpt.isPresent() && reagent != null) {
            Experiment experiment = experimentOpt.get();

            if (experiment.getStatus() != Experiment.ExperimentStatus.COMPLETED &&
                    experiment.getStatus() != Experiment.ExperimentStatus.CANCELLED) {

                if (reagent.getQuantity() >= quantity) {
                    reagent.setQuantity(reagent.getQuantity() - quantity);
                    reagentService.updateReagent(reagent);

                    experiment.addReagentUsage(reagentId, quantity);

                    if (experiment.getStatus() == Experiment.ExperimentStatus.PLANNED) {
                        experiment.setStatus(Experiment.ExperimentStatus.IN_PROGRESS);
                    }

                    repository.update(experiment);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public Double calculateTotalCost(UUID experimentId) {
        return repository.findById(experimentId)
                .map(experiment -> {
                    double totalCost = 0.0;
                    for (Experiment.ReagentUsage usage : experiment.getUsedReagents()) {
                        Reagent reagent = reagentService.getReagentById(usage.getReagentId());
                        if (reagent != null && reagent.getCost() != null) {
                            totalCost += usage.getQuantityUsed() * reagent.getCost();
                        }
                    }
                    return totalCost;
                })
                .orElse(0.0);
    }

    @Override
    public List<Experiment> getExperimentsByStatus(Experiment.ExperimentStatus status) {
        return repository.findAll().stream()
                .filter(exp -> exp.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public List<Experiment> getExperimentsInDateRange(LocalDate start, LocalDate end) {
        return repository.findAll().stream()
                .filter(exp -> exp.getStartDate() != null)
                .filter(exp -> {
                    LocalDate expDate = exp.getStartDate().toLocalDate();
                    return !expDate.isBefore(start) && !expDate.isAfter(end);
                })
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Double> getExperimentStatistics() {
        List<Experiment> experiments = repository.findAll();

        Map<String, Double> stats = new HashMap<>();
        stats.put("totalExperiments", (double) experiments.size());

        long completed = experiments.stream()
                .filter(exp -> exp.getStatus() == Experiment.ExperimentStatus.COMPLETED)
                .count();
        stats.put("completed", (double) completed);

        long inProgress = experiments.stream()
                .filter(exp -> exp.getStatus() == Experiment.ExperimentStatus.IN_PROGRESS)
                .count();
        stats.put("inProgress", (double) inProgress);

        double avgDuration = experiments.stream()
                .filter(exp -> exp.getStartDate() != null && exp.getEndDate() != null)
                .mapToLong(exp -> java.time.Duration.between(exp.getStartDate(), exp.getEndDate()).toDays())
                .average()
                .orElse(0.0);
        stats.put("averageDurationDays", avgDuration);

        double totalCost = experiments.stream()
                .mapToDouble(exp -> calculateTotalCost(exp.getId()))
                .sum();
        stats.put("totalCost", totalCost);

        return stats;
    }

    private void validateExperiment(Experiment experiment) {
        if (experiment.getName() == null || experiment.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Название эксперимента не может быть пустым");
        }
        if (experiment.getLaboratoryId() == null) {
            throw new IllegalArgumentException("Лаборатория должна быть указана");
        }
    }

    @Override
    public Experiment updateExperiment(Experiment experiment) {
        validateExperiment(experiment);
        return repository.update(experiment);
    }

    @Override
    public boolean deleteExperiment(UUID id) {
        return repository.delete(id);
    }

    @Override
    public Experiment getExperimentById(UUID id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Experiment> getAllExperiments() {
        return repository.findAll();
    }

    @Override
    public List<Experiment> getExperimentsByLaboratory(UUID laboratoryId) {
        return repository.findAll().stream()
                .filter(exp -> exp.getLaboratoryId().equals(laboratoryId))
                .collect(Collectors.toList());
    }

    @Override
    public boolean completeExperiment(UUID experimentId) {
        Optional<Experiment> experimentOpt = repository.findById(experimentId);
        if (experimentOpt.isPresent()) {
            Experiment experiment = experimentOpt.get();
            experiment.setStatus(Experiment.ExperimentStatus.COMPLETED);
            experiment.setEndDate(LocalDateTime.now());
            repository.update(experiment);
            return true;
        }
        return false;
    }

    @Override
    public boolean cancelExperiment(UUID experimentId) {
        Optional<Experiment> experimentOpt = repository.findById(experimentId);
        if (experimentOpt.isPresent()) {
            Experiment experiment = experimentOpt.get();
            experiment.setStatus(Experiment.ExperimentStatus.CANCELLED);
            experiment.setEndDate(LocalDateTime.now());
            repository.update(experiment);
            return true;
        }
        return false;
    }

    @Override
    public List<Experiment> searchExperiments(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllExperiments();
        }

        String lowerKeyword = keyword.toLowerCase();
        return repository.findAll().stream()
                .filter(exp -> exp.getName().toLowerCase().contains(lowerKeyword) ||
                        (exp.getDescription() != null && exp.getDescription().toLowerCase().contains(lowerKeyword)))
                .collect(Collectors.toList());
    }
}