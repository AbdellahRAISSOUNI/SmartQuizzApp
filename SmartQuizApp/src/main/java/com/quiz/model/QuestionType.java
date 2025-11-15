package com.quiz.model;




public enum QuestionType {
    QCM(1, "QCM"),  // Questions à Choix Multiples
    QCU(2, "QCU");  // Questions à Choix Unique

    private final int id;
    private final String name;

    QuestionType(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public static QuestionType fromId(int id) {
        for (QuestionType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid question type id: " + id);
    }

    public static QuestionType fromName(String name) {
        for (QuestionType type : values()) {
            if (type.name.equalsIgnoreCase(name)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid question type name: " + name);
    }
}