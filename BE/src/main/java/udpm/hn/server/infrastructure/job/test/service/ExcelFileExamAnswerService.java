package udpm.hn.server.infrastructure.job.test.service;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public interface ExcelFileExamAnswerService {
    void downloadTemplate(String examCode, HttpServletResponse response) throws IOException;
}
