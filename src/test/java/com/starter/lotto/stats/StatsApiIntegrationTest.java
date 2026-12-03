package com.starter.lotto.stats;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StatsApiIntegrationTest {

  private static final String DRAW_5001 = """
      {"drawNo": 5001, "drawDate": "2025-07-05", "numbers": [1,2,3,4,5,6], "bonusNumber": 7}
      """;

  @Autowired
  private MockMvc mockMvc;

  @Test
  void 회차가_있으면_번호별_출현_횟수와_핫_번호를_돌려준다() throws Exception {
    mockMvc.perform(post("/api/draws").contentType(MediaType.APPLICATION_JSON).content(DRAW_5001));

    mockMvc.perform(get("/api/stats"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.totalDraws").value(1))
        .andExpect(jsonPath("$.data.numbers.length()").value(45))
        .andExpect(jsonPath("$.data.numbers[0].frequency").value(1))
        .andExpect(jsonPath("$.data.hot.length()").value(6))
        .andExpect(jsonPath("$.data.sumAverage").value(21.0));
  }

  @Test
  void 최근_회차_수가_0이면_400을_돌려준다() throws Exception {
    mockMvc.perform(get("/api/stats").param("window", "0"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
  }
}
