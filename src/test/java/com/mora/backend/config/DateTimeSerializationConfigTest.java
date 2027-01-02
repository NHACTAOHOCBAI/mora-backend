package com.mora.backend.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

class DateTimeSerializationConfigTest {

    private final DateTimeSerializationConfig config = new DateTimeSerializationConfig();

    @Test
    void serializesUtcLocalDateTimeWithZuluOffset() throws Exception {
        var mapper = mapperFor("UTC");

        assertEquals("\"2027-01-02T05:15:22Z\"",
                mapper.writeValueAsString(LocalDateTime.of(2027, 1, 2, 5, 15, 22)));
    }

    @Test
    void serializesBangkokLocalDateTimeWithExplicitOffset() throws Exception {
        var mapper = mapperFor("Asia/Bangkok");

        assertEquals("\"2027-01-02T05:15:22+07:00\"",
                mapper.writeValueAsString(LocalDateTime.of(2027, 1, 2, 5, 15, 22)));
    }

    private tools.jackson.databind.ObjectMapper mapperFor(String zone) {
        var builder = JsonMapper.builder();
        config.localDateTimeOffsetSerializer(zone).customize(builder);
        return builder.build();
    }
}
