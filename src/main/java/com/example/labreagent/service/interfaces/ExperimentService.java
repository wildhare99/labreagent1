package com.example.labreagent.service.interfaces;

import com.example.labreagent.model.entity.Experiment;

import java.util.*;

public interface ExperimentService {
    Experiment createExperiment(Experiment experiment);
    Experiment updateExperiment(Experiment experiment);
    boolean deleteExperiment(UUID id);
    Experiment getExperimentById(UUID id);
    List<Experiment> getAllExperiments();
    List<Experiment> getExperimentsByStatus(Experiment.ExperimentStatus status);
    List<Experiment> getExperimentsByLaboratory(UUID laboratoryId);

    boolean addReagentToExperiment(UUID experimentId, UUID reagentId, Double quantity);
    boolean completeExperiment(UUID experimentId);
    boolean cancelExperiment(UUID experimentId);

    Double calculateTotalCost(UUID experimentId);
    List<Experiment> searchExperiments(String keyword);
    List<Experiment> getExperimentsInDateRange(java.time.LocalDate start, java.time.LocalDate end);
    Map<String, Double> getExperimentStatistics();
}