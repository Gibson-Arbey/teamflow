package co.model.shared.gateways;

import co.model.shared.FileCategory;
import co.model.shared.FileResource;

public interface FileResourceRepository {

    String upload(FileResource file, FileCategory category);

    void delete(String fileLocation, FileCategory category);
}
