
package com.quiz.model;




public enum QuizType {
    OFFICIAL(1, "OFFICIAL"),
    TRAINING(2, "TRAINING");

    private final int id;
    private final String name;

    QuizType(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public static QuizType fromId(int id) {
        for (QuizType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid quiz type id: " + id);
    }

    public static QuizType fromName(String name) {
        for (QuizType type : values()) {
            if (type.name.equalsIgnoreCase(name)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid quiz type name: " + name);
    }
}
