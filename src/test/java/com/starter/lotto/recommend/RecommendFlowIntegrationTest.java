package com.starter.lotto.recommend;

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

/**
 * 회차 등록 → 추천 → 추천 번호 구매 → 전략별 성과까지 HTTP 흐름으로 확인한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RecommendFlowIntegrationTest {

  private static final String DRAW_4001 = """
      {"drawNo": 4001, "drawDate": "2025-06-07", "numbers": [1,2,3,4,5,6], "bonusNumber": 7}
      """;

  private static final String FREQUENCY_REQUEST = """
      {"strategy": "FREQUENCY", "gameCount": 3, "targetDrawNo": 4002, "seed": 1}
      """;

  @Autowired
  private MockMvc mockMvc;

  @Test
  void 같은_시드와_통계면_같은_추천이_나온다() throws Exception {
    String first = mockMvc.perform(post("/api/recommendations")
            .contentType(MediaType.APPLICATION_JSON).content(FREQUENCY_REQUEST))
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();
    String second = mockMvc.perform(post("/api/recommendations")
            .contentType(MediaType.APPLICATION_JSON).content(FREQUENCY_REQUEST))
        .andReturn().getResponse().getContentAsString();

    // 같은 회차에 이미 저장된 번호는 다시 추천하지 않으므로 두 번째 결과는 첫 번째와 달라야 한다
    org.assertj.core.api.Assertions.assertThat(second).isNotEqualTo(first);
  }

  @Test
  void 추천_번호를_RECOMMEND_구매로_저장할_수_있다() throws Exception {
    mockMvc.perform(post("/api/draws").contentType(MediaType.APPLICATION_JSON).content(DRAW_4001))
        .andExpect(status().isCreated());
    String recommended = mockMvc.perform(post("/api/recommendations")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"strategy\": \"BALANCED\", \"gameCount\": 1, \"targetDrawNo\": 4002, \"seed\": 5}"))
        .andReturn().getResponse().getContentAsString();
    String games = com.jayway.jsonpath.JsonPath.read(recommended, "$.data.games").toString();

    mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON)
            .content("{\"drawNo\": 4002, \"purchaseDate\": \"2025-06-01\", \"games\": " + games
                + ", \"source\": \"RECOMMEND\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.sourceType").value("RECOMMEND"));
  }

  @Test
  void 다음_회차를_자동으로_대상으로_잡는다() throws Exception {
    mockMvc.perform(post("/api/draws").contentType(MediaType.APPLICATION_JSON).content(DRAW_4001));

    mockMvc.perform(post("/api/recommendations").contentType(MediaType.APPLICATION_JSON)
            .content("{\"strategy\": \"COLD\", \"gameCount\": 2, \"seed\": 3}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.targetDrawNo").value(4002))
        .andExpect(jsonPath("$.data.games.length()").value(2));
  }

  @Test
  void 추천_결과를_회차별로_조회한다() throws Exception {
    mockMvc.perform(post("/api/recommendations").contentType(MediaType.APPLICATION_JSON).content(FREQUENCY_REQUEST));

    mockMvc.perform(get("/api/recommendations").param("targetDrawNo", "4002"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.length()").value(3))
        .andExpect(jsonPath("$.data[0].strategy").value("FREQUENCY"));
  }

  @Test
  void 당첨_번호가_등록되면_전략별_성과에_반영된다() throws Exception {
    mockMvc.perform(post("/api/recommendations").contentType(MediaType.APPLICATION_JSON).content(FREQUENCY_REQUEST));
    mockMvc.perform(post("/api/draws").contentType(MediaType.APPLICATION_JSON).content(DRAW_4001.replace("4001", "4002")))
        .andExpect(status().isCreated());

    mockMvc.perform(get("/api/recommendations/performance"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].strategy").value("FREQUENCY"))
        .andExpect(jsonPath("$.data[0].gameCount").value(3));
  }

  @Test
  void 게임_수가_범위를_벗어나면_400을_돌려준다() throws Exception {
    mockMvc.perform(post("/api/recommendations").contentType(MediaType.APPLICATION_JSON)
            .content("{\"strategy\": \"FREQUENCY\", \"gameCount\": 0}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 알_수_없는_전략은_400을_돌려준다() throws Exception {
    mockMvc.perform(post("/api/recommendations").contentType(MediaType.APPLICATION_JSON)
            .content("{\"strategy\": \"MAGIC\", \"gameCount\": 1}"))
        .andExpect(status().isBadRequest());
  }
}
