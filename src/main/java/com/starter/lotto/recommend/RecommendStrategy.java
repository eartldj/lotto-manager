package com.starter.lotto.recommend;

import com.starter.lotto.domain.LottoNumbers;
import com.starter.lotto.stats.NumberStatistics;
import java.util.Random;

/**
 * 추천 전략 플러그인. 새 전략은 이 인터페이스를 구현하고 @Component 로 등록하면 된다.
 * propose 가 후보 한 게임을 만들고, isAcceptable 이 그 후보를 받아들일지 정한다.
 */
public interface RecommendStrategy {

  StrategyType type();

  LottoNumbers propose(NumberStatistics stats, Random random);

  /**
   * 전략 고유의 규칙을 통과하는지 검사한다. 기본값은 모두 허용이다.
   */
  default boolean isAcceptable(LottoNumbers game) {
    return true;
  }
}
