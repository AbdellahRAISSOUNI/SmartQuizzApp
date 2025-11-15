package com.quiz.model;


public enum DifficultyLevel {
    EASY(1, "EASY"),
    MEDIUM(2, "MEDIUM"),
    HARD(3, "HARD");

    private final int id;
    private final String name;

    DifficultyLevel(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public static DifficultyLevel fromId(int id) {
        for (DifficultyLevel level : values()) {
            if (level.id == id) {
                return level;
            }
        }
        throw new IllegalArgumentException("Invalid difficulty level id: " + id);
    }

    public static DifficultyLevel fromName(String name) {
        for (DifficultyLevel level : values()) {
            if (level.name.equalsIgnoreCase(name)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Invalid difficulty level name: " + name);
    }
}
