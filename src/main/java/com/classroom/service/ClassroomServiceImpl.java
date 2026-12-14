package com.classroom.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.AssignmentEntity;
import com.classroom.entity.AssignmentSubmissionEntity;
import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.ClassroomMemberEntity;
import com.classroom.entity.UserEntity;
import com.classroom.mapper.ClassroomMapper;
import com.classroom.model.ClassroomMemberModel;
import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;
import com.classroom.repository.AssignmentRepository;
import com.classroom.repository.ClassroomRepository;
import com.classroom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ClassroomServiceImpl implements ClassroomService {

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    private final ClassroomRepository classroomRepo;
    private final UserRepository userRepo;
    private final AssignmentRepository assignmentRepo;
    private final SupportService supportService;

    private String generateUniqueClassCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            }
            code = sb.toString();
        } while (classroomRepo.getByClassCode(code) != null);
        return code;
    }

    @Transactional(readOnly = true)
    @Override
    public String generateNewClassCode() {
        return generateUniqueClassCode();
    }

    @Transactional
    @Override
    public String createClassroom(ClassroomModel model, String ownerId) {
        UserEntity owner = userRepo.getById(ownerId);
        String requestedCode = (model.getClassCode() != null && !model.getClassCode().trim().isEmpty())
                ? model.getClassCode().trim().toUpperCase()
                : null;
        String code = (requestedCode != null
                && !"G09X4K".equalsIgnoreCase(requestedCode)
                && classroomRepo.getByClassCode(requestedCode) == null)
                ? requestedCode
                : generateUniqueClassCode();

        ClassroomEntity classroom = ClassroomMapper.toClassroomEntity(model, owner, code);
        classroom.setInviteHash(generateInviteHash(classroom.getId(), code));
        String classroomId = classroomRepo.saveClassroom(classroom);

        // Automatically enroll the creator as TEACHER
        ClassroomMemberEntity member = new ClassroomMemberEntity();
        member.setId(UUID.randomUUID().toString());
        member.setClassroom(classroom);
        member.setUser(owner);
        member.setRole(ClassroomRole.TEACHER);
        classroomRepo.saveMember(member);

        return classroomId;
    }

    private void validateEnrollmentAvailability(ClassroomEntity classroom) {
        if (Boolean.TRUE.equals(classroom.getEnrollDurationEnabled())
                && classroom.getEnrollDeadline() != null
                && LocalDateTime.now().isAfter(classroom.getEnrollDeadline())) {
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
    }

    private void populateEnrollmentCapacity(ClassroomModel model, long studentCount, double[] reviewStats) {
        model.setStudentCount(studentCount);
        if (Boolean.TRUE.equals(model.getEnrollLimitEnabled()) && model.getMaxStudents() != null && model.getMaxStudents() > 0) {
            long left = Math.max(0L, model.getMaxStudents() - studentCount);
            model.setSpotsLeft(left);
            model.setEnrollmentFull(left <= 0);
        } else {
            model.setSpotsLeft(0L);
            model.setEnrollmentFull(false);
        }
        if (reviewStats != null && reviewStats[0] > 0) {
            model.setRatingCount(Math.round(reviewStats[0]));
            model.setAverageRating(Math.round(reviewStats[1] * 10.0) / 10.0);
        } else {
            model.setRatingCount(0L);
            model.setAverageRating(0.0);
        }
    }

    @Transactional
    @Override
    public ClassroomModel joinClassroomByCode(String classCode, String userId) {
        ClassroomEntity classroom = classroomRepo.getByClassCode(classCode);
        if (classroom == null) {
            throw new RuntimeException("Invalid class code! No classroom found for: " + classCode);
        }
        if (Boolean.TRUE.equals(classroom.getArchived())) {
            throw new RuntimeException("This classroom has been archived and is not accepting new enrollments.");
        }
        if (Boolean.TRUE.equals(classroom.getBanned())) {
            String reason = classroom.getBanReason() != null ? classroom.getBanReason() : "Policy Violation";
            String msg = (classroom.getBanMessage() != null && !classroom.getBanMessage().isEmpty()) ? " — " + classroom.getBanMessage() : "";
            throw new RuntimeException("This classroom has been suspended by an administrator (" + reason + ")" + msg);
        }

        ClassroomMemberEntity existing = classroomRepo.getMember(classroom.getId(), userId);
        if (existing != null) {
            return ClassroomMapper.toClassroomModel(classroom, existing.getRole());
        }

        validateEnrollmentAvailability(classroom);

        if (("PAID".equalsIgnoreCase(classroom.getPricingType()) && classroom.getTuitionFee() != null && classroom.getTuitionFee() > 0)
                || Boolean.TRUE.equals(classroom.getRequirementEnabled())) {
            throw new RuntimeException("PAYMENT_REQUIRED:" + classroom.getId());
        }

        UserEntity user = userRepo.getById(userId);
        ClassroomMemberEntity member = new ClassroomMemberEntity();
        member.setId(UUID.randomUUID().toString());
        member.setClassroom(classroom);
        member.setUser(user);
        member.setRole(ClassroomRole.STUDENT);
        classroomRepo.saveMember(member);

        return ClassroomMapper.toClassroomModel(classroom, ClassroomRole.STUDENT);
    }

    private String generateInviteHash(String classroomId, String classCode) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String raw = classroomId + ":" + classCode + ":" + UUID.randomUUID().toString();
            byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            return UUID.randomUUID().toString().replace("-", "");
        }
    }

    @Transactional
    @Override
    public ClassroomModel joinClassroomByInviteHash(String inviteHash, String userId) {
        if (inviteHash == null || inviteHash.trim().isEmpty()) {
            throw new RuntimeException("Invalid classroom invite link!");
        }
        ClassroomEntity classroom = classroomRepo.getByInviteHash(inviteHash);
        if (classroom == null) {
            throw new RuntimeException("This invite link is invalid or has expired because the teacher changed the class code.");
        }
        if (Boolean.TRUE.equals(classroom.getArchived())) {
            throw new RuntimeException("This classroom has been archived and is not accepting new enrollments.");
        }
        if (Boolean.TRUE.equals(classroom.getBanned())) {
            String reason = classroom.getBanReason() != null ? classroom.getBanReason() : "Policy Violation";
            String msg = (classroom.getBanMessage() != null && !classroom.getBanMessage().isEmpty()) ? " — " + classroom.getBanMessage() : "";
            throw new RuntimeException("This classroom has been suspended by an administrator (" + reason + ")" + msg);
        }

        ClassroomMemberEntity existing = classroomRepo.getMember(classroom.getId(), userId);
        if (existing != null) {
            return ClassroomMapper.toClassroomModel(classroom, existing.getRole());
        }

        validateEnrollmentAvailability(classroom);

        if (("PAID".equalsIgnoreCase(classroom.getPricingType()) && classroom.getTuitionFee() != null && classroom.getTuitionFee() > 0)
                || Boolean.TRUE.equals(classroom.getRequirementEnabled())) {
            throw new RuntimeException("PAYMENT_REQUIRED:" + classroom.getId());
        }

        UserEntity user = userRepo.getById(userId);
        ClassroomMemberEntity member = new ClassroomMemberEntity();
        member.setId(UUID.randomUUID().toString());
        member.setClassroom(classroom);
        member.setUser(user);
        member.setRole(ClassroomRole.STUDENT);
        classroomRepo.saveMember(member);

        return ClassroomMapper.toClassroomModel(classroom, ClassroomRole.STUDENT);
    }

    @Transactional(readOnly = true)
    @Override
    public ClassroomModel getClassroomByInviteHash(String inviteHash) {
        if (inviteHash == null || inviteHash.trim().isEmpty()) {
            return null;
        }
        ClassroomEntity classroom = classroomRepo.getByInviteHash(inviteHash);
        if (classroom == null) {
            return null;
        }
        return ClassroomMapper.toClassroomModel(classroom, null);
    }

    @Transactional
    @Override
    public String ensureInviteHash(String classroomId) {
        ClassroomEntity classroom = classroomRepo.getById(classroomId);
        if (classroom.getInviteHash() == null || classroom.getInviteHash().isEmpty()) {
            classroom.setInviteHash(generateInviteHash(classroom.getId(), classroom.getClassCode()));
            classroomRepo.updateClassroom(classroom);
        }
        return classroom.getInviteHash();
    }

    @Transactional(readOnly = true)
    @Override
    public ClassroomModel getClassroomMembership(String classroomId, String userId) {
        if (classroomId == null || userId == null) {
            return null;
        }
        ClassroomMemberEntity member = classroomRepo.getMember(classroomId, userId);
        if (member == null) {
            return null;
        }
        return ClassroomMapper.toClassroomModel(member.getClassroom(), member.getRole());
    }

    @Transactional(readOnly = true)
    @Override
    public ClassroomModel getClassroomForUser(String classroomId, String userId) {
        if (userId != null) {
            ClassroomMemberEntity member = classroomRepo.getMember(classroomId, userId);
            if (member != null) {
                return ClassroomMapper.toClassroomModel(member.getClassroom(), member.getRole());
            }
        }
        throw new RuntimeException("Access denied: you do not belong to this classroom!");
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomModel> getUserClassroomsByRole(String userId, ClassroomRole role) {
        return ClassroomMapper.fromMemberEntityList(classroomRepo.getMembersByUserAndRole(userId, role));
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomModel> getAllPublicClassrooms() {
        return searchPublicClassrooms(null);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomModel> searchPublicClassrooms(String query) {
        List<ClassroomEntity> entities = classroomRepo.getAllClassrooms();
        String q = (query != null) ? query.trim().toLowerCase() : "";
        List<ClassroomModel> models = new ArrayList<>();
        List<String> matchedIds = new ArrayList<>();
        for (ClassroomEntity entity : entities) {
            if (!q.isEmpty()) {
                String hay = ((entity.getClassName() != null ? entity.getClassName() : "") + " "
                        + (entity.getDescription() != null ? entity.getDescription() : "") + " "
                        + (entity.getCategory() != null ? entity.getCategory() : "") + " "
                        + (entity.getOwner() != null && entity.getOwner().getUserName() != null ? entity.getOwner().getUserName() : ""))
                        .toLowerCase();
                if (!hay.contains(q)) {
                    continue;
                }
            }
            ClassroomModel m = ClassroomMapper.toClassroomModel(entity, null);
            models.add(m);
            matchedIds.add(entity.getId());
        }
        if (!matchedIds.isEmpty()) {
            Map<String, Long> studentCounts = classroomRepo.countStudentsByClassroomIds(matchedIds);
            Map<String, double[]> reviewStatsMap = classroomRepo.getReviewStatsByClassroomIds(matchedIds);
            for (ClassroomModel m : models) {
                populateEnrollmentCapacity(
                        m,
                        studentCounts.getOrDefault(m.getId(), 0L),
                        reviewStatsMap.get(m.getId()));
            }
        }
        return models;
    }

    @Transactional(readOnly = true)
    @Override
    public ClassroomModel getPublicClassroomOverview(String classroomId, String currentUserId) {
        ClassroomEntity entity = classroomRepo.getByIdWithOwner(classroomId);
        if (entity == null || Boolean.TRUE.equals(entity.getArchived()) || Boolean.TRUE.equals(entity.getBanned())) {
            return null;
        }
        ClassroomRole role = null;
        if (currentUserId != null) {
            ClassroomMemberEntity member = classroomRepo.getMember(classroomId, currentUserId);
            if (member != null) {
                role = member.getRole();
            }
        }
        boolean isPublic = entity.getVisibility() == null || "PUBLIC".equalsIgnoreCase(entity.getVisibility());
        if (!isPublic && role == null) {
            return null;
        }
        ClassroomModel model = ClassroomMapper.toClassroomModel(entity, role);
        List<String> singleId = Collections.singletonList(classroomId);
        long studentCount = classroomRepo.countStudentsByClassroomIds(singleId).getOrDefault(classroomId, 0L);
        double[] reviewStats = classroomRepo.getReviewStatsByClassroomIds(singleId).get(classroomId);
        populateEnrollmentCapacity(model, studentCount, reviewStats);
        return model;
    }

    @Transactional(readOnly = true)
    @Override
    public ClassroomModel getClassroomForCheckout(String classroomId, String currentUserId) {
        ClassroomEntity entity = classroomRepo.getByIdWithOwner(classroomId);
        if (entity == null || Boolean.TRUE.equals(entity.getArchived()) || Boolean.TRUE.equals(entity.getBanned())) {
            return null;
        }
        ClassroomRole role = null;
        if (currentUserId != null) {
            ClassroomMemberEntity member = classroomRepo.getMember(classroomId, currentUserId);
            if (member != null) {
                role = member.getRole();
            }
        }
        ClassroomModel model = ClassroomMapper.toClassroomModel(entity, role);
        List<String> singleId = Collections.singletonList(classroomId);
        long studentCount = classroomRepo.countStudentsByClassroomIds(singleId).getOrDefault(classroomId, 0L);
        double[] reviewStats = classroomRepo.getReviewStatsByClassroomIds(singleId).get(classroomId);
        populateEnrollmentCapacity(model, studentCount, reviewStats);
        return model;
    }

    @Transactional
    @Override
    public ClassroomModel enrollInPublicClassroom(String classroomId, String userId) {
        ClassroomEntity classroom = classroomRepo.getByIdWithOwner(classroomId);
        if (classroom == null || Boolean.TRUE.equals(classroom.getArchived()) || Boolean.TRUE.equals(classroom.getBanned())) {
            throw new RuntimeException("This classroom is unavailable for enrollment.");
        }
        boolean isPublic = classroom.getVisibility() == null || "PUBLIC".equalsIgnoreCase(classroom.getVisibility());
        if (!isPublic) {
            throw new RuntimeException("This classroom is private and requires a class code or invite link.");
        }
        ClassroomMemberEntity existing = classroomRepo.getMember(classroomId, userId);
        if (existing != null) {
            return ClassroomMapper.toClassroomModel(classroom, existing.getRole());
        }
        validateEnrollmentAvailability(classroom);
        if (("PAID".equalsIgnoreCase(classroom.getPricingType()) && classroom.getTuitionFee() != null && classroom.getTuitionFee() > 0)
                || Boolean.TRUE.equals(classroom.getRequirementEnabled())) {
            throw new RuntimeException("PAYMENT_REQUIRED:" + classroom.getId());
        }
        UserEntity user = userRepo.getById(userId);
        ClassroomMemberEntity member = new ClassroomMemberEntity();
        member.setId(UUID.randomUUID().toString());
        member.setClassroom(classroom);
        member.setUser(user);
        member.setRole(ClassroomRole.STUDENT);
        member.setPaymentMethod("FREE");
        member.setPaidAmount(0L);
        classroomRepo.saveMember(member);
        return ClassroomMapper.toClassroomModel(classroom, ClassroomRole.STUDENT);
    }

    @Transactional
    @Override
    public ClassroomModel processPaidClassroomEnrollment(String classroomId, String userId, String paymentMethod, String paymentReference) {
        ClassroomEntity classroom = classroomRepo.getByIdWithOwner(classroomId);
        if (classroom == null || Boolean.TRUE.equals(classroom.getArchived())) {
            throw new RuntimeException("This classroom is unavailable for enrollment.");
        }
        ClassroomMemberEntity existing = classroomRepo.getMember(classroomId, userId);
        if (existing != null) {
            return ClassroomMapper.toClassroomModel(classroom, existing.getRole());
        }
        UserEntity user = userRepo.getById(userId);
        ClassroomMemberEntity member = new ClassroomMemberEntity();
        member.setId(UUID.randomUUID().toString());
        member.setClassroom(classroom);
        member.setUser(user);
        member.setRole(ClassroomRole.STUDENT);
        member.setPaymentMethod(paymentMethod != null && !paymentMethod.trim().isEmpty() ? paymentMethod.trim().toUpperCase() : "KBZPAY");
        member.setPaidAmount(classroom.getTuitionFee() != null ? classroom.getTuitionFee() : 0L);
        member.setPaymentReference(paymentReference != null && !paymentReference.trim().isEmpty()
                ? paymentReference.trim()
                : "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        classroomRepo.saveMember(member);
        return ClassroomMapper.toClassroomModel(classroom, ClassroomRole.STUDENT);
    }
    
    @Transactional
    @Override
    public String regenerateOrChangeClassCode(String classroomId, String userId, String customNewCode) {
        ClassroomEntity classroom = classroomRepo.getByIdWithOwner(classroomId);
        verifyClassroomOwner(classroom, userId, "Only the classroom owner can change the class code!");

        String nextCode;
        if (customNewCode != null && !customNewCode.isEmpty()) {
            nextCode = customNewCode.trim().toUpperCase();
            ClassroomEntity existing = classroomRepo.getByClassCode(nextCode);
            if (existing != null && !existing.getId().equals(classroomId)) {
                throw new RuntimeException("That class code is already in use by another classroom!");
            }
        } else {
            nextCode = generateUniqueClassCode();
        }

        classroom.setClassCode(nextCode);
        classroom.setInviteHash(generateInviteHash(classroom.getId(), nextCode));
        classroomRepo.updateClassroom(classroom);
        return nextCode;
    }

    @Transactional
    @Override
    public void setClassroomArchived(String classroomId, String userId, boolean archived) {
        ClassroomEntity classroom = classroomRepo.getByIdWithOwner(classroomId);
        verifyClassroomOwner(classroom, userId, "Only the classroom owner can archive or restore this classroom!");
        classroom.setArchived(archived);
        classroomRepo.updateClassroom(classroom);
    }

    private void verifyClassroomOwner(ClassroomEntity classroom, String userId, String errorMsg) {
        if (classroom == null) {
            throw new RuntimeException("Classroom not found.");
        }
        if (classroom.getOwner() == null || !classroom.getOwner().getId().equals(userId)) {
            throw new RuntimeException(errorMsg);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomModel> getArchivedClassrooms(String userId) {
        List<ClassroomEntity> entities = classroomRepo.getArchivedClassroomsByUser(userId);
        List<ClassroomModel> models = new ArrayList<>();
        for (ClassroomEntity entity : entities) {
            ClassroomRole role = null;
            if (entity.getOwner() != null && entity.getOwner().getId().equals(userId)) {
                role = ClassroomRole.TEACHER;
            } else {
                ClassroomMemberEntity mem = classroomRepo.getMember(entity.getId(), userId);
                if (mem != null) {
                    role = mem.getRole();
                }
            }
            models.add(ClassroomMapper.toClassroomModel(entity, role != null ? role : ClassroomRole.STUDENT));
        }
        return models;
    }

    private static boolean isAsgVisibleTo(AssignmentEntity a, String studentId) {
        String assigned = a.getAssignedStudentIds();
        if (assigned == null || assigned.trim().isEmpty()) {
            return true;
        }
        for (String sid : assigned.split(",")) {
            if (sid.trim().equals(studentId)) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomMemberModel> getClassroomMembers(String classroomId) {
        List<ClassroomMemberModel> members = ClassroomMapper.toClassroomMemberModelList(classroomRepo.getMembersByClassroom(classroomId));
        List<AssignmentEntity> assignments = assignmentRepo.getAssignmentsByClassroom(classroomId);
        Map<String, AssignmentSubmissionEntity> subByAsgAndStudent = new HashMap<>();
        for (AssignmentSubmissionEntity s : assignmentRepo.getSubmissionsByClassroom(classroomId)) {
            if (s.getAssignment() != null && s.getStudent() != null) {
                subByAsgAndStudent.put(s.getAssignment().getId() + ":" + s.getStudent().getId(), s);
            }
        }

        for (ClassroomMemberModel m : members) {
            if (m.getRole() == ClassroomRole.STUDENT) {
                long submitted = 0L;
                long earned = 0L;
                int totalAsg = 0;
                long totalPossibleMark = 0L;
                if (assignments != null) {
                    for (AssignmentEntity a : assignments) {
                        if (!isAsgVisibleTo(a, m.getUserId())) {
                            continue;
                        }
                        totalAsg++;
                        totalPossibleMark += (a.getMaxScore() != null ? a.getMaxScore() : 100);
                        AssignmentSubmissionEntity sub = subByAsgAndStudent.get(a.getId() + ":" + m.getUserId());
                        if (sub != null) {
                            submitted++;
                            if (sub.getScore() != null) {
                                earned += sub.getScore();
                            }
                        }
                    }
                }
                m.setSubmittedAssignmentsCount(submitted);
                m.setTotalAssignmentsCount(totalAsg);
                m.setEligibleForCompletion(submitted >= totalAsg);
                if (!Boolean.TRUE.equals(m.getCompleted())) {
                    m.setEarnedMark(earned);
                    m.setTotalMark(totalPossibleMark);
                }
            }
        }
        return members;
    }

    @Transactional
    @Override
    public void removeMemberFromClassroom(String classroomId, String requesterId, String memberId) {
        ClassroomMemberEntity requester = classroomRepo.getMember(classroomId, requesterId);
        if (requester == null || requester.getRole() != ClassroomRole.TEACHER) {
            throw new RuntimeException("Only a Teacher can remove members from this classroom!");
        }
        ClassroomMemberEntity target = classroomRepo.getMemberById(memberId);
        if (target == null || !target.getClassroom().getId().equals(classroomId)) {
            throw new RuntimeException("Member not found in this classroom!");
        }
        if (target.getClassroom().getOwner().getId().equals(target.getUser().getId())) {
            throw new RuntimeException("The classroom owner cannot be removed!");
        }
        if (target.getRole() == ClassroomRole.TEACHER
                && !target.getClassroom().getOwner().getId().equals(requesterId)) {
            throw new RuntimeException("Only the Classroom Owner can remove other teachers!");
        }
        classroomRepo.deleteMember(target);
    }

    @Transactional
    @Override
    public void promoteStudentsToTeachers(String classroomId, String requesterId, List<String> memberIds) {
        ClassroomEntity ownerCheck = classroomRepo.getByIdWithOwner(classroomId);
        if (ownerCheck == null || ownerCheck.getOwner() == null || !ownerCheck.getOwner().getId().equals(requesterId)) {
            throw new RuntimeException("Only the Classroom Owner Teacher can promote students to Teachers!");
        }
        if (memberIds == null || memberIds.isEmpty()) {
            return;
        }
        Map<String, ClassroomMemberEntity> membersById = new HashMap<>();
        for (ClassroomMemberEntity m : classroomRepo.getMembersByClassroom(classroomId)) {
            membersById.put(m.getId(), m);
        }
        for (String mid : memberIds) {
            if (mid == null || mid.trim().isEmpty()) {
                continue;
            }
            ClassroomMemberEntity target = membersById.get(mid.trim());
            if (target != null && target.getRole() == ClassroomRole.STUDENT) {
                target.setRole(ClassroomRole.TEACHER);
                if (target.getUser() != null) {
                    supportService.createNotification(
                            target.getUser().getId(),
                            "CLASSROOM",
                            "Promoted to Teacher: " + target.getClassroom().getClassName(),
                            "You now have Teacher permissions in \"" + target.getClassroom().getClassName() + "\".",
                            "/classrooms/" + classroomId + "/stream");
                }
            }
        }
    }

    @Transactional
    @Override
    public void revokeTeacherRole(String classroomId, String ownerTeacherId, String memberId) {
        ClassroomEntity classroom = classroomRepo.getByIdWithOwner(classroomId);
        if (classroom == null || classroom.getOwner() == null || !classroom.getOwner().getId().equals(ownerTeacherId)) {
            throw new RuntimeException("Only the Classroom Owner Teacher can revoke Teacher permissions!");
        }
        ClassroomMemberEntity target = classroomRepo.getMemberById(memberId);
        if (target == null || !target.getClassroom().getId().equals(classroomId)) {
            throw new RuntimeException("Member not found in this classroom.");
        }
        if (target.getUser() != null && target.getUser().getId().equals(classroom.getOwner().getId())) {
            throw new RuntimeException("Cannot revoke the Classroom Owner Teacher!");
        }
        if (target.getRole() != ClassroomRole.TEACHER) {
            throw new RuntimeException("This member is not a Teacher.");
        }
        target.setRole(ClassroomRole.STUDENT);
        if (target.getUser() != null) {
            supportService.createNotification(
                    target.getUser().getId(),
                    "CLASSROOM",
                    "Teacher Role Revoked: " + classroom.getClassName(),
                    "Your role in \"" + classroom.getClassName() + "\" was changed back to Student by the Owner Teacher.",
                    "/classrooms/" + classroomId + "/student");
        }
    }

    @Transactional
    @Override
    public void markStudentsCompleted(String classroomId, String ownerTeacherId, List<String> memberIds) {
        ClassroomEntity classroom = classroomRepo.getByIdWithOwner(classroomId);
        if (classroom == null || classroom.getOwner() == null || !classroom.getOwner().getId().equals(ownerTeacherId)) {
            throw new RuntimeException("Only the Classroom Owner Teacher can mark students as completed and award certificates!");
        }
        if (memberIds == null || memberIds.isEmpty()) {
            return;
        }

        List<AssignmentEntity> assignments = assignmentRepo.getAssignmentsByClassroom(classroomId);
        Map<String, AssignmentSubmissionEntity> subByAsgAndStudent = new HashMap<>();
        for (AssignmentSubmissionEntity s : assignmentRepo.getSubmissionsByClassroom(classroomId)) {
            if (s.getAssignment() != null && s.getStudent() != null) {
                subByAsgAndStudent.put(s.getAssignment().getId() + ":" + s.getStudent().getId(), s);
            }
        }
        Map<String, ClassroomMemberEntity> membersById = new HashMap<>();
        for (ClassroomMemberEntity m : classroomRepo.getMembersByClassroom(classroomId)) {
            membersById.put(m.getId(), m);
        }

        for (String mid : memberIds) {
            if (mid == null || mid.trim().isEmpty()) {
                continue;
            }
            ClassroomMemberEntity target = membersById.get(mid.trim());
            if (target == null || target.getRole() != ClassroomRole.STUDENT) {
                continue;
            }
            if (Boolean.TRUE.equals(target.getCompleted())) {
                continue;
            }
            long submitted = 0L;
            long earned = 0L;
            int totalAsg = 0;
            long totalPossibleMark = 0L;
            if (assignments != null) {
                for (AssignmentEntity a : assignments) {
                    if (!isAsgVisibleTo(a, target.getUser().getId())) {
                        continue;
                    }
                    totalAsg++;
                    totalPossibleMark += (a.getMaxScore() != null ? a.getMaxScore() : 100);
                    AssignmentSubmissionEntity sub = subByAsgAndStudent.get(a.getId() + ":" + target.getUser().getId());
                    if (sub != null) {
                        submitted++;
                        if (sub.getScore() != null) {
                            earned += sub.getScore();
                        }
                    }
                }
            }
            if (submitted < totalAsg) {
                throw new RuntimeException("Student " + target.getUser().getUserName()
                        + " has only submitted " + submitted + " of " + totalAsg + " assignment(s). All assignments must be submitted before completion!");
            }

            String levelStr = classroom.getLevel() != null ? classroom.getLevel() : "BEGINNER";
            String badgeTitle = classroom.getClassName() + " \u2022 " + levelStr + " \u2022 " + earned + "/" + totalPossibleMark + " pts";
            target.setCompleted(true);
            target.setCompletedAt(LocalDateTime.now());
            if (target.getCertificateCode() == null || target.getCertificateCode().isEmpty()) {
                target.setCertificateCode("GC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            }
            target.setBadgeTitle(badgeTitle);
            target.setEarnedMark(earned);
            target.setTotalMark(totalPossibleMark);
            if (target.getUser() != null) {
                supportService.createNotification(
                        target.getUser().getId(),
                        "CERTIFICATE",
                        "Course Completed: " + classroom.getClassName(),
                        "Congratulations! You earned a badge & certificate (" + earned + "/" + totalPossibleMark + " pts). You can now rate this classroom!",
                        "/classrooms/" + classroomId + "/student");
            }
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomMemberModel> getCompletedCertificatesByUser(String userId) {
        return ClassroomMapper.toClassroomMemberModelList(classroomRepo.getCompletedMembershipsByUser(userId));
    }

    @Transactional(readOnly = true)
    @Override
    public ClassroomMemberModel getCertificateByCode(String certificateCode) {
        if (certificateCode == null || certificateCode.trim().isEmpty()) {
            return null;
        }
        return ClassroomMapper.toClassroomMemberModel(classroomRepo.getMemberByCertificateCode(certificateCode));
    }

    @Transactional
    @Override
    public void toggleCertificateVisibility(String memberId, String userId, boolean isPublic) {
        ClassroomMemberEntity member = classroomRepo.getMemberById(memberId);
        if (member == null || member.getUser() == null || !member.getUser().getId().equals(userId)) {
            throw new RuntimeException("You can only change visibility of your own certificates!");
        }
        member.setCertificatePublic(isPublic);
    }

    @Transactional
    @Override
    public void submitClassroomReview(String classroomId, String studentId, Integer rating, String feedback) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new RuntimeException("Please select a star rating between 1 and 5.");
        }
        ClassroomMemberEntity member = classroomRepo.getMember(classroomId, studentId);
        if (member == null || member.getRole() != ClassroomRole.STUDENT || !Boolean.TRUE.equals(member.getCompleted())) {
            throw new RuntimeException("Only students who have completed this course can rate and review this classroom.");
        }
        member.setRating(rating);
        member.setReviewFeedback(feedback != null && !feedback.trim().isEmpty() ? feedback.trim() : null);
        member.setReviewedAt(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    @Override
    public List<ClassroomMemberModel> getClassroomReviews(String classroomId) {
        return ClassroomMapper.toClassroomMemberModelList(classroomRepo.getReviewsByClassroom(classroomId));
    }

    @Transactional
    @Override
    public void updateClassroomDetails(String classroomId, String userId, String className, String description, String category, String visibility, String pricingType, Long tuitionFee, String coverPhoto, boolean removeCoverPhoto, Boolean requirementEnabled, String requirementDescription, Boolean enrollLimitEnabled, Integer maxStudents, Boolean enrollDurationEnabled, LocalDateTime enrollDeadline) {
        ClassroomEntity classroom = classroomRepo.getByIdWithOwner(classroomId);
        verifyClassroomOwner(classroom, userId, "Only the classroom owner can update classroom settings!");
        if (className != null && !className.trim().isEmpty()) {
            classroom.setClassName(className.trim());
        }
        classroom.setDescription(description != null ? description.trim() : "");
        if (category != null && !category.trim().isEmpty()) {
            classroom.setCategory(category.trim());
        }
        if (visibility != null && !visibility.trim().isEmpty()) {
            classroom.setVisibility(visibility.trim().toUpperCase());
        }
        long fee = (tuitionFee != null && tuitionFee > 0) ? tuitionFee : 0L;
        boolean isPaid = "PAID".equalsIgnoreCase(pricingType) && fee > 0;
        classroom.setPricingType(isPaid ? "PAID" : "FREE");
        classroom.setTuitionFee(isPaid ? fee : 0L);
        classroom.setCurrency("MMK");
        if (removeCoverPhoto) {
            classroom.setCoverPhoto(null);
        } else if (coverPhoto != null && !coverPhoto.trim().isEmpty()) {
            classroom.setCoverPhoto(coverPhoto.trim());
        }
        boolean reqOn = Boolean.TRUE.equals(requirementEnabled)
                && requirementDescription != null
                && !requirementDescription.trim().isEmpty();
        classroom.setRequirementEnabled(reqOn);
        classroom.setRequirementDescription(reqOn ? requirementDescription.trim() : null);

        boolean limitOn = Boolean.TRUE.equals(enrollLimitEnabled) && maxStudents != null && maxStudents > 0;
        classroom.setEnrollLimitEnabled(limitOn);
        classroom.setMaxStudents(limitOn ? maxStudents : null);

        boolean durationOn = Boolean.TRUE.equals(enrollDurationEnabled) && enrollDeadline != null;
        classroom.setEnrollDurationEnabled(durationOn);
        classroom.setEnrollDeadline(durationOn ? enrollDeadline : null);

        classroomRepo.updateClassroom(classroom);
    }

    @Transactional
    @Override
    public void leaveClassroom(String classroomId, String userId) {
        ClassroomMemberEntity member = classroomRepo.getMember(classroomId, userId);
        if (member == null) {
            throw new RuntimeException("You are not a member of this classroom.");
        }
        if (member.getClassroom() != null && member.getClassroom().getOwner() != null
                && member.getClassroom().getOwner().getId().equals(userId)) {
            throw new RuntimeException("Classroom Owner cannot leave their own classroom.");
        }
        classroomRepo.deleteMember(member);
    }

}