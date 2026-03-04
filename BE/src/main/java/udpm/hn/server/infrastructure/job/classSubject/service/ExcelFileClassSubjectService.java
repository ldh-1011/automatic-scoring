package udpm.hn.server.infrastructure.job.classSubject.service;

import udpm.hn.server.core.common.base.ResponseObject;

import java.io.ByteArrayInputStream;

public interface ExcelFileClassSubjectService {
    ResponseObject<ByteArrayInputStream> downloadTemplate();
}
