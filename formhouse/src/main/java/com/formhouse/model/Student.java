package com.formhouse.model;

public class Student {
    private final int id;
    private final String admissionNo;
    private final String firstName;
    private final String lastName;
    private final String gender;
    private final String dateOfBirth;
    private final Integer classId;
    private final String className;
    private final String status;

    public Student(int id, String admissionNo, String firstName, String lastName,
                   String gender, String dateOfBirth, Integer classId,
                   String className, String status) {
        this.id = id;
        this.admissionNo = admissionNo;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.classId = classId;
        this.className = className;
        this.status = status;
    }

    public int getId() { return id; }
    public String getAdmissionNo() { return admissionNo; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getGender() { return gender; }
    public String getDateOfBirth() { return dateOfBirth; }
    public Integer getClassId() { return classId; }
    public String getClassName() { return className; }
    public String getStatus() { return status; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
