package com.quiz.model;

public class Student extends User {
    private String studentId;
    private String level;

    public Student() {
        super();
    }

    public Student(String username, String email, String password, 
                   String firstName, String lastName, 
                   String studentId, String level) {
        super(username, email, password, firstName, lastName, UserRole.STUDENT);
        this.studentId = studentId;
        this.level = level;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + getId() +
                ", username='" + getUsername() + '\'' +
                ", studentId='" + studentId + '\'' +
                ", level='" + level + '\'' +
                '}';
    }
}