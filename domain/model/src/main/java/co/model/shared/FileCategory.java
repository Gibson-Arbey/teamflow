package co.model.shared;

public enum FileCategory {
    USER("users");

    private final String storageKey;

    FileCategory(String storageKey) {
        this.storageKey = storageKey;
    }

    public String getStorageKey() {
        return storageKey;
    }
}
