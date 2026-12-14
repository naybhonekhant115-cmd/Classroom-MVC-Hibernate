package com.classroom.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.CreationTimestamp;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "classwork_responses",
       uniqueConstraints = @UniqueConstraint(columnNames = {"item_id", "student_id"}))
@Getter
@Setter
public class ClassworkResponseEntity {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private ClassworkItemEntity item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private UserEntity student;

    @Column(name = "selected_option_index")
    private Integer selectedOptionIndex; // For QUIZ

    @Column(name = "answer_text", columnDefinition = "TEXT")
    private String answerText; // For QUESTION

    @Column(name = "score")
    private Integer score;

    @Column(name = "feedback", length = 500)
    private String feedback;

    @Column(name = "graded", nullable = false)
    private Boolean graded = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "graded_by")
    private UserEntity gradedBy;

    @CreationTimestamp
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

}
