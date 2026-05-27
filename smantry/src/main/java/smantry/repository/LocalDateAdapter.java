package smantry.repository;

import com.google.gson.*;
import java.lang.reflect.Type;
import java.time.LocalDate;

/**
 * Gson type adapter that serialises/deserialises {@link LocalDate} as an
 * ISO-8601 string (e.g. {@code "2026-05-30"}).
 *
 * @author Group 5
 * @version 2.0
 */
public class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {

    @Override
    public JsonElement serialize(LocalDate src, Type type, JsonSerializationContext ctx) {
        return src == null ? JsonNull.INSTANCE : new JsonPrimitive(src.toString());
    }

    @Override
    public LocalDate deserialize(JsonElement json, Type type, JsonDeserializationContext ctx)
            throws JsonParseException {
        if (json.isJsonNull() || json.getAsString().isEmpty()) return null;
        return LocalDate.parse(json.getAsString());
    }
}
