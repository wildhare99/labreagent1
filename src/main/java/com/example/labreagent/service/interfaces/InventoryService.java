package com.example.labreagent.service.interfaces;

import com.example.labreagent.model.entity.Inventory;
import java.util.List;
import java.util.UUID;

public interface InventoryService {
    Inventory addInventory(Inventory inventory);
    Inventory updateInventory(Inventory inventory);
    boolean deleteInventory(UUID id);
    Inventory getInventoryById(UUID id);
    List<Inventory> getAllInventory();
    List<Inventory> searchInventory(String criteria);
    List<Inventory> getLowStockInventory();
    List<Inventory> getInventoryByReagent(UUID reagentId);
}