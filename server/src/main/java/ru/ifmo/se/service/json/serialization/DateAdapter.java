package ru.ifmo.se.service.json.serialization;

import com.google.gson.*;
import java.lang.reflect.Type;
import java.time.*;
import java.time.format.*;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.util.*;

public final class DateAdapter implements JsonSerializer<Date>, JsonDeserializer<Date> {

    private static final ZoneId ZONE = ZoneId.systemDefault();
    private static final Locale RU = Locale.forLanguageTag("ru-RU");

    // Набор допустимых форматов на чтение
    private static final List<DateTimeFormatter> READERS = List.of(
            // RU: "сент. 06, 2025" или "сен 06, 2025" (краткие месяцы с/без точки)
            new DateTimeFormatterBuilder()
                    .parseCaseInsensitive()
                    .appendPattern("LLL dd, uuuu")
                    .toFormatter(RU),
            new DateTimeFormatterBuilder()
                    .parseCaseInsensitive()
                    .appendPattern("LLL'.' dd, uuuu")
                    .toFormatter(RU),

            // EN: "Sep 06, 2025"
            new DateTimeFormatterBuilder()
                    .parseCaseInsensitive()
                    .appendPattern("MMM dd, uuuu")
                    .toFormatter(Locale.ENGLISH),

            // ISO-варианты
            DateTimeFormatter.ISO_LOCAL_DATE,        // 2025-09-06
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,   // 2025-09-06T12:34:56
            DateTimeFormatter.ISO_OFFSET_DATE_TIME   // 2025-09-06T12:34:56+03:00
    );

    // Единый формат на запись — ISO-8601 с часовым поясом (надёжно и однозначно)
    private static final DateTimeFormatter WRITER =
            DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZONE);

    @Override
    public JsonElement serialize(Date src, Type typeOfSrc, JsonSerializationContext ctx) {
        String s = WRITER.format(src.toInstant());
        return new JsonPrimitive(s);
    }

    @Override
    public Date deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx)
            throws JsonParseException {
        String s = json.getAsString().trim();
        for (DateTimeFormatter f : READERS) {
            try {
                TemporalAccessor ta = f.parse(s);
                Instant instant;
                if (ta.isSupported(ChronoField.INSTANT_SECONDS)) {
                    instant = Instant.from(ta);
                } else if (ta.isSupported(ChronoField.HOUR_OF_DAY)) {
                    instant = LocalDateTime.from(ta).atZone(ZONE).toInstant();
                } else {
                    instant = LocalDate.from(ta).atStartOfDay(ZONE).toInstant();
                }
                return Date.from(instant);
            } catch (DateTimeParseException ignore) { }
        }
        throw new JsonParseException("Failed to parse Date: \"" + s + "\"");
    }
}
