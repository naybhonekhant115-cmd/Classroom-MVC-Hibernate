package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WithdrawalRequestModel {

    private String id;
    private String teacherId;
    private String teacherName;
    private String teacherEmail;
    private Long requestedAmount;
    private Long transactionFee;
    private Long netAmount;
    private String currency;
    private String paymentMethod;
    private String accountName;
    private String accountNumber;
    private String status; // PENDING, COMPLETED, DECLINED
    private String adminNote;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
