package com.starter.lotto.recommend;

import com.starter.lotto.constant.LottoRule;
import com.starter.lotto.domain.LottoNumbers;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.IntToDoubleFunction;
import java.util.stream.IntStream;

/**
 * 번호별 가중치에 따라 게임 번호 6개를 중복 없이 뽑는다.
 * 가중치는 양수여야 한다(전략에서 +1 로 보정).
 */
public final class WeightedSampler {

  private WeightedSampler() {
  }

  public static LottoNumbers sample(IntToDoubleFunction weightOf, Random random) {
    List<Integer> pool = new ArrayList<>(
        IntStream.rangeClosed(LottoRule.MIN_NUMBER, LottoRule.MAX_NUMBER).boxed().toList());
    List<Integer> picked = new ArrayList<>();
    for (int i = 0; i < LottoRule.NUMBERS_PER_GAME; i++) {
      picked.add(pool.remove(pickIndex(pool, weightOf, random)));
    }
    return new LottoNumbers(picked);
  }

  private static int pickIndex(List<Integer> pool, IntToDoubleFunction weightOf, Random random) {
    double total = pool.stream().mapToDouble(number -> weightOf.applyAsDouble(number)).sum();
    double point = random.nextDouble() * total;
    double cumulative = 0;
    for (int i = 0; i < pool.size(); i++) {
      cumulative += weightOf.applyAsDouble(pool.get(i));
      if (point < cumulative) {
        return i;
      }
    }
    return pool.size() - 1;
  }
}
