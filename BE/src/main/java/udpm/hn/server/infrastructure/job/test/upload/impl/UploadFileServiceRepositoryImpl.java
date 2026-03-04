package udpm.hn.server.infrastructure.job.test.upload.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.entity.ExamAnswers;
import udpm.hn.server.entity.ExamPaper;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.job.test.repository.ExcelExamAnswersRepository;
import udpm.hn.server.infrastructure.job.test.upload.UploadFileExamAnswerService;
import udpm.hn.server.repository.ExamPaperRepository;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class UploadFileServiceRepositoryImpl implements UploadFileExamAnswerService {

    private final ExcelExamAnswersRepository examAnswerRepository;

    private final ExamPaperRepository examPaperRepository;

    @Override
    @Transactional
    public void uploadAnswers(MultipartFile file, String examId) throws IOException {
        ExamPaper examPaper = examPaperRepository.findById(examId)
                .orElseThrow(() -> new IllegalArgumentException("Exam không tồn tại: " + examId));

        // ⚡ Xoá đáp án cũ
        examAnswerRepository.deleteByExamPaper_Id(examId);
        examAnswerRepository.flush();
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            List<ExamAnswers> answers = new ArrayList<>();
            int totalQuestions = sheet.getLastRowNum();

            // ✅ Validate: File phải có ít nhất 1 dòng dữ liệu (ngoài header)
            if (totalQuestions <= 0) {
                throw new IllegalArgumentException("File không có dữ liệu. Vui lòng thêm ít nhất 1 câu hỏi và đáp án.");
            }

            float pointPerQuestion = 10f / totalQuestions;

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null)
                    continue;

                String numberSentence = getCellValue(row.getCell(0));
                String correctAnswer = getCellValue(row.getCell(1));

                // ✅ Validate: Không cho phép trường Câu hoặc Đáp án bị trống
                if (numberSentence == null || numberSentence.isBlank()) {
                    throw new IllegalArgumentException(
                            String.format("Dòng %d: Trường 'Câu' không được để trống", i + 1));
                }
                if (correctAnswer == null || correctAnswer.isBlank()) {
                    throw new IllegalArgumentException(
                            String.format("Dòng %d: Trường 'Đáp án' không được để trống", i + 1));
                }

                ExamAnswers examAnswer = new ExamAnswers();
                examAnswer.setNumberSentence(numberSentence.trim().toLowerCase());
                examAnswer.setCorrectAnswer(correctAnswer.trim().toLowerCase());
                examAnswer.setExamPaper(examPaper);
                examAnswer.setSentencePoint(pointPerQuestion);
                examAnswer.setStatus(EntityStatus.ACTIVE);

                answers.add(examAnswer);
            }

            // ✅ Validate: Đảm bảo có ít nhất 1 đáp án hợp lệ được thêm vào
            if (answers.isEmpty()) {
                throw new IllegalArgumentException(
                        "File không chứa dữ liệu hợp lệ. Vui lòng kiểm tra lại nội dung file.");
            }

            examAnswerRepository.saveAll(answers);
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null)
            return null;

        return switch (cell.getCellTypeEnum()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> null;
        };
    }
}
