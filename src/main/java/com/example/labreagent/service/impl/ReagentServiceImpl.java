package com.example.labreagent.service.impl;

import com.example.labreagent.model.entity.Reagent;
import com.example.labreagent.repository.impl.RepositoryFactory;
import com.example.labreagent.repository.interfaces.CrudRepository;
import com.example.labreagent.service.interfaces.ReagentService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class ReagentServiceImpl implements ReagentService {
    private final CrudRepository<Reagent> repository;

    public ReagentServiceImpl() {
        this.repository = RepositoryFactory.getInstance().getReagentRepository();
    }

    @Override
    public Reagent addReagent(Reagent reagent) {
        validateReagent(reagent);
        return repository.save(reagent);
    }

    @Override
    public Reagent updateReagent(Reagent reagent) {
        validateReagent(reagent);
        return repository.update(reagent);
    }

    @Override
    public boolean deleteReagent(UUID id) {
        return repository.delete(id);
    }

    @Override
    public Reagent getReagentById(UUID id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Reagent> getAllReagents() {
        return repository.findAll();
    }

    @Override
    public List<Reagent> searchReagents(String criteria) {
        if (criteria == null || criteria.trim().isEmpty()) {
            return getAllReagents();
        }

        String lowerCriteria = criteria.toLowerCase();
        return repository.findAll().stream()
                .filter(reagent ->
                        (reagent.getName() != null && reagent.getName().toLowerCase().contains(lowerCriteria)) ||
                                (reagent.getDescription() != null && reagent.getDescription().toLowerCase().contains(lowerCriteria)))
                .collect(Collectors.toList());
    }

    @Override
    public List<Reagent> getExpiringReagents(int daysThreshold) {
        LocalDate threshold = LocalDate.now().plusDays(daysThreshold);
        return repository.findAll().stream()
                .filter(reagent -> reagent.getExpiryDate() != null)
                .filter(reagent -> !reagent.getExpiryDate().isAfter(threshold))
                .filter(reagent -> !reagent.getExpiryDate().isBefore(LocalDate.now()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Reagent> getLowStockReagents() {
        return repository.findAll().stream()
                .filter(reagent -> reagent.getMinQuantity() != null && reagent.getQuantity() != null)
                .filter(reagent -> reagent.getQuantity() <= reagent.getMinQuantity())
                .collect(Collectors.toList());
    }

    @Override
    public List<Reagent> getExpiredReagents() {
        return repository.findAll().stream()
                .filter(reagent -> reagent.getExpiryDate() != null)
                .filter(reagent -> reagent.getExpiryDate().isBefore(LocalDate.now()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean useReagent(UUID reagentId, Double amount) {
        Optional<Reagent> reagentOpt = repository.findById(reagentId);
        if (reagentOpt.isPresent() && validateQuantity(reagentOpt.get(), amount)) {
            Reagent reagent = reagentOpt.get();
            reagent.setQuantity(reagent.getQuantity() - amount);
            repository.update(reagent);
            return true;
        }
        return false;
    }

    @Override
    public boolean validateQuantity(Reagent reagent, Double requiredAmount) {
        return reagent.getQuantity() != null &&
                requiredAmount != null &&
                reagent.getQuantity() >= requiredAmount;
    }

    @Override
    public Double calculateTotalInventoryValue() {
        return repository.findAll().stream()
                .filter(reagent -> reagent.getQuantity() != null && reagent.getCost() != null)
                .mapToDouble(reagent -> reagent.getQuantity() * reagent.getCost())
                .sum();
    }

    @Override
    public List<Reagent> getReagentsBySupplier(String supplierName) {
        // В реальном приложении здесь была бы связь с таблицей поставщиков
        return repository.findAll().stream()
                .filter(reagent -> reagent.getDescription() != null &&
                        reagent.getDescription().toLowerCase().contains(supplierName.toLowerCase()))
                .collect(Collectors.toList());
    }

    private void validateReagent(Reagent reagent) {
        if (reagent.getName() == null || reagent.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Название реактива не может быть пустым");
        }
        if (reagent.getQuantity() != null && reagent.getQuantity() < 0) {
            throw new IllegalArgumentException("Количество не может быть отрицательным");
        }
        if (reagent.getExpiryDate() != null && reagent.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Срок годности не может быть в прошлом");
        }
    }
}