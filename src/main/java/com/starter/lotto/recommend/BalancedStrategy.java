package com.starter.lotto.recommend;

import com.starter.lotto.domain.LottoNumbers;
import com.starter.lotto.stats.NumberStatistics;
import java.util.Random;
import org.springframework.stereotype.Component;

/**
 * 균형형: 빈도와 미출현 기간을 함께 반영하고, 홀짝·합계·연속 번호 규칙을 통과한 게임만 낸다.
 */
@Component
public class BalancedStrategy implements RecommendStrategy {

  private static final double BASE_WEIGHT = 1.0;

  @Override
  public StrategyType type() {
    return StrategyType.BALANCED;
  }

  @Override
  public LottoNumbers propose(NumberStatistics stats, Random random) {
    return WeightedSampler.sample(
        number -> stats.frequency(number) + stats.gap(number) + BASE_WEIGHT, random);
  }

  @Override
  public boolean isAcceptable(LottoNumbers game) {
    return BalanceRule.accepts(game);
  }
}
