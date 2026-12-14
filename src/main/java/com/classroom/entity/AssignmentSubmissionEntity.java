package com.classroom.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.classroom.model.SubmissionStatus;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "assignment_submissions", uniqueConstraints = @UniqueConstraint(columnNames = { "assignment_id",
		"student_id" }))
@Getter
@Setter
public class AssignmentSubmissionEntity {

	@Id
	private String id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "assignment_id", nullable = false)
	private AssignmentEntity assignment;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "student_id", nullable = false)
	private UserEntity student;

	// Student's submitted work (text, file, or both)
	@Column(name = "submission_text", columnDefinition = "TEXT")
	private String submissionText;

	@Column(name = "file_name", length = 255)
	private String fileName;

	@Column(name = "file_url", length = 500)
	private String fileUrl;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private SubmissionStatus status = SubmissionStatus.SUBMITTED;

	@Column(name = "score")
	private Integer score;

	@Column(name = "feedback", columnDefinition = "TEXT")
	private String feedback;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "graded_by")
	private UserEntity gradedBy;

	@Column(name = "graded_at")
	private LocalDateTime gradedAt;

	@CreationTimestamp
	@Column(name = "submitted_at", nullable = false, updatable = false)
	private LocalDateTime submittedAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;
}