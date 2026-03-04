package udpm.hn.server.core.admin.classSubject.sevrice;

import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.classSubject.model.request.ClassSubjectRequest;
import udpm.hn.server.core.admin.classSubject.model.request.CreateUpdateClassSubjectRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface ClassSubjectService {

    ResponseObject<?> getAllClassSubject(ClassSubjectRequest request);

    ResponseObject<?> createClassSubject(CreateUpdateClassSubjectRequest request);

    @Transactional
    ResponseObject<?> updateClassSubject(String classSubjectId, CreateUpdateClassSubjectRequest request);

    ResponseObject<?> getClassSubjectById(String classSubjectId);

    ResponseObject<?> getLogsImportClassSubject(int page, int size);

    ResponseObject<?> delete(String id);

    ResponseObject<?> getDetailWithStudents(String id);
}
