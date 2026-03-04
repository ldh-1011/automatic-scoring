package udpm.hn.server.infrastructure.job.classSubject.upload;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.IOException;
import java.io.InputStream;

public interface FileUploadService {

    void save(InputStream file) throws IOException, InvalidFormatException;
}
