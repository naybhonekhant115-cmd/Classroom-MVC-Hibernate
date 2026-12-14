package com.classroom.mapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.ClassroomMemberEntity;
import com.classroom.entity.UserEntity;
import com.classroom.model.ClassroomMemberModel;
import com.classroom.model.ClassroomModel;
import com.classroom.model.ClassroomRole;

public class ClassroomMapper {

    public static ClassroomModel toClassroomModel(ClassroomEntity entity, ClassroomRole role) {
        if (entity == null) {
            return null;
        }
        ClassroomModel model = new ClassroomModel();
        model.setId(entity.getId());
        model.setClassName(entity.getClassName());
        model.setDescription(entity.getDescription());
        model.setCategory(entity.getCategory() != null ? entity.getCategory() : "Programming");
        model.setLevel(entity.getLevel() != null ? entity.getLevel() : "BEGINNER");
        model.setVisibility(entity.getVisibility() != null ? entity.getVisibility() : "PUBLIC");
        long fee = (entity.getTuitionFee() != null && entity.getTuitionFee() > 0) ? entity.getTuitionFee() : 0L;
        boolean paid = "PAID".equalsIgnoreCase(entity.getPricingType()) && fee > 0;
        model.setPricingType(paid ? "PAID" : "FREE");
        model.setTuitionFee(paid ? fee : 0L);
        model.setCurrency(entity.getCurrency() != null && !entity.getCurrency().isEmpty() ? entity.getCurrency() : "MMK");
        model.setCoverPhoto(entity.getCoverPhoto());
        model.setRequirementEnabled(Boolean.TRUE.equals(entity.getRequirementEnabled()));
        model.setRequirementDescription(entity.getRequirementDescription());
        boolean limitOn = Boolean.TRUE.equals(entity.getEnrollLimitEnabled()) && entity.getMaxStudents() != null && entity.getMaxStudents() > 0;
        model.setEnrollLimitEnabled(limitOn);
        model.setMaxStudents(limitOn ? entity.getMaxStudents() : null);
        boolean durationOn = Boolean.TRUE.equals(entity.getEnrollDurationEnabled()) && entity.getEnrollDeadline() != null;
        model.setEnrollDurationEnabled(durationOn);
        model.setEnrollDeadline(durationOn ? entity.getEnrollDeadline() : null);
        if (durationOn) {
            model.setEnrollDeadlineIso(entity.getEnrollDeadline().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
            model.setEnrollmentClosed(LocalDateTime.now().isAfter(entity.getEnrollDeadline()));
        } else {
            model.setEnrollDeadlineIso(null);
            model.setEnrollmentClosed(false);
        }
        model.setClassCode(entity.getClassCode());
        model.setInviteHash(entity.getInviteHash());
        if (entity.getOwner() != null) {
            model.setOwnerId(entity.getOwner().getId());
            model.setOwnerName(entity.getOwner().getUserName());
            model.setOwnerProfilePhoto(entity.getOwner().getProfilePhoto());
            model.setOwnerBio(entity.getOwner().getBio());
            model.setOwnerBanned(Boolean.TRUE.equals(entity.getOwner().getBanned()));
        }
        model.setRole(role);
        model.setArchived(Boolean.TRUE.equals(entity.getArchived()));
        model.setBanned(Boolean.TRUE.equals(entity.getBanned()));
        model.setBanReason(entity.getBanReason());
        model.setBanMessage(entity.getBanMessage());
        model.setCreatedAt(entity.getCreatedAt());
        model.setUpdatedAt(entity.getUpdatedAt());
        return model;
    }

    public static List<ClassroomModel> fromMemberEntityList(List<ClassroomMemberEntity> members) {
        List<ClassroomModel> models = new ArrayList<>();
        if (members != null) {
            for (ClassroomMemberEntity member : members) {
                models.add(toClassroomModel(member.getClassroom(), member.getRole()));
            }
        }
        return models;
    }

    public static ClassroomEntity toClassroomEntity(ClassroomModel model, UserEntity owner, String generatedCode) {
        ClassroomEntity entity = new ClassroomEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setClassName(model.getClassName());
        entity.setDescription(model.getDescription());
        entity.setCategory(model.getCategory() != null && !model.getCategory().isEmpty() ? model.getCategory() : "Programming");
        entity.setLevel(model.getLevel() != null && !model.getLevel().isEmpty() ? model.getLevel() : "BEGINNER");
        entity.setVisibility(model.getVisibility() != null && !model.getVisibility().isEmpty() ? model.getVisibility() : "PUBLIC");
        long fee = (model.getTuitionFee() != null && model.getTuitionFee() > 0) ? model.getTuitionFee() : 0L;
        boolean paid = "PAID".equalsIgnoreCase(model.getPricingType()) && fee > 0;
        entity.setPricingType(paid ? "PAID" : "FREE");
        entity.setTuitionFee(paid ? fee : 0L);
        entity.setCurrency("MMK");
        entity.setCoverPhoto(model.getCoverPhoto());
        boolean reqOn = Boolean.TRUE.equals(model.getRequirementEnabled())
                && model.getRequirementDescription() != null
                && !model.getRequirementDescription().trim().isEmpty();
        entity.setRequirementEnabled(reqOn);
        entity.setRequirementDescription(reqOn ? model.getRequirementDescription().trim() : null);
        boolean limitOn = Boolean.TRUE.equals(model.getEnrollLimitEnabled())
                && model.getMaxStudents() != null && model.getMaxStudents() > 0;
        entity.setEnrollLimitEnabled(limitOn);
        entity.setMaxStudents(limitOn ? model.getMaxStudents() : null);
        boolean durationOn = Boolean.TRUE.equals(model.getEnrollDurationEnabled())
                && model.getEnrollDeadline() != null;
        entity.setEnrollDurationEnabled(durationOn);
        entity.setEnrollDeadline(durationOn ? model.getEnrollDeadline() : null);
        entity.setClassCode(generatedCode);
        entity.setOwner(owner);
        entity.setArchived(false);
        return entity;
    }

    public static ClassroomMemberModel toClassroomMemberModel(ClassroomMemberEntity entity) {
        if (entity == null) {
            return null;
        }
        ClassroomMemberModel model = new ClassroomMemberModel();
        model.setId(entity.getId());
        if (entity.getClassroom() != null) {
            model.setClassroomId(entity.getClassroom().getId());
            model.setClassroomName(entity.getClassroom().getClassName());
            model.setClassroomCategory(entity.getClassroom().getCategory());
            model.setClassroomLevel(entity.getClassroom().getLevel());
            if (entity.getClassroom().getOwner() != null) {
                model.setOwnerName(entity.getClassroom().getOwner().getUserName());
            }
        }
        if (entity.getUser() != null) {
            model.setUserId(entity.getUser().getId());
            model.setUserName(entity.getUser().getUserName());
            model.setEmail(entity.getUser().getEmail());
            model.setProfilePhoto(entity.getUser().getProfilePhoto());
        }
        model.setRole(entity.getRole());
        model.setJoinedAt(entity.getJoinedAt());
        model.setCompleted(Boolean.TRUE.equals(entity.getCompleted()));
        model.setCompletedAt(entity.getCompletedAt());
        model.setCertificateCode(entity.getCertificateCode());
        model.setBadgeTitle(entity.getBadgeTitle());
        model.setEarnedMark(entity.getEarnedMark() != null ? entity.getEarnedMark() : 0L);
        model.setTotalMark(entity.getTotalMark() != null ? entity.getTotalMark() : 0L);
        model.setCertificatePublic(entity.getCertificatePublic() == null || Boolean.TRUE.equals(entity.getCertificatePublic()));
        model.setRating(entity.getRating());
        model.setReviewFeedback(entity.getReviewFeedback());
        model.setReviewedAt(entity.getReviewedAt());
        return model;
    }

    public static List<ClassroomMemberModel> toClassroomMemberModelList(List<ClassroomMemberEntity> entities) {
        List<ClassroomMemberModel> models = new ArrayList<>();
        if (entities != null) {
            for (ClassroomMemberEntity entity : entities) {
                models.add(toClassroomMemberModel(entity));
            }
        }
        return models;
    }

}