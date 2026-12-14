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
@Table(name = "withdrawal_requests")
@Getter
@Setter
public class WithdrawalRequestEntity {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private UserEntity teacher;

    @Column(name = "requested_amount", nullable = false)
    private Long requestedAmount;

    @Column(name = "transaction_fee", nullable = false)
    private Long transactionFee; // 3% of requestedAmount

    @Column(name = "net_amount", nullable = false)
    private Long netAmount; // requestedAmount - transactionFee

    @Column(name = "currency", nullable = false, length = 10)
    private String currency = "MMK";

    @Column(name = "payment_method", nullable = false, length = 40)
    private String paymentMethod;

    @Column(name = "account_name", nullable = false, length = 120)
    private String accountName;

    @Column(name = "account_number", nullable = false, length = 120)
    private String accountNumber;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "PENDING"; // PENDING, COMPLETED, DECLINED

    @Column(name = "admin_note", length = 500)
    private String adminNote;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

}
