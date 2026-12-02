package co.model.shared.gateways;

import co.model.shared.FileResource;

public interface FileResourceRepository {

    String upload(FileResource file);

    void delete(String fileLocation);
}
