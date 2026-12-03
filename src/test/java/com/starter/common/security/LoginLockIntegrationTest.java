package com.starter.common.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * 연속 실패 시 계정이 잠기는지 확인한다. 잠금 상태가 다른 테스트에 번지지 않도록 컨텍스트를 버린다.
 */
@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LoginLockIntegrationTest {

  private static final String USERNAME = "test-admin";
  private static final String PASSWORD = "test-password-1234";
  private static final String WRONG_PASSWORD = "wrong-password-0000";
  private static final String LOGIN_URL = "/login";

  @Autowired
  private WebApplicationContext context;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
  }

  @Test
  void 연속_실패_후에는_맞는_비밀번호도_잠김_메시지로_거부된다() throws Exception {
    for (int i = 0; i < LoginAttemptTracker.DEFAULT_MAX_FAILURES; i++) {
      mockMvc.perform(post(LOGIN_URL).with(csrf())
              .param("username", USERNAME).param("password", WRONG_PASSWORD))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.message").value(AuthJsonHandlers.MSG_BAD_CREDENTIALS));
    }

    mockMvc.perform(post(LOGIN_URL).with(csrf())
            .param("username", USERNAME).param("password", PASSWORD))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.message").value(AuthJsonHandlers.MSG_LOCKED));
  }
}
