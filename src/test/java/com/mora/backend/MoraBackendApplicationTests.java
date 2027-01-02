package com.mora.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import tools.jackson.databind.json.JsonMapper;

@ActiveProfiles("test")
@SpringBootTest(properties = "MORA_TIME_ZONE=Asia/Bangkok")
class MoraBackendApplicationTests {

	@Autowired
	private JsonMapper jsonMapper;

	@Test
	void contextLoadsAndSerializesApiTimesWithConfiguredOffset() throws Exception {
		assertEquals("\"2027-01-02T05:15:22+07:00\"",
				jsonMapper.writeValueAsString(LocalDateTime.of(2027, 1, 2, 5, 15, 22)));
	}

}
