package com.example.labreagent.service.impl;

import com.example.labreagent.model.entity.Test;
import com.example.labreagent.repository.impl.RepositoryFactory;
import com.example.labreagent.repository.interfaces.CrudRepository;
import com.example.labreagent.service.interfaces.TestService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TestServiceImpl implements TestService {
    private final CrudRepository<Test> repository;

    public TestServiceImpl() {
        this.repository = RepositoryFactory.getInstance().getTestRepository();
    }

    @Override
    public Test addTest(Test test) {
        return repository.save(test);
    }

    @Override
    public Test updateTest(Test test) {
        return repository.update(test);
    }

    @Override
    public boolean deleteTest(UUID id) {
        return repository.delete(id);
    }

    @Override
    public Test getTestById(UUID id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Test> getAllTests() {
        return repository.findAll();
    }

    @Override
    public List<Test> searchTests(String criteria) {
        if (criteria == null || criteria.trim().isEmpty()) {
            return getAllTests();
        }

        String lowerCriteria = criteria.toLowerCase();
        return repository.findAll().stream()
                .filter(test -> test.getResult() != null &&
                        test.getResult().toLowerCase().contains(lowerCriteria) ||
                        test.getTechnician() != null &&
                                test.getTechnician().toLowerCase().contains(lowerCriteria))
                .collect(Collectors.toList());
    }

    @Override
    public List<Test> getTestsByStatus(Test.TestStatus status) {
        return repository.findAll().stream()
                .filter(test -> test.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public List<Test> getTestsByExperiment(UUID experimentId) {
        return repository.findAll().stream()
                .filter(test -> test.getExperimentId().equals(experimentId))
                .collect(Collectors.toList());
    }
}