package udpm.hn.server.infrastructure.job.classSubject.commonio;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import udpm.hn.server.entity.ClassSubject;
import udpm.hn.server.infrastructure.job.classSubject.repository.ConfigClassSubjectRepository;

import java.util.List;

@Slf4j
@Component
public class ClassSubjectWriter implements ItemWriter<ClassSubject> {

    @Setter(onMethod_ = {@Autowired})
    private ConfigClassSubjectRepository configClassSubjectRepository;

    @Override
    public void write(Chunk<? extends ClassSubject> chunk) {
        List<? extends ClassSubject> items = chunk.getItems();
        if (items == null || items.isEmpty()) {
            log.warn("⚠️ Không có bản ghi nào để ghi.");
            return;
        }

        for (ClassSubject classSubject : items) {
            try {
                ClassSubject saved = configClassSubjectRepository.save(classSubject);
                log.info("✅ Đã lưu lớp môn: {}", saved.getClassSubjectCode());
            } catch (Exception e) {
                log.error("❌ Lỗi khi lưu lớp môn [{}]: {}", classSubject.getClassSubjectCode(), e.getMessage(), e);
            }
        }
    }
}
