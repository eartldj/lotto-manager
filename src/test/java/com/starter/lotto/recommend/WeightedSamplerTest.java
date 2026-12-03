package com.starter.lotto.recommend;

import static org.assertj.core.api.Assertions.assertThat;

import com.starter.lotto.domain.LottoNumbers;
import java.util.Random;
import org.junit.jupiter.api.Test;

class WeightedSamplerTest {

  private static final int TRIALS = 200;
  private static final int HEAVY_NUMBER = 1;
  private static final double HEAVY_WEIGHT = 1000.0;
  private static final double LIGHT_WEIGHT = 1.0;

  @Test
  void 같은_시드면_같은_번호가_나온다() {
    LottoNumbers first = WeightedSampler.sample(n -> 1.0, new Random(42L));
    LottoNumbers second = WeightedSampler.sample(n -> 1.0, new Random(42L));

    assertThat(first).isEqualTo(second);
  }

  @Test
  void 항상_여섯_개의_서로_다른_번호를_돌려준다() {
    Random random = new Random(7L);
    for (int i = 0; i < TRIALS; i++) {
      LottoNumbers game = WeightedSampler.sample(n -> 1.0, random);
      assertThat(game.values()).hasSize(6).doesNotHaveDuplicates();
    }
  }

  @Test
  void 가중치가_큰_번호는_더_자주_뽑힌다() {
    Random random = new Random(99L);
    int hits = 0;
    for (int i = 0; i < TRIALS; i++) {
      LottoNumbers game = WeightedSampler.sample(n -> n == HEAVY_NUMBER ? HEAVY_WEIGHT : LIGHT_WEIGHT, random);
      if (game.contains(HEAVY_NUMBER)) {
        hits++;
      }
    }
    assertThat(hits).isGreaterThan(TRIALS * 9 / 10);
  }
}
