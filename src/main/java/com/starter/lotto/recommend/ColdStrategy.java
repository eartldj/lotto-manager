package com.starter.lotto.recommend;

import com.starter.lotto.domain.LottoNumbers;
import com.starter.lotto.stats.NumberStatistics;
import java.util.Random;
import org.springframework.stereotype.Component;

/**
 * 미출현형: 오래 나오지 않은 번호일수록 뽑힐 확률이 높다.
 * "오래 안 나왔으니 곧 나온다"는 가정은 통계적 근거가 없으므로 참고용 전략이다.
 */
@Component
public class ColdStrategy implements RecommendStrategy {

  private static final double BASE_WEIGHT = 1.0;

  @Override
  public StrategyType type() {
    return StrategyType.COLD;
  }

  @Override
  public LottoNumbers propose(NumberStatistics stats, Random random) {
    return WeightedSampler.sample(number -> stats.gap(number) + BASE_WEIGHT, random);
  }
}
