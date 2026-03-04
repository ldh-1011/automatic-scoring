package udpm.hn.server.infrastructure.job.exam.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import udpm.hn.server.infrastructure.job.exam.repository.ConfigExamAnswersRepository;
import udpm.hn.server.infrastructure.job.exam.service.FileDownloadExamService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FileDownloadExamServiceImpl implements FileDownloadExamService {
    private final ConfigExamAnswersRepository examAnswersRepository;

    @Override
    public String exportExamQuestions(String examId) {
        List<Integer> questionNumbers = examAnswersRepository.findAllQuestionNumbers(examId);

        return questionNumbers.stream()
                .sorted()
                .map(num -> "Câu " + num + " :")
                .collect(Collectors.joining("\n"));
    }
}
