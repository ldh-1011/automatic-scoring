package udpm.hn.server.infrastructure.job.exam.upload.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.entity.*;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.job.exam.repository.ConfigAssignmentDetailsRepository;
import udpm.hn.server.infrastructure.job.exam.repository.ConfigAssignmentRepository;
import udpm.hn.server.infrastructure.job.exam.repository.ConfigExamAnswersRepository;
import udpm.hn.server.infrastructure.job.exam.repository.ConfigSubmissionHistoryRepository;
import udpm.hn.server.infrastructure.job.exam.upload.FileUploadExam;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FileUploadExamImpl implements FileUploadExam {

    private final ConfigAssignmentRepository configAssignmentRepository;
    private final ConfigAssignmentDetailsRepository configAssignmentDetailsRepository;
    private final ConfigExamAnswersRepository configExamAnswersRepository;
    private final ConfigSubmissionHistoryRepository configSubmissionHistoryRepository;

    @Override
    @Transactional
    public Assignment uploadFile(
            MultipartFile file,
            Student student,
            ExamPaper examPaper,
            ClassSubject classSubject
    ) {
        try {
            AtomicBoolean isNew = new AtomicBoolean(false);

            Assignment assignment = configAssignmentRepository
                    .findByStudentIdAndExamPaperIdAndClassSubjectId(
                            student.getId(),
                            examPaper.getId(),
                            classSubject.getId()
                    )
                    .orElseGet(() -> {
                        Assignment newAssignment = new Assignment();
                        newAssignment.setStudent(student);
                        newAssignment.setExamPaper(examPaper);
                        newAssignment.setClassSubject(classSubject);
                        isNew.set(true);
                        return newAssignment;
                    });

            assignment.setFileUrl(file.getOriginalFilename());
            assignment.setSubmittedAt(LocalDateTime.now());

            // Nếu đã có thì xóa chi tiết cũ
            if (!isNew.get() && assignment.getId() != null) {
                configAssignmentDetailsRepository.deleteAllByAssignmentId(assignment.getId());
            }

            // Lấy đáp án đúng
            List<ExamAnswers> answers = configExamAnswersRepository.findAllByExamPaperId(examPaper.getId());
            Map<Integer, ExamAnswers> correctAnswers = answers.stream()
                    .collect(Collectors.toMap(
                            a -> Integer.parseInt(a.getNumberSentence()),
                            a -> a,
                            (a1, a2) -> a1
                    ));

            float totalScore = 0f;

            // Đọc file TXT
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;

                    String[] parts = line.split(":", 2);
                    if (parts.length >= 2) {
                        int questionNumber = Integer.parseInt(parts[0].replaceAll("\\D+", ""));
                        String studentAnswer = parts[1].trim().toUpperCase();

                        ExamAnswers correct = correctAnswers.get(questionNumber);
                        String correctAnswer = (correct != null)
                                ? correct.getCorrectAnswer().trim().toUpperCase()
                                : "";

                        float sentencePoint = 0f;
                        if (correct != null && studentAnswer.equals(correctAnswer)) {
                            sentencePoint = correct.getSentencePoint();
                        }

                        // Lưu chi tiết
                        AssignmentDetails detail = new AssignmentDetails();
                        detail.setAssignment(assignment);
                        detail.setSentenceNo(String.valueOf(questionNumber));
                        detail.setStudentAnswers(studentAnswer);
                        detail.setCorrectAnswer(correctAnswer);
                        detail.setSentencePoint(sentencePoint);
                        configAssignmentDetailsRepository.save(detail);

                        totalScore += sentencePoint;
                    }
                }
            }

            assignment.setScore(totalScore);
            assignment.setStatus(totalScore < 5 ? EntityStatus.INACTIVE : EntityStatus.ACTIVE);

            configAssignmentRepository.save(assignment);

            // Lịch sử nộp
            SubmissionHistory history = new SubmissionHistory();
            history.setFileName(file.getOriginalFilename());
            history.setLinkFile(assignment.getFileUrl());
            history.setImpactType(isNew.get() ? "SUBMIT" : "UPDATE_SUBMIT");
            history.setExamPaper(examPaper);
            configSubmissionHistoryRepository.save(history);

            return assignment;

        } catch (Exception e) {
            throw new RuntimeException("Upload file và chấm điểm thất bại", e);
        }
    }
}
