package com.starter.lotto.recommend;

import com.starter.lotto.domain.LottoNumbers;
import com.starter.lotto.stats.NumberStatistics;
import java.util.Random;
import org.springframework.stereotype.Component;

/**
 * 빈도형: 전체 출현 횟수가 많은 번호일수록 뽑힐 확률이 높다.
 */
@Component
public class FrequencyStrategy implements RecommendStrategy {

  private static final double BASE_WEIGHT = 1.0;

  @Override
  public StrategyType type() {
    return StrategyType.FREQUENCY;
  }

  @Override
  public LottoNumbers propose(NumberStatistics stats, Random random) {
    return WeightedSampler.sample(number -> stats.frequency(number) + BASE_WEIGHT, random);
  }
}
