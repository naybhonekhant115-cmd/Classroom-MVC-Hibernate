package com.classroom.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "classwork_items")
@Getter
@Setter
public class ClassworkItemEntity {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private ClassroomEntity classroom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private UserEntity createdBy;

    @Column(name = "item_type", nullable = false, length = 20)
    private String itemType; // QUIZ or QUESTION

    @Column(name = "title", nullable = false, length = 400)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "options_data", columnDefinition = "TEXT")
    private String optionsData; // Delimited with "\n|||\n" for QUIZ

    @Column(name = "correct_option_index")
    private Integer correctOptionIndex; // 0-based index for QUIZ

    @Column(name = "max_score", nullable = false)
    private Integer maxScore = 10;

    @Column(name = "reveal_type", nullable = false, length = 20)
    private String revealType = "IMMEDIATE"; // IMMEDIATE, MANUAL, AFTER_DUE

    @Column(name = "answer_revealed")
    private Boolean answerRevealed = false;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Column(name = "assigned_student_ids", length = 2000)
    private String assignedStudentIds; // null/empty = All students; comma-separated userIds = specific students

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_url", length = 500)
    private String fileUrl;

    @Column(name = "file_type", length = 100)
    private String fileType;

    @Column(name = "archived")
    private Boolean archived = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

}
