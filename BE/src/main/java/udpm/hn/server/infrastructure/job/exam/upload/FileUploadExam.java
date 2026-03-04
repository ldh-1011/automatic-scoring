package udpm.hn.server.infrastructure.job.exam.upload;

import jakarta.transaction.Transactional;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.entity.Assignment;
import udpm.hn.server.entity.ClassSubject;
import udpm.hn.server.entity.ExamPaper;
import udpm.hn.server.entity.Student;

public interface FileUploadExam {
    @Transactional
    Assignment uploadFile(
            MultipartFile file,
            Student student,
            ExamPaper examPaper,
            ClassSubject classSubject
    );
}
