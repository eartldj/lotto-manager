package com.starter.lotto.recommend;

import static org.assertj.core.api.Assertions.assertThat;

import com.starter.lotto.domain.LottoNumbers;
import java.util.List;
import org.junit.jupiter.api.Test;

class BalanceRuleTest {

  @Test
  void 홀짝_합계_연속_규칙을_모두_통과하면_허용한다() {
    assertThat(BalanceRule.accepts(numbers(1, 8, 14, 21, 33, 45))).isTrue();
  }

  @Test
  void 홀수가_다섯_개면_거부한다() {
    assertThat(BalanceRule.accepts(numbers(1, 3, 5, 7, 40, 45))).isFalse();
  }

  @Test
  void 합계가_100보다_작으면_거부한다() {
    assertThat(BalanceRule.accepts(numbers(2, 4, 6, 8, 10, 12))).isFalse();
  }

  @Test
  void 연속_번호가_세_개_이상이면_거부한다() {
    assertThat(BalanceRule.accepts(numbers(1, 2, 3, 40, 41, 42))).isFalse();
  }

  @Test
  void 연속_번호_길이를_정확히_계산한다() {
    assertThat(BalanceRule.longestRun(List.of(1, 2, 4, 5, 6, 30))).isEqualTo(3);
    assertThat(BalanceRule.longestRun(List.of(1, 3, 5, 7, 9, 11))).isEqualTo(1);
  }

  private static LottoNumbers numbers(int... values) {
    return new LottoNumbers(java.util.Arrays.stream(values).boxed().toList());
  }
}
