package com.starter.common.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 빌드된 Tailwind CSS 와 WebJars jQuery 가 정적 경로로 제공되는지 확인한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StaticResourceTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void 메인_페이지가_제공된다() throws Exception {
    mockMvc.perform(get("/index.html"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("/css/app.css")));
  }

  @Test
  void Tailwind_빌드_결과에_shadcn_토큰과_로또_공_클래스가_들어_있다() throws Exception {
    mockMvc.perform(get("/css/app.css"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("--color-primary")))
        .andExpect(content().string(containsString(".lotto-ball")));
  }

  @Test
  void jQuery는_WebJars_경로로_제공된다() throws Exception {
    mockMvc.perform(get("/webjars/jquery/3.7.1/jquery.min.js"))
        .andExpect(status().isOk());
  }
}
