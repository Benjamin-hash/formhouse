package com.formhouse.model;

public class AttendanceRecord {
    private final int studentId;
    private final String studentName;
    private final String admissionNo;
    private String status; // PRESENT | ABSENT | LATE

    public AttendanceRecord(int studentId, String studentName, String admissionNo, String status) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.admissionNo = admissionNo;
        this.status = status == null ? "PRESENT" : status;
    }

    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getAdmissionNo() { return admissionNo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
