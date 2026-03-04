package udpm.hn.server.infrastructure.job.test.service.impl;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import udpm.hn.server.infrastructure.job.test.service.ExcelFileExamAnswerService;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class ExcelFileExamAnswerServiceImpl implements ExcelFileExamAnswerService {

    @Override
    public void downloadTemplate(String examCode, HttpServletResponse response) throws IOException {
        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Template");

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Font font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);

        Row header = sheet.createRow(0);

        Cell cell0 = header.createCell(0);
        cell0.setCellValue("Câu");
        cell0.setCellStyle(headerStyle);

        Cell cell1 = header.createCell(1);
        cell1.setCellValue("Đáp án");
        cell1.setCellStyle(headerStyle);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = String.format("template-dapan-%s.xlsx", examCode);
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        ServletOutputStream out = response.getOutputStream();
        workbook.write(out);
        out.flush();
        out.close();
        workbook.close();
    }

}
