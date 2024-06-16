package de.shadowsoft.bowlstat.mobile.config;

import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class JsonConfiguration {

    public static JsonSerializer<LocalDate> getLocalDateSerializer() {
        return (src, typeOfSrc, context) -> src == null ? null : context.serialize(src.format(DateTimeFormatter.ISO_LOCAL_DATE));
    }

    public static JsonDeserializer<LocalDate> getLocalDateDeserializer() {
        return (json, typeOfT, context) -> LocalDate.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE);
    }
}
