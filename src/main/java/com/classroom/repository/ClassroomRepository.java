package com.classroom.repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.ClassroomMemberEntity;
import com.classroom.model.ClassroomRole;

public interface ClassroomRepository {

    String saveClassroom(ClassroomEntity entity);

    ClassroomEntity getById(String id);

    ClassroomEntity getByIdWithOwner(String id);

    ClassroomEntity getByClassCode(String classCode);

    ClassroomEntity getByInviteHash(String inviteHash);

    List<ClassroomEntity> getAllClassrooms();

    List<ClassroomEntity> getArchivedClassroomsByUser(String userId);

    String updateClassroom(ClassroomEntity entity);

    void deleteClassroom(String id);

    // Membership operations
    String saveMember(ClassroomMemberEntity member);

    ClassroomMemberEntity getMember(String classroomId, String userId);

    ClassroomMemberEntity getMemberById(String memberId);

    List<ClassroomMemberEntity> getMembersByUserAndRole(String userId, ClassroomRole role);

    List<ClassroomMemberEntity> getMembersByClassroom(String classroomId);

    List<ClassroomMemberEntity> getCompletedMembershipsByUser(String userId);

    List<ClassroomMemberEntity> getReviewsByClassroom(String classroomId);

    ClassroomMemberEntity getMemberByCertificateCode(String certificateCode);

    long countStudentsByClassroom(String classroomId);

    Map<String, Long> countStudentsByClassroomIds(Collection<String> classroomIds);

    Map<String, double[]> getReviewStatsByClassroomIds(Collection<String> classroomIds);

    void deleteMember(ClassroomMemberEntity member);

}