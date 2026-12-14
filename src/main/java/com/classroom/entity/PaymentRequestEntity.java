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
@Table(name = "payment_requests")
@Getter
@Setter
public class PaymentRequestEntity {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private ClassroomEntity classroom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private UserEntity student;

    @Column(name = "payment_method", nullable = false, length = 40)
    private String paymentMethod;

    @Column(name = "wallet_account_name", length = 120)
    private String walletAccountName;

    @Column(name = "transaction_last_six", length = 20)
    private String transactionLastSix;

    @Column(name = "amount", nullable = false)
    private Long amount = 0L;

    @Column(name = "admin_commission_amount")
    private Long adminCommissionAmount = 0L;

    @Column(name = "teacher_credit_amount")
    private Long teacherCreditAmount = 0L;

    @Column(name = "currency", nullable = false, length = 10)
    private String currency = "MMK";

    @Column(name = "status", nullable = false, length = 30)
    private String status = "PENDING"; // NOT_REQUIRED, PENDING, CONFIRMED, DECLINED, REFUND_REQUESTED, REFUNDED

    @Column(name = "decline_reason", length = 200)
    private String declineReason;

    @Column(name = "admin_note", length = 500)
    private String adminNote;

    @Column(name = "requirement_status", length = 30)
    private String requirementStatus = "NOT_REQUIRED"; // NOT_REQUIRED, PENDING, APPROVED, REJECTED

    @Column(name = "requirement_proof_text", length = 1000)
    private String requirementProofText;

    @Column(name = "requirement_proof_file_name", length = 255)
    private String requirementProofFileName;

    @Column(name = "requirement_proof_file_url", length = 500)
    private String requirementProofFileUrl;

    @Column(name = "requirement_reject_reason", length = 400)
    private String requirementRejectReason;

    @Column(name = "refund_account_info", length = 250)
    private String refundAccountInfo;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

}
