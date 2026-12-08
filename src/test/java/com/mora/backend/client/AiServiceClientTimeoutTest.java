package com.mora.backend.client;

import com.mora.backend.service.AiTraceStore;
import com.mora.backend.service.AiUsageService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AiServiceClientTimeoutTest {

    @Test
    void onlyPdfParsingUsesTheConfiguredLongerReadTimeout() {
        var client = new AiServiceClient(mock(AiUsageService.class), mock(AiTraceStore.class), 1260);
        ReflectionTestUtils.setField(client, "aiServiceUrl", "http://ai.example");
        var parseTransport = (RestTemplate) ReflectionTestUtils.getField(client, "pdfParseRestTemplate");
        var defaultTransport = (RestTemplate) ReflectionTestUtils.getField(client, "restTemplate");
        assertEquals(1_260_000, ReflectionTestUtils.getField(parseTransport.getRequestFactory(), "readTimeout"));
        assertEquals(600_000, ReflectionTestUtils.getField(defaultTransport.getRequestFactory(), "readTimeout"));

        var parse = MockRestServiceServer.bindTo(parseTransport).build();
        var chat = MockRestServiceServer.bindTo(defaultTransport).build();
        parse.expect(requestTo("http://ai.example/api/parse")).andRespond(withSuccess(
                """
                {"status":"success","pages":[{"pageNumber":1,"text":"Page"}]}
                """, MediaType.APPLICATION_JSON));
        chat.expect(requestTo("http://ai.example/api/chat")).andRespond(withSuccess(
                """
                {"answerFound":true,"answer":"Answer"}
                """, MediaType.APPLICATION_JSON));

        assertEquals(1, client.parsePdf(new byte[]{1}, "lesson.pdf").size());
        assertEquals("Answer", client.callChat(new AiServiceClient.PythonChatRequest()).answer);
        parse.verify();
        chat.verify();
    }
}
