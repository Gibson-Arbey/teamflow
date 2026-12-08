package co.model.user.gateways;

import co.model.shared.FileResource;

import java.util.Optional;

public interface UserImageRepository {

    String upload(FileResource image);

    Optional<FileResource> download(String location);

    void delete(String location);
}
