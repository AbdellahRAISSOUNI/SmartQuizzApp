package com.quiz.model;

public class Professor extends User {
    private String institution;
    private String department;

    public Professor() {
        super();
    }

    public Professor(String username, String email, String password, 
                     String firstName, String lastName, 
                     String institution, String department) {
        super(username, email, password, firstName, lastName, UserRole.PROFESSOR);
        this.institution = institution;
        this.department = department;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toString() {
        return "Professor{" +
                "id=" + getId() +
                ", username='" + getUsername() + '\'' +
                ", institution='" + institution + '\'' +
                ", department='" + department + '\'' +
                '}';
    }
}