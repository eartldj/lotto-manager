package com.starter.common.security;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * 로그인·세션·CSRF·로그아웃 흐름을 실제 보안 필터 체인으로 확인한다.
 * 기본 요청값(로그인 사용자)을 쓰지 않도록 MockMvc 를 직접 만든다.
 */
@SpringBootTest
@ActiveProfiles("test")
class AuthFlowIntegrationTest {

  private static final String USERNAME = "test-admin";
  private static final String PASSWORD = "test-password-1234";
  private static final String WRONG_PASSWORD = "wrong-password-0000";
  private static final String DRAWS_URL = "/api/draws";
  private static final String ME_URL = "/api/auth/me";
  private static final String LOGIN_URL = "/login";
  private static final String LOGOUT_URL = "/logout";
  private static final String LOGIN_PAGE_REDIRECT = "**/login.html";
  private static final String DRAW_JSON = "{}";

  @Autowired
  private WebApplicationContext context;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
  }

  @Test
  void 로그인하지_않은_API는_401_JSON을_돌려준다() throws Exception {
    mockMvc.perform(get(DRAWS_URL))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
  }

  @Test
  void 로그인하지_않은_화면은_로그인_페이지로_보낸다() throws Exception {
    mockMvc.perform(get("/index.html"))
        .andExpect(status().isFound())
        .andExpect(redirectedUrlPattern(LOGIN_PAGE_REDIRECT));
  }

  @Test
  void 로그인_페이지는_로그인하지_않아도_볼_수_있다() throws Exception {
    mockMvc.perform(get("/login.html")).andExpect(status().isOk());
  }

  @Test
  void 올바른_계정으로_로그인하면_세션으로_API를_쓸_수_있다() throws Exception {
    MockHttpSession session = login(USERNAME, PASSWORD);

    mockMvc.perform(get(ME_URL).session(session))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.username").value(USERNAME));
  }

  @Test
  void 비밀번호가_틀리면_401과_실패_메시지를_돌려준다() throws Exception {
    mockMvc.perform(post(LOGIN_URL).with(csrf())
            .param("username", USERNAME).param("password", WRONG_PASSWORD))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.message").value(AuthJsonHandlers.MSG_BAD_CREDENTIALS));
  }

  @Test
  void CSRF_토큰이_없는_상태_변경_요청은_403으로_거부된다() throws Exception {
    MockHttpSession session = login(USERNAME, PASSWORD);

    mockMvc.perform(post(DRAWS_URL).session(session)
            .contentType(MediaType.APPLICATION_JSON).content(DRAW_JSON))
        .andExpect(status().isForbidden());
  }

  @Test
  void 로그아웃하면_같은_세션으로는_더_이상_API를_쓸_수_없다() throws Exception {
    MockHttpSession session = login(USERNAME, PASSWORD);

    mockMvc.perform(post(LOGOUT_URL).with(csrf()).session(session))
        .andExpect(status().isFound());
    mockMvc.perform(get(ME_URL).session(session))
        .andExpect(status().isUnauthorized());
  }

  private MockHttpSession login(String username, String password) throws Exception {
    MvcResult result = mockMvc.perform(post(LOGIN_URL).with(csrf())
            .param("username", username).param("password", password))
        .andExpect(status().isOk())
        .andReturn();
    return (MockHttpSession) result.getRequest().getSession(false);
  }
}
