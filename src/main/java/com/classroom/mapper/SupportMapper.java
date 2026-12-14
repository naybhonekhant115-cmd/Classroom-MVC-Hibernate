package com.classroom.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.DirectMessageEntity;
import com.classroom.entity.NotificationEntity;
import com.classroom.entity.PaymentRequestEntity;
import com.classroom.entity.SupportMessageEntity;
import com.classroom.entity.TaxonomyEntity;
import com.classroom.entity.TaxonomyRequestEntity;
import com.classroom.entity.UserEntity;
import com.classroom.entity.WithdrawalRequestEntity;
import com.classroom.model.DirectMessageModel;
import com.classroom.model.NotificationModel;
import com.classroom.model.PaymentRequestModel;
import com.classroom.model.SupportMessageModel;
import com.classroom.model.TaxonomyModel;
import com.classroom.model.TaxonomyRequestModel;
import com.classroom.model.WithdrawalRequestModel;

public class SupportMapper {

    public static TaxonomyModel toTaxonomyModel(TaxonomyEntity entity) {
        if (entity == null) {
            return null;
        }
        TaxonomyModel model = new TaxonomyModel();
        model.setId(entity.getId());
        model.setName(entity.getName());
        model.setType(entity.getType());
        model.setCreatedAt(entity.getCreatedAt());
        return model;
    }

    public static List<TaxonomyModel> toTaxonomyModelList(List<TaxonomyEntity> entities) {
        List<TaxonomyModel> models = new ArrayList<>();
        if (entities != null) {
            for (TaxonomyEntity e : entities) {
                models.add(toTaxonomyModel(e));
            }
        }
        return models;
    }

    public static TaxonomyEntity toTaxonomyEntity(String name, String type) {
        TaxonomyEntity entity = new TaxonomyEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setName(name.trim());
        entity.setType(type.trim().toUpperCase());
        return entity;
    }

    public static TaxonomyRequestModel toTaxonomyRequestModel(TaxonomyRequestEntity entity) {
        if (entity == null) {
            return null;
        }
        TaxonomyRequestModel model = new TaxonomyRequestModel();
        model.setId(entity.getId());
        if (entity.getRequester() != null) {
            model.setRequesterId(entity.getRequester().getId());
            model.setRequesterName(entity.getRequester().getUserName());
            model.setRequesterEmail(entity.getRequester().getEmail());
        }
        model.setName(entity.getName());
        model.setType(entity.getType());
        model.setNote(entity.getNote());
        model.setStatus(entity.getStatus());
        model.setAdminNote(entity.getAdminNote());
        model.setCreatedAt(entity.getCreatedAt());
        model.setUpdatedAt(entity.getUpdatedAt());
        return model;
    }

    public static List<TaxonomyRequestModel> toTaxonomyRequestModelList(List<TaxonomyRequestEntity> entities) {
        List<TaxonomyRequestModel> models = new ArrayList<>();
        if (entities != null) {
            for (TaxonomyRequestEntity e : entities) {
                models.add(toTaxonomyRequestModel(e));
            }
        }
        return models;
    }

    public static TaxonomyRequestEntity toTaxonomyRequestEntity(UserEntity requester, String name, String type, String note) {
        TaxonomyRequestEntity entity = new TaxonomyRequestEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setRequester(requester);
        entity.setName(name.trim());
        entity.setType(type.trim().toUpperCase());
        entity.setNote(note != null ? note.trim() : null);
        entity.setStatus("PENDING");
        return entity;
    }

    public static SupportMessageModel toSupportMessageModel(SupportMessageEntity entity) {
        if (entity == null) {
            return null;
        }
        SupportMessageModel model = new SupportMessageModel();
        model.setId(entity.getId());
        if (entity.getThreadUser() != null) {
            model.setThreadUserId(entity.getThreadUser().getId());
            model.setThreadUserName(entity.getThreadUser().getUserName());
            model.setThreadUserEmail(entity.getThreadUser().getEmail());
        }
        if (entity.getSender() != null) {
            model.setSenderId(entity.getSender().getId());
            model.setSenderName(entity.getSender().getUserName());
            model.setSenderProfilePhoto(entity.getSender().getProfilePhoto());
        }
        model.setFromAdmin(Boolean.TRUE.equals(entity.getFromAdmin()));
        model.setContent(entity.getContent());
        model.setCreatedAt(entity.getCreatedAt());
        return model;
    }

    public static List<SupportMessageModel> toSupportMessageModelList(List<SupportMessageEntity> entities) {
        List<SupportMessageModel> models = new ArrayList<>();
        if (entities != null) {
            for (SupportMessageEntity e : entities) {
                models.add(toSupportMessageModel(e));
            }
        }
        return models;
    }

    public static SupportMessageEntity toSupportMessageEntity(UserEntity threadUser, UserEntity sender, boolean fromAdmin, String content) {
        SupportMessageEntity entity = new SupportMessageEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setThreadUser(threadUser);
        entity.setSender(sender);
        entity.setFromAdmin(fromAdmin);
        entity.setContent(content.trim());
        return entity;
    }

    public static PaymentRequestModel toPaymentRequestModel(PaymentRequestEntity entity) {
        if (entity == null) {
            return null;
        }
        PaymentRequestModel model = new PaymentRequestModel();
        model.setId(entity.getId());
        if (entity.getClassroom() != null) {
            model.setClassroomId(entity.getClassroom().getId());
            model.setClassroomName(entity.getClassroom().getClassName());
        }
        if (entity.getStudent() != null) {
            model.setStudentId(entity.getStudent().getId());
            model.setStudentName(entity.getStudent().getUserName());
            model.setStudentEmail(entity.getStudent().getEmail());
        }
        model.setPaymentMethod(entity.getPaymentMethod());
        model.setWalletAccountName(entity.getWalletAccountName());
        model.setTransactionLastSix(entity.getTransactionLastSix());
        model.setAmount(entity.getAmount());
        model.setAdminCommissionAmount(entity.getAdminCommissionAmount() != null ? entity.getAdminCommissionAmount() : 0L);
        model.setTeacherCreditAmount(entity.getTeacherCreditAmount() != null ? entity.getTeacherCreditAmount() : 0L);
        model.setCurrency(entity.getCurrency());
        model.setStatus(entity.getStatus());
        model.setDeclineReason(entity.getDeclineReason());
        model.setAdminNote(entity.getAdminNote());
        model.setRequirementStatus(entity.getRequirementStatus() != null ? entity.getRequirementStatus() : "NOT_REQUIRED");
        model.setRequirementProofText(entity.getRequirementProofText());
        model.setRequirementProofFileName(entity.getRequirementProofFileName());
        model.setRequirementProofFileUrl(entity.getRequirementProofFileUrl());
        model.setRequirementRejectReason(entity.getRequirementRejectReason());
        model.setRefundAccountInfo(entity.getRefundAccountInfo());
        model.setCreatedAt(entity.getCreatedAt());
        model.setUpdatedAt(entity.getUpdatedAt());
        return model;
    }

    public static List<PaymentRequestModel> toPaymentRequestModelList(List<PaymentRequestEntity> entities) {
        List<PaymentRequestModel> models = new ArrayList<>();
        if (entities != null) {
            for (PaymentRequestEntity e : entities) {
                models.add(toPaymentRequestModel(e));
            }
        }
        return models;
    }

    public static PaymentRequestEntity toPaymentRequestEntity(
            ClassroomEntity classroom,
            UserEntity student,
            String paymentMethod,
            String walletAccountName,
            String transactionLastSix) {
        PaymentRequestEntity entity = new PaymentRequestEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setClassroom(classroom);
        entity.setStudent(student);
        boolean isPaid = "PAID".equalsIgnoreCase(classroom.getPricingType()) && classroom.getTuitionFee() != null && classroom.getTuitionFee() > 0;
        entity.setPaymentMethod(isPaid
                ? (paymentMethod != null && !paymentMethod.trim().isEmpty() ? paymentMethod.trim().toUpperCase() : "KBZPAY")
                : "FREE");
        entity.setWalletAccountName(walletAccountName != null ? walletAccountName.trim() : null);
        entity.setTransactionLastSix(transactionLastSix != null ? transactionLastSix.trim() : null);
        entity.setAmount(isPaid ? classroom.getTuitionFee() : 0L);
        entity.setCurrency(classroom.getCurrency() != null ? classroom.getCurrency() : "MMK");
        entity.setStatus(isPaid ? "PENDING" : "NOT_REQUIRED");
        boolean hasReq = Boolean.TRUE.equals(classroom.getRequirementEnabled())
                && classroom.getRequirementDescription() != null
                && !classroom.getRequirementDescription().trim().isEmpty();
        entity.setRequirementStatus(hasReq ? "PENDING" : "NOT_REQUIRED");
        return entity;
    }

    public static DirectMessageModel toDirectMessageModel(DirectMessageEntity entity) {
        if (entity == null) {
            return null;
        }
        DirectMessageModel model = new DirectMessageModel();
        model.setId(entity.getId());
        if (entity.getSender() != null) {
            model.setSenderId(entity.getSender().getId());
            model.setSenderName(entity.getSender().getUserName());
            model.setSenderProfilePhoto(entity.getSender().getProfilePhoto());
        }
        if (entity.getReceiver() != null) {
            model.setReceiverId(entity.getReceiver().getId());
            model.setReceiverName(entity.getReceiver().getUserName());
            model.setReceiverProfilePhoto(entity.getReceiver().getProfilePhoto());
        }
        model.setContent(entity.getContent());
        model.setFileName(entity.getFileName());
        model.setFileUrl(entity.getFileUrl());
        model.setFileType(entity.getFileType());
        model.setCreatedAt(entity.getCreatedAt());
        return model;
    }

    public static List<DirectMessageModel> toDirectMessageModelList(List<DirectMessageEntity> entities) {
        List<DirectMessageModel> list = new ArrayList<>();
        if (entities != null) {
            for (DirectMessageEntity e : entities) {
                list.add(toDirectMessageModel(e));
            }
        }
        return list;
    }

    public static WithdrawalRequestModel toWithdrawalRequestModel(WithdrawalRequestEntity entity) {
        if (entity == null) {
            return null;
        }
        WithdrawalRequestModel model = new WithdrawalRequestModel();
        model.setId(entity.getId());
        if (entity.getTeacher() != null) {
            model.setTeacherId(entity.getTeacher().getId());
            model.setTeacherName(entity.getTeacher().getUserName());
            model.setTeacherEmail(entity.getTeacher().getEmail());
        }
        model.setRequestedAmount(entity.getRequestedAmount());
        model.setTransactionFee(entity.getTransactionFee());
        model.setNetAmount(entity.getNetAmount());
        model.setCurrency(entity.getCurrency());
        model.setPaymentMethod(entity.getPaymentMethod());
        model.setAccountName(entity.getAccountName());
        model.setAccountNumber(entity.getAccountNumber());
        model.setStatus(entity.getStatus());
        model.setAdminNote(entity.getAdminNote());
        model.setCreatedAt(entity.getCreatedAt());
        model.setUpdatedAt(entity.getUpdatedAt());
        return model;
    }

    public static List<WithdrawalRequestModel> toWithdrawalRequestModelList(List<WithdrawalRequestEntity> entities) {
        List<WithdrawalRequestModel> list = new ArrayList<>();
        if (entities != null) {
            for (WithdrawalRequestEntity e : entities) {
                list.add(toWithdrawalRequestModel(e));
            }
        }
        return list;
    }

    public static NotificationModel toNotificationModel(NotificationEntity entity) {
        if (entity == null) {
            return null;
        }
        NotificationModel model = new NotificationModel();
        model.setId(entity.getId());
        if (entity.getUser() != null) {
            model.setUserId(entity.getUser().getId());
        }
        model.setType(entity.getType());
        model.setTitle(entity.getTitle());
        model.setMessage(entity.getMessage());
        model.setLinkUrl(entity.getLinkUrl());
        model.setRead(Boolean.TRUE.equals(entity.getReadFlag()));
        model.setCreatedAt(entity.getCreatedAt());
        return model;
    }

    public static List<NotificationModel> toNotificationModelList(List<NotificationEntity> entities) {
        List<NotificationModel> list = new ArrayList<>();
        if (entities != null) {
            for (NotificationEntity e : entities) {
                list.add(toNotificationModel(e));
            }
        }
        return list;
    }

}
