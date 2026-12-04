package co.model.user.gateways;

import co.model.shared.FileResource;

public interface UserImageRepository {

    String upload(FileResource image);

    void delete(String location);
}
