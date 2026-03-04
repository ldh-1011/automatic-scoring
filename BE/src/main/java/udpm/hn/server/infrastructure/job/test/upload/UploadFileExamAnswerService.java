package udpm.hn.server.infrastructure.job.test.upload;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface UploadFileExamAnswerService {
    void uploadAnswers(MultipartFile file, String examId) throws IOException;
}
