package com.formhouse.service;

/**
 * Class work is scored out of 30, exam out of 70.
 * Total = class + exam, always between 0 and 100.
 */
public final class GradeCalculator {

    public static final double CLASS_MAX = 30.0;
    public static final double EXAM_MAX = 70.0;

    private GradeCalculator() {}

    public static double total(double classScore, double examScore) {
        double c = clamp(classScore, 0, CLASS_MAX);
        double e = clamp(examScore, 0, EXAM_MAX);
        return c + e;
    }

    public static String letter(double total) {
        if (total >= 80) return "A";
        if (total >= 70) return "B";
        if (total >= 60) return "C";
        if (total >= 50) return "D";
        if (total >= 40) return "E";
        return "F";
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
