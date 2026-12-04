package co.filestorage.adapter;

import co.model.shared.FileCategory;
import co.model.shared.FileResource;
import co.model.shared.gateways.FileResourceRepository;
import co.model.user.gateways.UserImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserImageStorageAdapter implements UserImageRepository {

    private final FileResourceRepository fileResourceRepository;

    @Override
    public String upload(FileResource image) {
        return fileResourceRepository.upload(image, FileCategory.USER);
    }

    @Override
    public void delete(String location) {
        fileResourceRepository.delete(location, FileCategory.USER);
    }
}
