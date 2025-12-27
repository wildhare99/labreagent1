package com.example.labreagent.service.interfaces;

import com.example.labreagent.model.entity.Laboratory;
import java.util.List;
import java.util.UUID;

public interface LaboratoryService {
    Laboratory addLaboratory(Laboratory laboratory);
    Laboratory updateLaboratory(Laboratory laboratory);
    boolean deleteLaboratory(UUID id);
    Laboratory getLaboratoryById(UUID id);
    List<Laboratory> getAllLaboratories();
    List<Laboratory> searchLaboratories(String criteria);
}