package com.starter.common.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.starter.common.constant.TraceConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CommonWebIntegrationTest {

  private static final String CLIENT_TRACE_ID = "client-trace-01";
  private static final String INVALID_TRACE_ID = "bad id\nINJECTED";

  @Autowired
  private MockMvc mockMvc;

  @Test
  void 성공_응답은_공통_포맷과_traceId_헤더를_갖는다() throws Exception {
    mockMvc.perform(get("/test-sample/ok"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.code").value("OK"))
        .andExpect(jsonPath("$.data").value("hello"))
        .andExpect(header().exists(TraceConstants.HEADER_TRACE_ID));
  }

  @Test
  void 클라이언트가_보낸_유효한_traceId는_그대로_돌려준다() throws Exception {
    mockMvc.perform(get("/test-sample/ok").header(TraceConstants.HEADER_TRACE_ID, CLIENT_TRACE_ID))
        .andExpect(header().string(TraceConstants.HEADER_TRACE_ID, CLIENT_TRACE_ID));
  }

  @Test
  void 허용되지_않는_traceId는_새로_발급한다() throws Exception {
    mockMvc.perform(get("/test-sample/ok").header(TraceConstants.HEADER_TRACE_ID, INVALID_TRACE_ID))
        .andExpect(header().string(TraceConstants.HEADER_TRACE_ID, not(containsString("INJECTED"))));
  }

  @Test
  void 업무_예외는_에러_코드의_HTTP_상태로_응답한다() throws Exception {
    mockMvc.perform(get("/test-sample/business"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.code").value("NOT_FOUND"))
        .andExpect(jsonPath("$.message").value("회차 1001을 찾을 수 없습니다."));
  }

  @Test
  void 내부_예외는_상세를_숨기고_500으로_응답한다() throws Exception {
    mockMvc.perform(get("/test-sample/internal"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
        .andExpect(jsonPath("$.message").value(not(containsString("db-password-is-leaked"))));
  }

  @Test
  void 검증_실패는_필드명과_메시지를_400으로_응답한다() throws Exception {
    mockMvc.perform(post("/test-sample/validate")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \" \"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
        .andExpect(jsonPath("$.message").value(containsString("name")));
  }

  @Test
  void 없는_경로는_공통_포맷의_404로_응답한다() throws Exception {
    mockMvc.perform(get("/no-such-path"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("NOT_FOUND"));
  }
}
