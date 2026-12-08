package co.model.shared.gateways;

import co.model.shared.FileCategory;
import co.model.shared.FileResource;

import java.util.Optional;

public interface FileResourceRepository {

    String upload(FileResource file, FileCategory category);

    Optional<FileResource> download(String fileLocation, FileCategory category);

    void delete(String fileLocation, FileCategory category);
}
