package com.formhouse.model;

import com.formhouse.service.GradeCalculator;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

public class GradeRecord {
    private final int studentId;
    private final String studentName;
    private final DoubleProperty classScore;
    private final DoubleProperty examScore;
    private final DoubleProperty totalScore;

    public GradeRecord(int studentId, String studentName, double classScore, double examScore) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.classScore = new SimpleDoubleProperty(classScore);
        this.examScore = new SimpleDoubleProperty(examScore);
        this.totalScore = new SimpleDoubleProperty(GradeCalculator.total(classScore, examScore));
    }

    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }

    public double getClassScore() { return classScore.get(); }
    public void setClassScore(double v) {
        classScore.set(v);
        totalScore.set(GradeCalculator.total(v, getExamScore()));
    }
    public DoubleProperty classScoreProperty() { return classScore; }

    public double getExamScore() { return examScore.get(); }
    public void setExamScore(double v) {
        examScore.set(v);
        totalScore.set(GradeCalculator.total(getClassScore(), v));
    }
    public DoubleProperty examScoreProperty() { return examScore; }

    public double getTotalScore() { return totalScore.get(); }
    public DoubleProperty totalScoreProperty() { return totalScore; }

    public String getLetter() {
        return GradeCalculator.letter(getTotalScore());
    }
}
