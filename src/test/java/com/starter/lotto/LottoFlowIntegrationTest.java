package com.starter.lotto;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회차 등록 → 구매 → 당첨 판정 → 회차 수정 재판정 → 구매 삭제까지 HTTP 흐름으로 확인한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LottoFlowIntegrationTest {

  private static final String DRAW_3001 = """
      {"drawNo": 3001, "drawDate": "2025-05-03", "numbers": [1,2,3,4,5,6], "bonusNumber": 7}
      """;

  private static final String DRAW_3001_CHANGED = """
      {"drawNo": 3001, "drawDate": "2025-05-03", "numbers": [10,11,12,13,14,15], "bonusNumber": 16}
      """;

  private static final String PURCHASE_3001 = """
      {"drawNo": 3001, "purchaseDate": "2025-04-28",
       "games": [[1,2,3,4,5,6], [1,2,3,4,5,40]]}
      """;

  @Autowired
  private MockMvc mockMvc;

  @Test
  void 회차_등록_후_구매하면_즉시_판정된다() throws Exception {
    mockMvc.perform(post("/api/draws").contentType(MediaType.APPLICATION_JSON).content(DRAW_3001))
        .andExpect(status().isCreated());

    mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON).content(PURCHASE_3001))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.amount").value(2000))
        .andExpect(jsonPath("$.data.games[0].rank").value("FIRST"))
        .andExpect(jsonPath("$.data.games[1].rank").value("THIRD"));

    mockMvc.perform(get("/api/draws/3001/result"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.gameCount").value(2))
        .andExpect(jsonPath("$.data.totalAmount").value(2000))
        .andExpect(jsonPath("$.data.rankCounts.FIRST").value(1))
        .andExpect(jsonPath("$.data.rankCounts.THIRD").value(1));
  }

  @Test
  void 구매_후_회차를_등록하면_그때_판정된다() throws Exception {
    mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON).content(PURCHASE_3001))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.games[0].rank").doesNotExist());

    mockMvc.perform(post("/api/draws").contentType(MediaType.APPLICATION_JSON).content(DRAW_3001))
        .andExpect(status().isCreated());

    mockMvc.perform(get("/api/tickets").param("drawNo", "3001"))
        .andExpect(jsonPath("$.data[0].games[0].rank").value("FIRST"));
  }

  @Test
  void 회차_번호를_수정하면_기존_구매가_다시_판정된다() throws Exception {
    mockMvc.perform(post("/api/draws").contentType(MediaType.APPLICATION_JSON).content(DRAW_3001));
    mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON).content(PURCHASE_3001));

    mockMvc.perform(put("/api/draws/3001").contentType(MediaType.APPLICATION_JSON).content(DRAW_3001_CHANGED))
        .andExpect(status().isOk());

    mockMvc.perform(get("/api/draws/3001/result"))
        .andExpect(jsonPath("$.data.rankCounts.NONE").value(2))
        .andExpect(jsonPath("$.data.rankCounts.FIRST").value(0));
  }

  @Test
  void 구매를_삭제하면_목록에서_사라지고_금액도_줄어든다() throws Exception {
    mockMvc.perform(post("/api/draws").contentType(MediaType.APPLICATION_JSON).content(DRAW_3001));
    mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON).content(PURCHASE_3001));
    String listBody = mockMvc.perform(get("/api/tickets").param("drawNo", "3001"))
        .andReturn().getResponse().getContentAsString();
    Integer ticketId = JsonPath.read(listBody, "$.data[0].id");

    mockMvc.perform(delete("/api/tickets/" + ticketId))
        .andExpect(status().isOk());

    mockMvc.perform(get("/api/draws/3001/result"))
        .andExpect(jsonPath("$.data.gameCount").value(0))
        .andExpect(jsonPath("$.data.totalAmount").value(0));
  }

  @Test
  void 없는_구매를_삭제하면_404를_돌려준다() throws Exception {
    mockMvc.perform(delete("/api/tickets/999999999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("NOT_FOUND"));
  }

  @Test
  void 번호가_6개가_아닌_게임은_거부한다() throws Exception {
    String invalid = """
        {"drawNo": 3003, "purchaseDate": "2025-04-28", "games": [[1,2,3,4,5]]}
        """;

    mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON).content(invalid))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
  }

  @Test
  void 게임은_최대_5개까지만_한_번에_구매할_수_있다() throws Exception {
    String tooMany = """
        {"drawNo": 3004, "purchaseDate": "2025-04-28",
         "games": [[1,2,3,4,5,6],[1,2,3,4,5,7],[1,2,3,4,5,8],[1,2,3,4,5,9],[1,2,3,4,5,10],[1,2,3,4,5,11]]}
        """;

    mockMvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON).content(tooMany))
        .andExpect(status().isBadRequest());
  }
}
