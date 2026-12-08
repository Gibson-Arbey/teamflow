package co.api.shared.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.converter.HttpMessageNotReadableException;

public final class JsonConverter {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonConverter() {}

    public static <T> T toObject(String json, Class<T> targetType) {
        try {
            return OBJECT_MAPPER.readValue(json, targetType);
        } catch (JsonProcessingException e) {
            throw new HttpMessageNotReadableException("Request JSON is invalid", e, null);
        }
    }
}
