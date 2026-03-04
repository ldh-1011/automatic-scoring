package udpm.hn.server.core.manage.teacherclass.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.manage.teacherclass.model.response.*;

import udpm.hn.server.core.manage.teacherclass.repository.MAClassExtendRepository;
import udpm.hn.server.core.manage.teacherclass.service.ClassService;
import udpm.hn.server.infrastructure.constant.EntityStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClassServiceImpl implements ClassService {

    private final MAClassExtendRepository classSubjectRepository;

    @Override
    public Page<ClassListResponse> findAllClassSubjects(
            Long facilityId,
            EntityStatus status,
            String classSubjectCode,
            String subjectName,
            String blockId,
            Pageable pageable) {
        return classSubjectRepository.findClassSubjects(
                facilityId,
                status,
                classSubjectCode,
                subjectName,
                blockId,
                pageable);
    }

    @Override
    public ClassListResponse findClassSubjectById(String id) throws Exception {
        return classSubjectRepository.findClassSubjectById(id)
                .orElseThrow(() -> new Exception("Class subject not found with id: " + id));
    }

    @Override
    public ClassDetailResponse findClassSubjectDetailWithStudents(String id) throws Exception {
        // Get class subject info
        ClassListResponse classSubject = classSubjectRepository.findClassSubjectById(id)
                .orElseThrow(() -> new Exception("Class subject not found with id: " + id));

        // Get all students with enrollment status
        List<Object[]> studentResults = classSubjectRepository
                .findAllStudentsWithEnrollmentStatus(classSubject.getClassSubjectId());

        List<StudentInfo> enrolledStudents = new ArrayList<>();
        List<StudentInfo> nonEnrolledStudents = new ArrayList<>();

        for (Object[] result : studentResults) {
            String studentId = (String) result[0];
            String studentCode = (String) result[1];
            String studentName = (String) result[2];
            boolean isEnrolled = (boolean) result[3];

            // Get assignments for this student
            List<Object[]> assignmentResults = classSubjectRepository
                    .findAssignmentsWithStatus(classSubject.getClassSubjectId(), studentId);

            List<AssignmentInfo> assignments = new ArrayList<>();
            for (Object[] assignmentResult : assignmentResults) {
                String assignmentId = (String) assignmentResult[0];
                String assignmentName = (String) assignmentResult[1];
                String status = (String) assignmentResult[2];
                String submittedDateString = null;
                if (assignmentResult[3] != null) {
                    // Handle LocalDateTime from the query result
                    Object submittedDateObj = assignmentResult[3];
                    if (submittedDateObj instanceof java.time.LocalDateTime) {
                        java.time.LocalDateTime submittedDate = (java.time.LocalDateTime) submittedDateObj;
                        submittedDateString = submittedDate.toString();
                    }
                }

                AssignmentInfo assignment = new AssignmentInfo(
                        assignmentId,
                        assignmentName,
                        status,
                        submittedDateString);
                assignments.add(assignment);
            }

            StudentInfo studentInfo = new StudentInfo(
                    studentId,
                    studentCode,
                    studentName,
                    assignments,
                    isEnrolled);

            if (isEnrolled) {
                enrolledStudents.add(studentInfo);
            } else {
                nonEnrolledStudents.add(studentInfo);
            }
        }

        return new ClassDetailResponse(
                classSubject.getClassSubjectId(),
                classSubject.getClassSubjectCode(),
                classSubject.getSubjectName(),
                classSubject.getStudy(),
                classSubject.getBlockSemesterName(),
                classSubject.getFacilityName(),
                classSubject.getStatus(),
                enrolledStudents,
                nonEnrolledStudents);
    }

    @Override
    public List<BlockListResponse> getAllBlocks() {
        return List.of();
    }
}
