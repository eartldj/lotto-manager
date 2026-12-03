package com.starter.lotto.result;

import com.starter.lotto.constant.PrizeRank;
import com.starter.lotto.domain.LottoNumbers;

/**
 * 게임 번호와 당첨 번호를 비교해 등수를 판정한다. 상태가 없는 순수 로직.
 */
public final class PrizeJudge {

  private PrizeJudge() {
  }

  public static JudgeResult judge(LottoNumbers game, LottoNumbers winning, int bonusNumber) {
    int matchCount = game.matchCount(winning);
    boolean bonusMatched = game.contains(bonusNumber);
    PrizeRank rank = PrizeRank.judge(matchCount, bonusMatched);
    return new JudgeResult(matchCount, bonusMatched, rank);
  }
}
