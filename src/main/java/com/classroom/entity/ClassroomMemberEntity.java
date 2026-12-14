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

import com.classroom.model.ClassroomRole;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "classroom_members", 
uniqueConstraints = @UniqueConstraint(columnNames = {"classroom_id", "user_id"}))
@Getter
@Setter
public class ClassroomMemberEntity {

	@Id
	private String id;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "classroom_id", nullable = false)
	private ClassroomEntity classroom;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private UserEntity user;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "role", nullable = false, columnDefinition = "ENUM('TEACHER', 'STUDENT')")
	private ClassroomRole role;
	
	@CreationTimestamp
	@Column(name = "joined_at", nullable = false, updatable = false)
	private LocalDateTime joinedAt;

	@Column(name = "payment_method", length = 40)
	private String paymentMethod;

	@Column(name = "paid_amount")
	private Long paidAmount = 0L;

	@Column(name = "payment_reference", length = 80)
	private String paymentReference;

	@Column(name = "completed")
	private Boolean completed = false;

	@Column(name = "completed_at")
	private LocalDateTime completedAt;

	@Column(name = "certificate_code", length = 60)
	private String certificateCode;

	@Column(name = "badge_title", length = 250)
	private String badgeTitle;

	@Column(name = "earned_mark")
	private Long earnedMark = 0L;

	@Column(name = "total_mark")
	private Long totalMark = 0L;

	@Column(name = "certificate_public")
	private Boolean certificatePublic = true;

	@Column(name = "rating")
	private Integer rating; // 1..5 stars (completed students only)

	@Column(name = "review_feedback", length = 1000)
	private String reviewFeedback;

	@Column(name = "reviewed_at")
	private LocalDateTime reviewedAt;
}
