package co.filestorage.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;
import java.util.Map;

@ConfigurationProperties(prefix = "app.storage")
public record FileStorageProperties(Map<String, Path> paths) {
}
