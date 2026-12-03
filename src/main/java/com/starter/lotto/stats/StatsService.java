package com.starter.lotto.stats;

import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import com.starter.lotto.constant.LottoRule;
import com.starter.lotto.draw.LottoDraw;
import com.starter.lotto.draw.LottoDrawService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatsService {

  private static final String MSG_WINDOW = "최근 회차 수는 1 이상이어야 합니다: %d";

  private final LottoDrawService drawService;

  public StatsService(LottoDrawService drawService) {
    this.drawService = drawService;
  }

  @Transactional(readOnly = true)
  public StatsResponse summarize(Integer requestedWindow) {
    int window = resolveWindow(requestedWindow);
    List<LottoDraw> draws = drawService.findAll();
    return StatsResponse.of(NumberStatistics.of(draws, window), DrawDistribution.of(draws));
  }

  /**
   * 추천 등 다른 모듈이 기본 설정의 번호 통계를 쓸 때 사용한다.
   */
  @Transactional(readOnly = true)
  public NumberStatistics currentStatistics() {
    return NumberStatistics.of(drawService.findAll(), LottoRule.RECENT_DRAW_WINDOW);
  }

  private static int resolveWindow(Integer requestedWindow) {
    if (requestedWindow == null) {
      return LottoRule.RECENT_DRAW_WINDOW;
    }
    if (requestedWindow < 1) {
      throw new BusinessException(ErrorCode.INVALID_INPUT, String.format(MSG_WINDOW, requestedWindow));
    }
    return requestedWindow;
  }
}
