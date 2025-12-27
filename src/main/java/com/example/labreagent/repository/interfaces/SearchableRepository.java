package com.example.labreagent.repository.interfaces;

import java.util.List;

public interface SearchableRepository<T> {
    List<T> search(String keyword);
    List<T> filterByCriteria(Object criteria);
}