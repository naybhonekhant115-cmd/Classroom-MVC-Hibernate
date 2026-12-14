package com.classroom.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentRankModel {

    private int rank;
    private String studentId;
    private String studentName;
    private long totalScore;
    private long gradedCount;

    // Constructor used directly by HQL projection
    public StudentRankModel(String studentId, String studentName, Long totalScore, Long gradedCount) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.totalScore = totalScore != null ? totalScore : 0L;
        this.gradedCount = gradedCount != null ? gradedCount : 0L;
    }
}