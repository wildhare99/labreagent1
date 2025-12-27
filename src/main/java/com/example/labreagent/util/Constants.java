package com.example.labreagent.util;

public class Constants {
    // Пути к файлам данных
    public static final String REAGENTS_FILE = "reagents.dat";
    public static final String EXPERIMENTS_FILE = "experiments.dat";
    public static final String LABORATORIES_FILE = "laboratories.dat";
    public static final String INVENTORY_FILE = "inventory.dat";
    public static final String SUPPLIERS_FILE = "suppliers.dat";
    public static final String TESTS_FILE = "tests.dat";

    // Настройки приложения
    public static final String APP_NAME = "Учет реактивов в лабораторных исследованиях";
    public static final String APP_VERSION = "1.0.0";

    // Настройки инвентаря
    public static final int EXPIRY_WARNING_DAYS = 30;
    public static final double LOW_STOCK_THRESHOLD = 0.2; // 20% от минимального количества

    // Единицы измерения
    public static final String[] UNITS = {"г", "кг", "мл", "л", "шт", "мг", "см³"};

    // Классы опасности
    public static final String[] HAZARD_CLASSES = {
            "Неопасный", "Малоопасный", "Умеренно опасный", "Высокоопасный"
    };

    // Статусы экспериментов
    public static final String[] EXPERIMENT_STATUSES = {
            "PLANNED", "IN_PROGRESS", "COMPLETED", "CANCELLED", "FAILED"
    };

    // Статусы тестов
    public static final String[] TEST_STATUSES = {
            "SCHEDULED", "IN_PROGRESS", "COMPLETED", "FAILED", "CANCELLED"
    };

    // Цвета для интерфейса
    public static final String PRIMARY_COLOR = "#2c3e50";
    public static final String SECONDARY_COLOR = "#3498db";
    public static final String SUCCESS_COLOR = "#27ae60";
    public static final String WARNING_COLOR = "#f39c12";
    public static final String DANGER_COLOR = "#e74c3c";

    // Лимиты
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 500;
    public static final double MAX_QUANTITY = 1000000.0;

    // Форматы дат
    public static final String DATE_FORMAT = "dd.MM.yyyy";
    public static final String DATETIME_FORMAT = "dd.MM.yyyy HH:mm";
}