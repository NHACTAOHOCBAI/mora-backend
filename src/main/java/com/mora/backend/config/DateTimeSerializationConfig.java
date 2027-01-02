package com.mora.backend.config;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.StdSerializer;

@Configuration
public class DateTimeSerializationConfig {

    @Bean
    JsonMapperBuilderCustomizer localDateTimeOffsetSerializer(
            @Value("${MORA_TIME_ZONE:Asia/Bangkok}") String configuredTimeZone) {
        ZoneId sourceZone = ZoneId.of(configuredTimeZone);

        SimpleModule module = new SimpleModule("mora-local-date-time-offset");
        module.addSerializer(LocalDateTime.class, new StdSerializer<>(LocalDateTime.class) {
            @Override
            public void serialize(LocalDateTime value, JsonGenerator generator, tools.jackson.databind.SerializationContext context)
                    throws JacksonException {
                String timestamp = value.atZone(sourceZone)
                        .toOffsetDateTime()
                        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
                generator.writeString(timestamp);
            }
        });

        return builder -> builder.addModule(module);
    }
}
