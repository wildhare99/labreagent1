package com.example.labreagent.service.interfaces;

import com.example.labreagent.model.entity.Test;
import java.util.List;
import java.util.UUID;

public interface TestService {
    Test addTest(Test test);
    Test updateTest(Test test);
    boolean deleteTest(UUID id);
    Test getTestById(UUID id);
    List<Test> getAllTests();
    List<Test> searchTests(String criteria);
    List<Test> getTestsByStatus(Test.TestStatus status);
    List<Test> getTestsByExperiment(UUID experimentId);
}