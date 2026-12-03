package com.starter.common.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 각 화면이 공통 내비게이션과 공통 스크립트를 포함한 채로 제공되는지 확인한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StaticPagesTest {

  private static final String[] PAGES = {
    "/index.html", "/draws.html", "/tickets.html", "/results.html", "/stats.html", "/recommend.html"
  };

  @Autowired
  private MockMvc mockMvc;

  @Test
  void 모든_화면이_공통_내비게이션과_스크립트를_포함한다() throws Exception {
    for (String page : PAGES) {
      mockMvc.perform(get(page))
          .andExpect(status().isOk())
          .andExpect(content().string(containsString("id=\"site-nav\"")))
          .andExpect(content().string(containsString("/js/common.js")));
    }
  }

  @Test
  void 공통_스크립트가_제공된다() throws Exception {
    mockMvc.perform(get("/js/common.js"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("window.LottoUi")));
  }
}
