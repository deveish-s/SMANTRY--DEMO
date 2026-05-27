package smantry.repository;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.time.LocalDate;

/**
 * Gson type adapter that serialises and deserialises LocalDate as an
 * ISO-8601 string (e.g. 2026-05-30).
 *
 * @author Group 5
 * @version 2.0
 */
public class LocalDateAdapter
        implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {

    /**
     * Serialises a LocalDate to a JSON string.
     *
     * @param src       the LocalDate to serialise
     * @param type      the type of the source object
     * @param ctx       serialisation context
     * @return JSON string representation, or JsonNull if src is null
     */
    @Override
    public JsonElement serialize(LocalDate src, Type type, JsonSerializationContext ctx) {
        if (src == null) {
            return JsonNull.INSTANCE;
        }
        return new JsonPrimitive(src.toString());
    }

    /**
     * Deserialises a JSON string to a LocalDate.
     *
     * @param json      the JSON element to deserialise
     * @param type      the type of the desired object
     * @param ctx       deserialisation context
     * @return parsed LocalDate, or null if the string is empty
     * @throws JsonParseException if the string cannot be parsed
     */
    @Override
    public LocalDate deserialize(JsonElement json, Type type, JsonDeserializationContext ctx)
            throws JsonParseException {
        if (json.isJsonNull() || json.getAsString().isEmpty()) {
            return null;
        }
        return LocalDate.parse(json.getAsString());
    }

}
