package com.starter.lotto.result;

import static org.assertj.core.api.Assertions.assertThat;

import com.starter.lotto.constant.PrizeRank;
import com.starter.lotto.domain.LottoNumbers;
import java.util.List;
import org.junit.jupiter.api.Test;

class PrizeJudgeTest {

  private static final LottoNumbers WINNING = numbers(1, 2, 3, 4, 5, 6);
  private static final int BONUS = 7;

  @Test
  void 여섯_개가_모두_맞으면_1등이다() {
    JudgeResult result = PrizeJudge.judge(numbers(1, 2, 3, 4, 5, 6), WINNING, BONUS);

    assertThat(result.rank()).isEqualTo(PrizeRank.FIRST);
    assertThat(result.matchCount()).isEqualTo(6);
  }

  @Test
  void 다섯_개가_맞고_보너스가_맞으면_2등이다() {
    JudgeResult result = PrizeJudge.judge(numbers(1, 2, 3, 4, 5, BONUS), WINNING, BONUS);

    assertThat(result.rank()).isEqualTo(PrizeRank.SECOND);
    assertThat(result.bonusMatched()).isTrue();
  }

  @Test
  void 다섯_개가_맞고_보너스가_없으면_3등이다() {
    JudgeResult result = PrizeJudge.judge(numbers(1, 2, 3, 4, 5, 40), WINNING, BONUS);

    assertThat(result.rank()).isEqualTo(PrizeRank.THIRD);
    assertThat(result.bonusMatched()).isFalse();
  }

  @Test
  void 네_개가_맞으면_4등이다_보너스는_등수에_영향이_없다() {
    JudgeResult result = PrizeJudge.judge(numbers(1, 2, 3, 4, 40, BONUS), WINNING, BONUS);

    assertThat(result.rank()).isEqualTo(PrizeRank.FOURTH);
  }

  @Test
  void 세_개가_맞으면_5등이다() {
    JudgeResult result = PrizeJudge.judge(numbers(1, 2, 3, 40, 41, 42), WINNING, BONUS);

    assertThat(result.rank()).isEqualTo(PrizeRank.FIFTH);
  }

  @Test
  void 두_개_이하가_맞으면_낙첨이다() {
    JudgeResult result = PrizeJudge.judge(numbers(1, 2, 40, 41, 42, 43), WINNING, BONUS);

    assertThat(result.rank()).isEqualTo(PrizeRank.NONE);
    assertThat(result.rank().getRank()).isZero();
  }

  @Test
  void 보너스만_맞고_나머지가_틀리면_낙첨이다() {
    JudgeResult result = PrizeJudge.judge(numbers(7, 40, 41, 42, 43, 44), WINNING, BONUS);

    assertThat(result.rank()).isEqualTo(PrizeRank.NONE);
    assertThat(result.bonusMatched()).isTrue();
  }

  @Test
  void 등수_숫자로_등수를_되찾을_수_있다() {
    assertThat(PrizeRank.fromRank(2)).isEqualTo(PrizeRank.SECOND);
    assertThat(PrizeRank.fromRank(0)).isEqualTo(PrizeRank.NONE);
  }

  private static LottoNumbers numbers(int... values) {
    return new LottoNumbers(List.of(values[0], values[1], values[2], values[3], values[4], values[5]));
  }
}
