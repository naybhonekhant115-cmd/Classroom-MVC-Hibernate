package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentRequestModel {

    private String id;
    private String classroomId;
    private String classroomName;
    private String studentId;
    private String studentName;
    private String studentEmail;
    private String paymentMethod;
    private String walletAccountName;
    private String transactionLastSix;
    private Long amount;
    private Long adminCommissionAmount;
    private Long teacherCreditAmount;
    private String currency;
    private String status; // NOT_REQUIRED, PENDING, CONFIRMED, DECLINED, REFUND_REQUESTED, REFUNDED
    private String declineReason;
    private String adminNote;
    private String requirementStatus; // NOT_REQUIRED, PENDING, APPROVED, REJECTED
    private String requirementProofText;
    private String requirementProofFileName;
    private String requirementProofFileUrl;
    private String requirementRejectReason;
    private String refundAccountInfo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
