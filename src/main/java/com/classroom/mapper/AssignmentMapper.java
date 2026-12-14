package com.classroom.mapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.classroom.entity.AssignmentEntity;
import com.classroom.entity.AssignmentMaterialEntity;
import com.classroom.entity.AssignmentSubmissionEntity;
import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.ClassroomMaterialEntity;
import com.classroom.entity.ClassworkItemEntity;
import com.classroom.entity.ClassworkResponseEntity;
import com.classroom.entity.UserEntity;
import com.classroom.model.AssignmentMaterialModel;
import com.classroom.model.AssignmentModel;
import com.classroom.model.AssignmentSubmissionModel;
import com.classroom.model.ClassroomMaterialModel;
import com.classroom.model.ClassworkItemModel;
import com.classroom.model.ClassworkResponseModel;

public class AssignmentMapper {

    public static AssignmentModel toAssignmentModel(AssignmentEntity entity) {
        if (entity == null) {
            return null;
        }
        AssignmentModel model = new AssignmentModel();
        model.setId(entity.getId());
        if (entity.getClassroom() != null) {
            model.setClassroomId(entity.getClassroom().getId());
            model.setClassroomName(entity.getClassroom().getClassName());
        }
        if (entity.getCreatedBy() != null) {
            model.setCreatedBy(entity.getCreatedBy().getUserName());
            model.setCreatedById(entity.getCreatedBy().getId());
            model.setCreatedByName(entity.getCreatedBy().getUserName());
        }
        model.setTitle(entity.getTitle());
        model.setDescription(entity.getDescription());
        model.setDueDate(entity.getDueDate());
        if (entity.getDueDate() != null) {
            model.setDueDateIso(entity.getDueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        }
        model.setMaxScore(entity.getMaxScore());
        model.setArchived(Boolean.TRUE.equals(entity.getArchived()));
        model.setAllowLateSubmission(entity.getAllowLateSubmission() == null || Boolean.TRUE.equals(entity.getAllowLateSubmission()));
        model.setDuePassed(entity.getDueDate() != null && java.time.LocalDateTime.now().isAfter(entity.getDueDate()));
        if (entity.getAssignedStudentIds() != null && !entity.getAssignedStudentIds().trim().isEmpty()) {
            model.setSpecificStudentsOnly(true);
            for (String sid : entity.getAssignedStudentIds().split(",")) {
                if (!sid.trim().isEmpty()) {
                    model.getAssignedStudentIds().add(sid.trim());
                }
            }
        } else {
            model.setSpecificStudentsOnly(false);
        }
        model.setCreatedAt(entity.getCreatedAt());
        model.setUpdatedAt(entity.getUpdatedAt());
        
        if (entity.getMaterials() != null) {
            for (AssignmentMaterialEntity mat : entity.getMaterials()) {
                model.getMaterials().add(toAssignmentMaterialModel(mat));
            }
        }
        
        return model;
    }

    public static List<AssignmentModel> toAssignmentModelList(List<AssignmentEntity> entities) {
        List<AssignmentModel> models = new ArrayList<>();
        if (entities != null) {
            for (AssignmentEntity entity : entities) {
                models.add(toAssignmentModel(entity));
            }
        }
        return models;
    }

    public static AssignmentEntity toAssignmentEntity(
            String title,
            String description,
            Integer maxScore,
            LocalDateTime dueDate,
            ClassroomEntity classroom,
            UserEntity creator) {

        AssignmentEntity entity = new AssignmentEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setClassroom(classroom);
        entity.setCreatedBy(creator);
        entity.setTitle(title);
        entity.setDescription(description);
        entity.setMaxScore(maxScore != null ? maxScore : 100);
        entity.setDueDate(dueDate);
        return entity;
    }

    public static AssignmentSubmissionModel toSubmissionModel(AssignmentSubmissionEntity entity) {
        if (entity == null) {
            return null;
        }
        AssignmentSubmissionModel model = new AssignmentSubmissionModel();
        model.setId(entity.getId());
        if (entity.getAssignment() != null) {
            model.setAssignmentId(entity.getAssignment().getId());
            model.setAssignmentTitle(entity.getAssignment().getTitle());
            model.setMaxScore(entity.getAssignment().getMaxScore());
            if (entity.getAssignment().getClassroom() != null) {
                model.setClassroomId(entity.getAssignment().getClassroom().getId());
                model.setClassroomName(entity.getAssignment().getClassroom().getClassName());
            }
        }
        if (entity.getStudent() != null) {
            model.setStudentId(entity.getStudent().getId());
            model.setStudentName(entity.getStudent().getUserName());
            model.setStudentProfilePhoto(entity.getStudent().getProfilePhoto());
        }
        model.setSubmissionText(entity.getSubmissionText());
        model.setFileName(entity.getFileName());
        model.setFileUrl(entity.getFileUrl());
        model.setStatus(entity.getStatus());
        model.setScore(entity.getScore());
        model.setFeedback(entity.getFeedback());
        if (entity.getGradedBy() != null) {
            model.setGradedById(entity.getGradedBy().getId());
            model.setGradedByName(entity.getGradedBy().getUserName());
        }
        model.setGradedAt(entity.getGradedAt());
        model.setSubmittedAt(entity.getSubmittedAt());
        return model;
    }

    public static List<AssignmentSubmissionModel> toSubmissionModelList(List<AssignmentSubmissionEntity> entities) {
        List<AssignmentSubmissionModel> models = new ArrayList<>();
        if (entities != null) {
            for (AssignmentSubmissionEntity entity : entities) {
                models.add(toSubmissionModel(entity));
            }
        }
        return models;
    }
    
    public static AssignmentMaterialModel toAssignmentMaterialModel(AssignmentMaterialEntity entity) {
        if (entity == null) {
            return null;
        }
        AssignmentMaterialModel model = new AssignmentMaterialModel();
        model.setId(entity.getId());
        model.setFileName(entity.getFileName()); 
        model.setFileUrl(entity.getFileUrl());
        model.setFileType(entity.getFileType());
        model.setUploadedAt(entity.getUploadedAt());
        return model;
    }

    public static AssignmentMaterialEntity toAssignmentMaterialEntity(
            AssignmentEntity assignment,
            String fileName,
            String fileUrl,
            String fileType) {

        AssignmentMaterialEntity mat = new AssignmentMaterialEntity();
        mat.setId(UUID.randomUUID().toString());
        mat.setAssignment(assignment);
        mat.setFileName(fileName);
        mat.setFileUrl(fileUrl);
        mat.setFileType(fileType);
        return mat;
    }

    public static ClassroomMaterialModel toClassroomMaterialModel(ClassroomMaterialEntity entity) {
        if (entity == null) {
            return null;
        }
        ClassroomMaterialModel model = new ClassroomMaterialModel();
        model.setId(entity.getId());
        if (entity.getClassroom() != null) {
            model.setClassroomId(entity.getClassroom().getId());
            model.setClassroomName(entity.getClassroom().getClassName());
        }
        model.setTitle(entity.getTitle());
        model.setDescription(entity.getDescription());
        model.setFileName(entity.getFileName());
        model.setFileUrl(entity.getFileUrl());
        model.setFileType(entity.getFileType());
        if (entity.getAssignedStudentIds() != null && !entity.getAssignedStudentIds().trim().isEmpty()) {
            model.setSpecificStudentsOnly(true);
            for (String sid : entity.getAssignedStudentIds().split(",")) {
                if (!sid.trim().isEmpty()) {
                    model.getAssignedStudentIds().add(sid.trim());
                }
            }
        }
        model.setUploadedAt(entity.getUploadedAt());
        return model;
    }

    public static List<ClassroomMaterialModel> toClassroomMaterialModelList(List<ClassroomMaterialEntity> entities) {
        List<ClassroomMaterialModel> models = new ArrayList<>();
        if (entities != null) {
            for (ClassroomMaterialEntity entity : entities) {
                models.add(toClassroomMaterialModel(entity));
            }
        }
        return models;
    }

    public static ClassroomMaterialEntity toClassroomMaterialEntity(
            ClassroomEntity classroom,
            String title,
            String description,
            String fileName,
            String fileUrl,
            String fileType) {

        ClassroomMaterialEntity mat = new ClassroomMaterialEntity();
        mat.setId(UUID.randomUUID().toString());
        mat.setClassroom(classroom);
        mat.setTitle(title);
        mat.setDescription(description);
        mat.setFileName(fileName);
        mat.setFileUrl(fileUrl);
        mat.setFileType(fileType);
        return mat;
    }

    public static final String OPTIONS_DELIM = "\n|||\n";

    public static List<String> parseOptions(String optionsData) {
        List<String> list = new ArrayList<>();
        if (optionsData != null && !optionsData.isEmpty()) {
            for (String part : optionsData.split("\\n\\|\\|\\|\\n")) {
                if (!part.trim().isEmpty()) {
                    list.add(part.trim());
                }
            }
        }
        return list;
    }

    public static String encodeOptions(List<String> options) {
        List<String> clean = new ArrayList<>();
        if (options != null) {
            for (String o : options) {
                if (o != null && !o.trim().isEmpty()) {
                    clean.add(o.trim());
                }
            }
        }
        return String.join(OPTIONS_DELIM, clean);
    }

    public static ClassworkItemModel toClassworkItemModel(ClassworkItemEntity entity) {
        if (entity == null) {
            return null;
        }
        ClassworkItemModel m = new ClassworkItemModel();
        m.setId(entity.getId());
        if (entity.getClassroom() != null) {
            m.setClassroomId(entity.getClassroom().getId());
            m.setClassroomName(entity.getClassroom().getClassName());
        }
        if (entity.getCreatedBy() != null) {
            m.setCreatedById(entity.getCreatedBy().getId());
            m.setCreatedByName(entity.getCreatedBy().getUserName());
        }
        m.setItemType(entity.getItemType());
        m.setTitle(entity.getTitle());
        m.setDescription(entity.getDescription());
        m.setOptions(parseOptions(entity.getOptionsData()));
        m.setCorrectOptionIndex(entity.getCorrectOptionIndex());
        m.setMaxScore(entity.getMaxScore() != null ? entity.getMaxScore() : 10);
        m.setRevealType(entity.getRevealType() != null ? entity.getRevealType() : "IMMEDIATE");
        m.setAnswerRevealed(Boolean.TRUE.equals(entity.getAnswerRevealed()));
        m.setDueDate(entity.getDueDate());
        boolean duePassed = entity.getDueDate() != null && LocalDateTime.now().isAfter(entity.getDueDate());
        m.setDuePassed(duePassed);
        if (entity.getDueDate() != null) {
            m.setDueDateIso(entity.getDueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        }
        boolean visible = "IMMEDIATE".equalsIgnoreCase(m.getRevealType())
                || ("MANUAL".equalsIgnoreCase(m.getRevealType()) && m.isAnswerRevealed())
                || ("AFTER_DUE".equalsIgnoreCase(m.getRevealType()) && (duePassed || m.isAnswerRevealed()));
        m.setResultsVisibleToStudent(visible);

        if (entity.getAssignedStudentIds() != null && !entity.getAssignedStudentIds().trim().isEmpty()) {
            m.setSpecificStudentsOnly(true);
            for (String sid : entity.getAssignedStudentIds().split(",")) {
                if (!sid.trim().isEmpty()) {
                    m.getAssignedStudentIds().add(sid.trim());
                }
            }
        }
        m.setFileName(entity.getFileName());
        m.setFileUrl(entity.getFileUrl());
        m.setFileType(entity.getFileType());
        m.setCreatedAt(entity.getCreatedAt());
        return m;
    }

    public static ClassworkResponseModel toClassworkResponseModel(ClassworkResponseEntity entity) {
        if (entity == null) {
            return null;
        }
        ClassworkResponseModel m = new ClassworkResponseModel();
        m.setId(entity.getId());
        if (entity.getItem() != null) {
            m.setItemId(entity.getItem().getId());
            m.setItemTitle(entity.getItem().getTitle());
            m.setItemType(entity.getItem().getItemType());
            m.setMaxScore(entity.getItem().getMaxScore() != null ? entity.getItem().getMaxScore() : 10);
            if (entity.getItem().getClassroom() != null) {
                m.setClassroomId(entity.getItem().getClassroom().getId());
                m.setClassroomName(entity.getItem().getClassroom().getClassName());
            }
            List<String> opts = parseOptions(entity.getItem().getOptionsData());
            if (entity.getSelectedOptionIndex() != null
                    && entity.getSelectedOptionIndex() >= 0
                    && entity.getSelectedOptionIndex() < opts.size()) {
                m.setSelectedOptionText(opts.get(entity.getSelectedOptionIndex()));
            }
            if (entity.getSelectedOptionIndex() != null && entity.getItem().getCorrectOptionIndex() != null) {
                m.setCorrect(entity.getSelectedOptionIndex().equals(entity.getItem().getCorrectOptionIndex()));
            }
        }
        if (entity.getStudent() != null) {
            m.setStudentId(entity.getStudent().getId());
            m.setStudentName(entity.getStudent().getUserName());
            m.setStudentProfilePhoto(entity.getStudent().getProfilePhoto());
        }
        m.setSelectedOptionIndex(entity.getSelectedOptionIndex());
        m.setAnswerText(entity.getAnswerText());
        m.setScore(entity.getScore());
        m.setFeedback(entity.getFeedback());
        m.setGraded(Boolean.TRUE.equals(entity.getGraded()));
        if (entity.getGradedBy() != null) {
            m.setGradedByName(entity.getGradedBy().getUserName());
        }
        m.setSubmittedAt(entity.getSubmittedAt());
        m.setGradedAt(entity.getGradedAt());
        return m;
    }

    public static List<ClassworkResponseModel> toClassworkResponseModelList(List<ClassworkResponseEntity> entities) {
        List<ClassworkResponseModel> list = new ArrayList<>();
        if (entities != null) {
            for (ClassworkResponseEntity e : entities) {
                list.add(toClassworkResponseModel(e));
            }
        }
        return list;
    }

}