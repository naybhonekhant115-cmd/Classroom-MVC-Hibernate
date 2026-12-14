package com.classroom.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.ClassroomMemberEntity;
import com.classroom.entity.DirectMessageEntity;
import com.classroom.entity.NotificationEntity;
import com.classroom.entity.PaymentRequestEntity;
import com.classroom.entity.TaxonomyEntity;
import com.classroom.entity.TaxonomyRequestEntity;
import com.classroom.entity.UserEntity;
import com.classroom.entity.WithdrawalRequestEntity;
import com.classroom.mapper.ClassroomMapper;
import com.classroom.mapper.SupportMapper;
import com.classroom.mapper.UserMapper;
import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;
import com.classroom.model.DirectMessageModel;
import com.classroom.model.NotificationModel;
import com.classroom.model.PaymentRequestModel;
import com.classroom.model.Role;
import com.classroom.model.SupportMessageModel;
import com.classroom.model.TaxonomyModel;
import com.classroom.model.TaxonomyRequestModel;
import com.classroom.model.UserModel;
import com.classroom.model.WithdrawalRequestModel;
import com.classroom.repository.ClassroomRepository;
import com.classroom.repository.SupportRepository;
import com.classroom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupportServiceImpl implements SupportService {

    private static final List<String> DEFAULT_CATEGORIES = Arrays.asList(
            "Programming", "Design", "Business", "Math", "Languages");

    private static final List<String> DEFAULT_TAGS = Arrays.asList(
            "Study Notes", "Project Showcase", "Q&A", "Exam Prep", "Career & Internship");

    private final SupportRepository supportRepo;
    private final UserRepository userRepo;
    private final ClassroomRepository classroomRepo;

    @Transactional
    @Override
    public void setUserBanStatus(String targetUserId, boolean banned, String banReason, String banMessage) {
        UserEntity user = userRepo.getById(targetUserId);
        user.setBanned(banned);
        if (banned) {
            String reason = (banReason != null && !banReason.trim().isEmpty()) ? banReason.trim() : "Policy Violation";
            String detail = (banMessage != null && !banMessage.trim().isEmpty()) ? banMessage.trim() : null;
            user.setBanReason(reason);
            user.setBanMessage(detail);
            userRepo.updateUser(user);
            supportRepo.makeOwnerClassroomsPrivate(targetUserId);
            supportRepo.makeAuthorPublicPostsPrivate(targetUserId);
            String msg = "Reason: " + reason + (detail != null ? " — " + detail : "");
            createNotification(targetUserId, "BAN", "Account Suspended", msg, "/support-center");
        } else {
            user.setBanReason(null);
            user.setBanMessage(null);
            userRepo.updateUser(user);
            createNotification(targetUserId, "BAN", "Account Restored",
                    "Your account suspension has been lifted by an administrator.", "/support-center");
        }
    }

    @Transactional
    @Override
    public void setClassroomBanStatus(String classroomId, boolean banned, String banReason, String banMessage) {
        ClassroomEntity classroom = classroomRepo.getByIdWithOwner(classroomId);
        if (classroom == null) {
            throw new RuntimeException("Classroom not found.");
        }
        classroom.setBanned(banned);
        if (banned) {
            String reason = (banReason != null && !banReason.trim().isEmpty()) ? banReason.trim() : "Policy Violation";
            String detail = (banMessage != null && !banMessage.trim().isEmpty()) ? banMessage.trim() : null;
            classroom.setBanReason(reason);
            classroom.setBanMessage(detail);
            classroomRepo.updateClassroom(classroom);

            java.util.Set<String> recipientIds = new java.util.LinkedHashSet<>();
            if (classroom.getOwner() != null && classroom.getOwner().getId() != null) {
                recipientIds.add(classroom.getOwner().getId());
            }
            List<ClassroomMemberEntity> members = classroomRepo.getMembersByClassroom(classroomId);
            if (members != null) {
                for (ClassroomMemberEntity m : members) {
                    if (m.getUser() != null && m.getUser().getId() != null) {
                        recipientIds.add(m.getUser().getId());
                    }
                }
            }
            String ownerId = (classroom.getOwner() != null) ? classroom.getOwner().getId() : null;
            for (String uid : recipientIds) {
                boolean isOwner = ownerId != null && ownerId.equals(uid);
                String title = (isOwner ? "Classroom Banned by Platform: " : "Joined Classroom Banned by Platform: ")
                        + classroom.getClassName();
                String prefix = isOwner
                        ? "Your classroom \"" + classroom.getClassName() + "\" has been banned by the platform. "
                        : "Your joined classroom \"" + classroom.getClassName() + "\" has been banned by the platform. ";
                String msg = prefix + "Reason: " + reason + (detail != null ? " — " + detail : "");
                createNotification(uid, "BAN", title, msg, "/support-center");
            }
        } else {
            classroom.setBanReason(null);
            classroom.setBanMessage(null);
            classroomRepo.updateClassroom(classroom);
            java.util.Set<String> recipientIds = new java.util.LinkedHashSet<>();
            if (classroom.getOwner() != null && classroom.getOwner().getId() != null) {
                recipientIds.add(classroom.getOwner().getId());
            }
            List<ClassroomMemberEntity> members = classroomRepo.getMembersByClassroom(classroomId);
            if (members != null) {
                for (ClassroomMemberEntity m : members) {
                    if (m.getUser() != null && m.getUser().getId() != null) {
                        recipientIds.add(m.getUser().getId());
                    }
                }
            }
            for (String uid : recipientIds) {
                createNotification(
                        uid,
                        "BAN",
                        "Classroom Restored: " + classroom.getClassName(),
                        "Classroom \"" + classroom.getClassName() + "\" has been restored by the platform.",
                        "/classrooms/" + classroomId + "/stream");
            }
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomModel> getAllClassroomsForAdmin() {
        List<ClassroomEntity> entities = supportRepo.getAllClassroomsForAdmin();
        List<ClassroomModel> models = new ArrayList<>();
        List<String> ids = new ArrayList<>(entities.size());
        for (ClassroomEntity entity : entities) {
            models.add(ClassroomMapper.toClassroomModel(entity, null));
            ids.add(entity.getId());
        }
        if (!ids.isEmpty()) {
            Map<String, Long> countMap = classroomRepo.countStudentsByClassroomIds(ids);
            for (ClassroomModel m : models) {
                m.setStudentCount(countMap.getOrDefault(m.getId(), 0L));
            }
        }
        return models;
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomModel> getBannedClassroomsForUser(String userId) {
        List<ClassroomEntity> entities = supportRepo.getBannedClassroomsForUser(userId);
        List<ClassroomModel> models = new ArrayList<>();
        if (entities != null) {
            for (ClassroomEntity entity : entities) {
                models.add(ClassroomMapper.toClassroomModel(entity, null));
            }
        }
        return models;
    }

    private void enrollStudentIfAllRequirementsMet(PaymentRequestEntity req) {
        boolean paymentOk = "CONFIRMED".equalsIgnoreCase(req.getStatus())
                || "NOT_REQUIRED".equalsIgnoreCase(req.getStatus());
        boolean reqOk = "APPROVED".equalsIgnoreCase(req.getRequirementStatus())
                || "NOT_REQUIRED".equalsIgnoreCase(req.getRequirementStatus())
                || req.getRequirementStatus() == null;

        if (!paymentOk || !reqOk) {
            return;
        }
        ClassroomEntity classroom = req.getClassroom();
        UserEntity student = req.getStudent();
        ClassroomMemberEntity existingMember = classroomRepo.getMember(classroom.getId(), student.getId());
        if (existingMember == null) {
            ClassroomMemberEntity member = new ClassroomMemberEntity();
            member.setId(UUID.randomUUID().toString());
            member.setClassroom(classroom);
            member.setUser(student);
            member.setRole(ClassroomRole.STUDENT);
            member.setPaymentMethod(req.getPaymentMethod());
            member.setPaidAmount(req.getAmount());
            String ref = (req.getWalletAccountName() != null ? req.getWalletAccountName() : "")
                    + (req.getTransactionLastSix() != null ? " (#" + req.getTransactionLastSix() + ")" : "");
            member.setPaymentReference(ref.trim());
            classroomRepo.saveMember(member);
        }
    }

    @Transactional
    @Override
    public PaymentRequestModel submitClassroomPaymentRequest(
            String classroomId,
            String studentId,
            String paymentMethod,
            String walletAccountName,
            String transactionLastSix,
            String requirementProofText,
            String requirementProofFileName,
            String requirementProofFileUrl) {

        ClassroomEntity classroom = classroomRepo.getByIdWithOwner(classroomId);
        if (classroom == null || Boolean.TRUE.equals(classroom.getArchived()) || Boolean.TRUE.equals(classroom.getBanned())) {
            throw new RuntimeException("This classroom is unavailable for enrollment.");
        }
        if (Boolean.TRUE.equals(classroom.getEnrollDurationEnabled())
                && classroom.getEnrollDeadline() != null
                && java.time.LocalDateTime.now().isAfter(classroom.getEnrollDeadline())) {
            throw new RuntimeException("Enrollment deadline has passed! This classroom is no longer accepting new enrollments.");
        }
        if (Boolean.TRUE.equals(classroom.getEnrollLimitEnabled())
                && classroom.getMaxStudents() != null
                && classroom.getMaxStudents() > 0) {
            long currentStudents = classroomRepo.countStudentsByClassroom(classroom.getId());
            if (currentStudents >= classroom.getMaxStudents()) {
                throw new RuntimeException("This classroom is full! Maximum enrollment limit (" + classroom.getMaxStudents() + " students) has been reached.");
            }
        }
        UserEntity student = userRepo.getById(studentId);
        if (classroomRepo.getMember(classroomId, studentId) != null) {
            throw new RuntimeException("You are already a member of this classroom.");
        }
        boolean isPaid = "PAID".equalsIgnoreCase(classroom.getPricingType())
                && classroom.getTuitionFee() != null
                && classroom.getTuitionFee() > 0;
        boolean hasReq = Boolean.TRUE.equals(classroom.getRequirementEnabled())
                && classroom.getRequirementDescription() != null
                && !classroom.getRequirementDescription().trim().isEmpty();

        PaymentRequestEntity existing = supportRepo.getLatestPaymentRequest(classroomId, studentId);
        if (existing != null && ("PENDING".equalsIgnoreCase(existing.getStatus())
                || "PENDING".equalsIgnoreCase(existing.getRequirementStatus()))) {
            if (isPaid) {
                existing.setPaymentMethod(paymentMethod != null && !paymentMethod.trim().isEmpty() ? paymentMethod.trim().toUpperCase() : "KBZPAY");
                existing.setWalletAccountName(walletAccountName != null ? walletAccountName.trim() : null);
                existing.setTransactionLastSix(transactionLastSix != null ? transactionLastSix.trim() : null);
                existing.setAmount(classroom.getTuitionFee() != null ? classroom.getTuitionFee() : 0L);
                if ("DECLINED".equalsIgnoreCase(existing.getStatus())) {
                    existing.setStatus("PENDING");
                    existing.setDeclineReason(null);
                    notifyAdmins(
                            "PAYMENT",
                            "Tuition Payment Resubmitted",
                            student.getUserName() + " resubmitted payment for \"" + classroom.getClassName() + "\".",
                            "/control-hub?tab=payments");
                }
            }
            if (hasReq) {
                if (requirementProofText != null && !requirementProofText.trim().isEmpty()) {
                    existing.setRequirementProofText(requirementProofText.trim());
                }
                if (requirementProofFileName != null && requirementProofFileUrl != null) {
                    existing.setRequirementProofFileName(requirementProofFileName);
                    existing.setRequirementProofFileUrl(requirementProofFileUrl);
                }
            }
            supportRepo.updatePaymentRequest(existing);
            return SupportMapper.toPaymentRequestModel(existing);
        }

        PaymentRequestEntity req = SupportMapper.toPaymentRequestEntity(
                classroom, student, paymentMethod, walletAccountName, transactionLastSix);
        if (hasReq) {
            req.setRequirementProofText(requirementProofText != null ? requirementProofText.trim() : null);
            req.setRequirementProofFileName(requirementProofFileName);
            req.setRequirementProofFileUrl(requirementProofFileUrl);
        }
        supportRepo.savePaymentRequest(req);
        if (hasReq && classroom.getOwner() != null) {
            createNotification(
                    classroom.getOwner().getId(),
                    "JOIN_REQUEST",
                    "New Join Request: " + classroom.getClassName(),
                    student.getUserName() + " submitted prerequisite proof to join your classroom.",
                    "/to-check");
        }
        if (isPaid) {
            notifyAdmins(
                    "PAYMENT",
                    "New Tuition Payment Submitted",
                    student.getUserName() + " submitted " + req.getAmount() + " MMK for \"" + classroom.getClassName() + "\".",
                    "/control-hub?tab=payments");
        }
        return SupportMapper.toPaymentRequestModel(req);
    }

    @Transactional(readOnly = true)
    @Override
    public PaymentRequestModel getLatestPaymentRequest(String classroomId, String studentId) {
        if (classroomId == null || studentId == null) {
            return null;
        }
        return SupportMapper.toPaymentRequestModel(supportRepo.getLatestPaymentRequest(classroomId, studentId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<PaymentRequestModel> getAllPaymentRequests() {
        return SupportMapper.toPaymentRequestModelList(supportRepo.getAllPaymentRequests());
    }

    @Transactional(readOnly = true)
    @Override
    public List<PaymentRequestModel> getStudentPaymentRequests(String studentId) {
        return SupportMapper.toPaymentRequestModelList(supportRepo.getPaymentRequestsByStudent(studentId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<PaymentRequestModel> getClassroomEnrollmentRequests(String classroomId) {
        return SupportMapper.toPaymentRequestModelList(supportRepo.getPaymentRequestsByClassroom(classroomId));
    }

    @Transactional
    @Override
    public void reviewRequirementRequest(String requestId, String ownerTeacherId, boolean approve, String rejectReason) {
        PaymentRequestEntity req = supportRepo.getPaymentRequestById(requestId);
        if (req == null) {
            return;
        }
        ClassroomEntity classroom = req.getClassroom();
        if (classroom.getOwner() == null || !classroom.getOwner().getId().equals(ownerTeacherId)) {
            throw new RuntimeException("Only the Classroom Owner Teacher can approve or reject student requirement proofs!");
        }
        if (!"PENDING".equalsIgnoreCase(req.getRequirementStatus())) {
            throw new RuntimeException("This requirement request has already been reviewed.");
        }
        if ("DECLINED".equalsIgnoreCase(req.getStatus()) || "REFUNDED".equalsIgnoreCase(req.getStatus())) {
            throw new RuntimeException("This application is no longer active (payment " + req.getStatus() + ").");
        }
        if (approve) {
            req.setRequirementStatus("APPROVED");
            req.setRequirementRejectReason(null);
            supportRepo.updatePaymentRequest(req);
            enrollStudentIfAllRequirementsMet(req);
            if (req.getStudent() != null) {
                createNotification(
                        req.getStudent().getId(),
                        "JOIN_REQUEST",
                        "Requirement Approved: " + classroom.getClassName(),
                        "Your prerequisite proof for \"" + classroom.getClassName() + "\" was approved by the owner teacher.",
                        "/classrooms/my");
            }
        } else {
            req.setRequirementStatus("REJECTED");
            req.setRequirementRejectReason(rejectReason != null && !rejectReason.trim().isEmpty()
                    ? rejectReason.trim()
                    : "Did not meet course prerequisites");
            // If paid classroom, immediately transition payment to REFUND_REQUESTED so user can receive a refund
            boolean needsRefund = req.getAmount() != null && req.getAmount() > 0 && "PENDING".equalsIgnoreCase(req.getStatus());
            if (needsRefund) {
                req.setStatus("REFUND_REQUESTED");
            }
            supportRepo.updatePaymentRequest(req);
            if (req.getStudent() != null) {
                createNotification(
                        req.getStudent().getId(),
                        "JOIN_REQUEST",
                        "Requirement Rejected: " + classroom.getClassName(),
                        "Reason: " + req.getRequirementRejectReason() + (needsRefund ? " (Refund requested)" : ""),
                        "/to-check");
            }
            if (needsRefund) {
                notifyAdmins(
                        "PAYMENT",
                        "Refund Requested: " + classroom.getClassName(),
                        (req.getStudent() != null ? req.getStudent().getUserName() : "Student") + " needs a refund of " + req.getAmount() + " MMK.",
                        "/control-hub?tab=payments");
            }
        }
    }

    @Transactional
    @Override
    public void submitRefundPaymentInfo(String requestId, String studentId, String refundAccountInfo) {
        PaymentRequestEntity req = supportRepo.getPaymentRequestById(requestId);
        if (req == null || req.getStudent() == null || !req.getStudent().getId().equals(studentId)) {
            throw new RuntimeException("Enrollment request not found.");
        }
        if (!"REFUND_REQUESTED".equalsIgnoreCase(req.getStatus()) || req.getAmount() == null || req.getAmount() <= 0) {
            throw new RuntimeException("This application is not eligible for a refund.");
        }
        req.setRefundAccountInfo(refundAccountInfo != null ? refundAccountInfo.trim() : null);
        supportRepo.updatePaymentRequest(req);
        notifyAdmins(
                "PAYMENT",
                "Refund Details Submitted",
                req.getStudent().getUserName() + " provided refund account details for "
                        + (req.getClassroom() != null ? "\"" + req.getClassroom().getClassName() + "\"" : "a classroom") + ".",
                "/control-hub?tab=payments");
    }

    @Transactional
    @Override
    public void confirmPaymentRequest(String paymentRequestId, String adminNote) {
        PaymentRequestEntity req = supportRepo.getPaymentRequestById(paymentRequestId);
        if (req == null) {
            return;
        }
        if ("PENDING".equalsIgnoreCase(req.getRequirementStatus())) {
            throw new RuntimeException("Cannot confirm payment yet: waiting for the classroom owner teacher to approve the student's requirement proof.");
        }
        if ("REJECTED".equalsIgnoreCase(req.getRequirementStatus())) {
            throw new RuntimeException("Cannot confirm payment: the classroom owner teacher rejected the student's requirement proof.");
        }
        if (!"PENDING".equalsIgnoreCase(req.getStatus())) {
            throw new RuntimeException("Only PENDING payments can be confirmed (current status: " + req.getStatus() + ").");
        }
        ClassroomEntity capClassroom = req.getClassroom();
        if (capClassroom != null && Boolean.TRUE.equals(capClassroom.getEnrollLimitEnabled())
                && capClassroom.getMaxStudents() != null && capClassroom.getMaxStudents() > 0
                && classroomRepo.countStudentsByClassroom(capClassroom.getId()) >= capClassroom.getMaxStudents()) {
            throw new RuntimeException("Classroom is full. Decline this payment so the student can be refunded.");
        }
        boolean wasAlreadyConfirmed = false;
        long totalAmount = req.getAmount() != null ? req.getAmount() : 0L;
        long adminCommission = Math.round(totalAmount * 0.10);
        long teacherCredit = totalAmount - adminCommission;

        req.setAdminCommissionAmount(adminCommission);
        req.setTeacherCreditAmount(teacherCredit);
        req.setStatus("CONFIRMED");
        req.setDeclineReason(null);
        req.setAdminNote(adminNote != null && !adminNote.trim().isEmpty() ? adminNote.trim() : null);
        supportRepo.updatePaymentRequest(req);

        boolean alreadyMember = req.getClassroom() != null && req.getStudent() != null
                && classroomRepo.getMember(req.getClassroom().getId(), req.getStudent().getId()) != null;
        if (!wasAlreadyConfirmed && !alreadyMember && teacherCredit > 0
                && req.getClassroom() != null && req.getClassroom().getOwner() != null) {
            UserEntity owner = userRepo.getById(req.getClassroom().getOwner().getId());
            long currentBalance = owner.getCreditBalance() != null ? owner.getCreditBalance() : 0L;
            owner.setCreditBalance(currentBalance + teacherCredit);
            userRepo.updateUser(owner);
        }

        enrollStudentIfAllRequirementsMet(req);
        if (req.getStudent() != null && req.getClassroom() != null) {
            createNotification(
                    req.getStudent().getId(),
                    "PAYMENT",
                    "Payment Confirmed: " + req.getClassroom().getClassName(),
                    "Your tuition payment has been confirmed! You are now enrolled.",
                    "/classrooms/" + req.getClassroom().getId() + "/student");
        }
        if (!wasAlreadyConfirmed && teacherCredit > 0 && req.getClassroom() != null && req.getClassroom().getOwner() != null) {
            createNotification(
                    req.getClassroom().getOwner().getId(),
                    "PAYMENT",
                    "New Paid Student (+" + teacherCredit + " MMK)",
                    (req.getStudent() != null ? req.getStudent().getUserName() : "A student")
                            + " enrolled in \"" + req.getClassroom().getClassName() + "\". Credit added to your wallet.",
                    "/wallet");
        }
    }

    @Transactional
    @Override
    public void declinePaymentRequest(String paymentRequestId, String declineReason, String adminNote) {
        PaymentRequestEntity req = supportRepo.getPaymentRequestById(paymentRequestId);
        if (req == null) {
            return;
        }
        if (!"PENDING".equalsIgnoreCase(req.getStatus())) {
            throw new RuntimeException("Only PENDING payments can be declined (current status: " + req.getStatus() + ").");
        }
        req.setStatus("DECLINED");
        req.setDeclineReason(declineReason != null && !declineReason.trim().isEmpty() ? declineReason.trim() : "Payment Verification Failed");
        req.setAdminNote(adminNote != null && !adminNote.trim().isEmpty() ? adminNote.trim() : null);
        supportRepo.updatePaymentRequest(req);
        if (req.getStudent() != null && req.getClassroom() != null) {
            createNotification(
                    req.getStudent().getId(),
                    "PAYMENT",
                    "Payment Declined: " + req.getClassroom().getClassName(),
                    "Reason: " + req.getDeclineReason(),
                    "/to-check");
        }
    }

    @Transactional
    @Override
    public void markPaymentRefunded(String paymentRequestId, String adminNote) {
        PaymentRequestEntity req = supportRepo.getPaymentRequestById(paymentRequestId);
        if (req == null) {
            return;
        }
        if (!"REFUND_REQUESTED".equalsIgnoreCase(req.getStatus())) {
            throw new RuntimeException("Only refund-requested payments can be marked as refunded.");
        }
        req.setStatus("REFUNDED");
        if (adminNote != null && !adminNote.trim().isEmpty()) {
            req.setAdminNote(adminNote.trim());
        }
        supportRepo.updatePaymentRequest(req);
        if (req.getStudent() != null && req.getClassroom() != null) {
            createNotification(
                    req.getStudent().getId(),
                    "PAYMENT",
                    "Refund Completed: " + req.getClassroom().getClassName(),
                    "Your refund of " + req.getAmount() + " MMK has been processed.",
                    "/classrooms/my");
        }
    }

    @Transactional
    @Override
    public void sendDirectMessage(String senderId, String receiverId, String content, String fileName, String fileUrl, String fileType) {
        boolean hasText = content != null && !content.trim().isEmpty();
        boolean hasFile = fileUrl != null && !fileUrl.trim().isEmpty();
        if (!hasText && !hasFile) {
            return;
        }
        UserEntity sender = userRepo.getById(senderId);
        UserEntity receiver = userRepo.getById(receiverId);
        DirectMessageEntity dm = new DirectMessageEntity();
        dm.setId(UUID.randomUUID().toString());
        dm.setSender(sender);
        dm.setReceiver(receiver);
        dm.setContent(hasText ? content.trim() : "");
        dm.setFileName(fileName);
        dm.setFileUrl(fileUrl);
        dm.setFileType(fileType);
        supportRepo.saveDirectMessage(dm);
        if (sender != null && receiver != null && !sender.getId().equals(receiver.getId())) {
            String snippet = hasText ? content.trim() : ("Sent an attachment: " + fileName);
            if (snippet.length() > 80) {
                snippet = snippet.substring(0, 77) + "...";
            }
            createNotification(
                    receiver.getId(),
                    "MESSAGE",
                    "New Message from " + sender.getUserName(),
                    snippet,
                    "/messages?userId=" + sender.getId());
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<DirectMessageModel> getDirectMessagesBetween(String userAId, String userBId) {
        return SupportMapper.toDirectMessageModelList(supportRepo.getDirectMessagesBetween(userAId, userBId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserModel> getDirectMessagePartners(String userId) {
        return UserMapper.toUserModelList(supportRepo.getDirectMessagePartners(userId));
    }

    @Transactional
    @Override
    public void ensureDefaultCategoriesAndTags() {
        List<TaxonomyEntity> existingCategories = supportRepo.getTaxonomyByType("CATEGORY");
        if (existingCategories == null || existingCategories.isEmpty()) {
            for (String cat : DEFAULT_CATEGORIES) {
                if (supportRepo.getTaxonomyByNameAndType(cat, "CATEGORY") == null) {
                    supportRepo.saveTaxonomy(SupportMapper.toTaxonomyEntity(cat, "CATEGORY"));
                }
            }
        }
        List<TaxonomyEntity> existingTags = supportRepo.getTaxonomyByType("TAG");
        if (existingTags == null || existingTags.isEmpty()) {
            for (String tag : DEFAULT_TAGS) {
                if (supportRepo.getTaxonomyByNameAndType(tag, "TAG") == null) {
                    supportRepo.saveTaxonomy(SupportMapper.toTaxonomyEntity(tag, "TAG"));
                }
            }
        }
    }

    @Transactional
    @Override
    public List<TaxonomyModel> getCategories() {
        ensureDefaultCategoriesAndTags();
        return SupportMapper.toTaxonomyModelList(supportRepo.getTaxonomyByType("CATEGORY"));
    }

    @Transactional
    @Override
    public List<TaxonomyModel> getTags() {
        ensureDefaultCategoriesAndTags();
        return SupportMapper.toTaxonomyModelList(supportRepo.getTaxonomyByType("TAG"));
    }

    @Transactional
    @Override
    public void createTaxonomyItem(String name, String type) {
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        String cleanType = "TAG".equalsIgnoreCase(type) ? "TAG" : "CATEGORY";
        TaxonomyEntity existing = supportRepo.getTaxonomyByNameAndType(name.trim(), cleanType);
        if (existing == null) {
            supportRepo.saveTaxonomy(SupportMapper.toTaxonomyEntity(name.trim(), cleanType));
        }
    }

    @Transactional
    @Override
    public void deleteTaxonomyItem(String id) {
        supportRepo.deleteTaxonomy(id);
    }

    @Transactional
    @Override
    public void submitTaxonomyRequest(String userId, String name, String type, String note) {
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        UserEntity requester = userRepo.getById(userId);
        String cleanType = "TAG".equalsIgnoreCase(type) ? "TAG" : "CATEGORY";
        TaxonomyRequestEntity req = SupportMapper.toTaxonomyRequestEntity(requester, name.trim(), cleanType, note);
        supportRepo.saveTaxonomyRequest(req);
        notifyAdmins(
                "TAXONOMY",
                "New " + ("TAG".equals(cleanType) ? "Tag" : "Category") + " Request",
                (requester != null ? requester.getUserName() : "A user") + " requested \"" + name.trim() + "\".",
                "/control-hub?tab=requests");
    }

    @Transactional(readOnly = true)
    @Override
    public List<TaxonomyRequestModel> getAllTaxonomyRequests() {
        return SupportMapper.toTaxonomyRequestModelList(supportRepo.getAllTaxonomyRequests());
    }

    @Transactional(readOnly = true)
    @Override
    public List<TaxonomyRequestModel> getUserTaxonomyRequests(String userId) {
        return SupportMapper.toTaxonomyRequestModelList(supportRepo.getTaxonomyRequestsByUser(userId));
    }

    @Transactional
    @Override
    public void reviewTaxonomyRequest(String requestId, boolean accept, String adminNote) {
        TaxonomyRequestEntity req = supportRepo.getTaxonomyRequestById(requestId);
        if (req == null) {
            return;
        }
        if (!"PENDING".equalsIgnoreCase(req.getStatus())) {
            throw new RuntimeException("This request has already been reviewed.");
        }
        req.setStatus(accept ? "ACCEPTED" : "DECLINED");
        req.setAdminNote(adminNote != null && !adminNote.trim().isEmpty() ? adminNote.trim() : null);
        supportRepo.updateTaxonomyRequest(req);

        if (accept) {
            createTaxonomyItem(req.getName(), req.getType());
        }
        if (req.getRequester() != null) {
            createNotification(
                    req.getRequester().getId(),
                    "TAXONOMY",
                    (accept ? "Request Accepted: " : "Request Declined: ") + req.getName(),
                    accept ? "Your requested " + req.getType().toLowerCase() + " is now available."
                           : (req.getAdminNote() != null ? "Admin note: " + req.getAdminNote() : "Your request was declined."),
                    "/support-center");
        }
    }

    @Transactional
    @Override
    public void sendSupportMessage(String threadUserId, String senderId, boolean fromAdmin, String content) {
        if (content == null || content.trim().isEmpty()) {
            return;
        }
        UserEntity threadUser = userRepo.getById(threadUserId);
        UserEntity sender = userRepo.getById(senderId);
        supportRepo.saveSupportMessage(
                SupportMapper.toSupportMessageEntity(threadUser, sender, fromAdmin, content));
        String snippet = content.trim();
        if (snippet.length() > 90) {
            snippet = snippet.substring(0, 87) + "...";
        }
        if (fromAdmin) {
            if (threadUser != null) {
                createNotification(
                        threadUser.getId(),
                        "SUPPORT",
                        "Admin Support Reply",
                        snippet,
                        "/support-center");
            }
        } else {
            notifyAdmins(
                    "SUPPORT",
                    "Support Message from " + (sender != null ? sender.getUserName() : "User"),
                    snippet,
                    "/control-hub?tab=support&threadUserId=" + (threadUser != null ? threadUser.getId() : ""));
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<SupportMessageModel> getMessagesForThread(String threadUserId) {
        return SupportMapper.toSupportMessageModelList(supportRepo.getMessagesByThreadUser(threadUserId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserModel> getSupportThreadUsers() {
        return UserMapper.toUserModelList(supportRepo.getDistinctSupportThreadUsers());
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserModel> getMessageableContacts(String userId) {
        Map<String, UserModel> contacts = new LinkedHashMap<>();
        for (UserModel partner : getDirectMessagePartners(userId)) {
            if (partner != null && !userId.equals(partner.getId())) {
                contacts.putIfAbsent(partner.getId(), partner);
            }
        }
        for (UserModel peer : UserMapper.toUserModelList(supportRepo.getClassmatesAndCoTeachers(userId))) {
            if (peer != null && !userId.equals(peer.getId())) {
                contacts.putIfAbsent(peer.getId(), peer);
            }
        }
        return new ArrayList<>(contacts.values());
    }

    @Transactional(readOnly = true)
    @Override
    public List<PaymentRequestModel> getTeacherConfirmedEarnings(String teacherId) {
        return SupportMapper.toPaymentRequestModelList(supportRepo.getConfirmedPaymentsByTeacher(teacherId));
    }

    @Transactional
    @Override
    public WithdrawalRequestModel submitWithdrawalRequest(String teacherId, Long requestedAmount, String paymentMethod,
            String accountName, String accountNumber, String notes) {
        if (requestedAmount == null || requestedAmount < 50000L) {
            throw new RuntimeException("Minimum withdrawal amount is 50,000 MMK per transaction.");
        }
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new RuntimeException("Please choose a payment method.");
        }
        if (accountName == null || accountName.trim().isEmpty() || accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new RuntimeException("Please provide your payment account name and account number.");
        }

        UserEntity teacher = userRepo.getById(teacherId);
        long currentBalance = teacher.getCreditBalance() != null ? teacher.getCreditBalance() : 0L;
        if (requestedAmount > currentBalance) {
            throw new RuntimeException("Insufficient credit balance. Available: " + currentBalance + " MMK.");
        }

        long transactionFee = Math.round(requestedAmount * 0.03);
        long netAmount = requestedAmount - transactionFee;

        teacher.setCreditBalance(currentBalance - requestedAmount);
        userRepo.updateUser(teacher);

        WithdrawalRequestEntity w = new WithdrawalRequestEntity();
        w.setId(UUID.randomUUID().toString());
        w.setTeacher(teacher);
        w.setRequestedAmount(requestedAmount);
        w.setTransactionFee(transactionFee);
        w.setNetAmount(netAmount);
        w.setCurrency("MMK");
        w.setPaymentMethod(paymentMethod.trim());
        w.setAccountName(accountName.trim());
        w.setAccountNumber(accountNumber.trim());
        w.setAdminNote(notes != null && !notes.trim().isEmpty() ? notes.trim() : null);
        w.setStatus("PENDING");
        supportRepo.saveWithdrawalRequest(w);
        notifyAdmins(
                "WITHDRAWAL",
                "New Withdrawal Request (" + requestedAmount + " MMK)",
                teacher.getUserName() + " requested a withdrawal via " + w.getPaymentMethod() + " (Net: " + netAmount + " MMK).",
                "/control-hub?tab=withdrawals");
        return SupportMapper.toWithdrawalRequestModel(w);
    }

    @Transactional(readOnly = true)
    @Override
    public List<WithdrawalRequestModel> getTeacherWithdrawals(String teacherId) {
        return SupportMapper.toWithdrawalRequestModelList(supportRepo.getWithdrawalRequestsByTeacher(teacherId));
    }

    @Transactional(readOnly = true)
    @Override
    public List<WithdrawalRequestModel> getAllWithdrawals() {
        return SupportMapper.toWithdrawalRequestModelList(supportRepo.getAllWithdrawalRequests());
    }

    @Transactional
    @Override
    public void reviewWithdrawalRequest(String withdrawalId, String adminId, boolean approve, String adminRemarks) {
        WithdrawalRequestEntity w = supportRepo.getWithdrawalRequestById(withdrawalId);
        if (w == null || !"PENDING".equalsIgnoreCase(w.getStatus())) {
            return;
        }
        UserEntity reviewer = userRepo.getById(adminId);
        if (reviewer == null || reviewer.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only administrators can review withdrawals.");
        }
        if (approve) {
            w.setStatus("COMPLETED");
        } else {
            w.setStatus("DECLINED");
            if (w.getTeacher() != null) {
                UserEntity teacher = userRepo.getById(w.getTeacher().getId());
                long currentBalance = teacher.getCreditBalance() != null ? teacher.getCreditBalance() : 0L;
                long refundAmount = w.getRequestedAmount() != null ? w.getRequestedAmount() : 0L;
                teacher.setCreditBalance(currentBalance + refundAmount);
                userRepo.updateUser(teacher);
            }
        }
        if (adminRemarks != null && !adminRemarks.trim().isEmpty()) {
            w.setAdminNote(adminRemarks.trim());
        }
        supportRepo.updateWithdrawalRequest(w);
        if (w.getTeacher() != null) {
            createNotification(
                    w.getTeacher().getId(),
                    "WITHDRAWAL",
                    approve ? "Withdrawal Completed (" + w.getNetAmount() + " MMK)" : "Withdrawal Declined (Credit Refunded)",
                    approve ? ("Your payout via " + w.getPaymentMethod() + " has been marked paid.")
                            : ("Your withdrawal of " + w.getRequestedAmount() + " MMK was declined and refunded to your credit balance."),
                    "/wallet");
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<PaymentRequestModel> getPendingRequirementRequestsForOwner(String ownerTeacherId) {
        return SupportMapper.toPaymentRequestModelList(supportRepo.getPendingRequirementRequestsByOwner(ownerTeacherId));
    }

    @Transactional
    @Override
    public void createNotification(String userId, String type, String title, String message, String linkUrl) {
        if (userId == null || userId.trim().isEmpty()) {
            return;
        }
        try {
            UserEntity user = userRepo.getById(userId);
            if (user == null) {
                return;
            }
            NotificationEntity n = new NotificationEntity();
            n.setId(UUID.randomUUID().toString());
            n.setUser(user);
            n.setType(type != null ? type : "GENERAL");
            String safeTitle = title != null ? title : "Notification";
            if (safeTitle.length() > 180) {
                safeTitle = safeTitle.substring(0, 177) + "...";
            }
            String safeMessage = message != null ? message : "";
            if (safeMessage.length() > 600) {
                safeMessage = safeMessage.substring(0, 597) + "...";
            }
            n.setTitle(safeTitle);
            n.setMessage(safeMessage);
            n.setLinkUrl(linkUrl);
            n.setReadFlag(false);
            supportRepo.saveNotification(n);
        } catch (RuntimeException ignored) {
        }
    }

    @Transactional
    @Override
    public void notifyAdmins(String type, String title, String message, String linkUrl) {
        List<UserEntity> admins = userRepo.getActiveAdmins();
        if (admins == null) {
            return;
        }
        for (UserEntity u : admins) {
            createNotification(u.getId(), type, title, message, linkUrl);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<NotificationModel> getUserNotifications(String userId, int limit) {
        return SupportMapper.toNotificationModelList(supportRepo.getNotificationsByUser(userId, limit));
    }

    @Transactional(readOnly = true)
    @Override
    public long getUnreadNotificationCount(String userId) {
        return supportRepo.countUnreadNotifications(userId);
    }

    @Transactional(readOnly = true)
    @Override
    public NotificationModel getNotificationById(String notificationId) {
        return SupportMapper.toNotificationModel(supportRepo.getNotificationById(notificationId));
    }

    @Transactional
    @Override
    public void markNotificationRead(String notificationId, String userId) {
        supportRepo.markNotificationRead(notificationId, userId);
    }

    @Transactional
    @Override
    public void markAllNotificationsRead(String userId) {
        supportRepo.markAllNotificationsRead(userId);
    }

    @Transactional
    @Override
    public void clearUserNotifications(String userId) {
        supportRepo.clearUserNotifications(userId);
    }

    @Transactional(readOnly = true)
    @Override
    public long countAdminPendingActionItems() {
        return supportRepo.countAdminPendingActionItems();
    }

}
