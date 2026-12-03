package com.starter.lotto.stats;

import static org.assertj.core.api.Assertions.assertThat;

import com.starter.lotto.domain.LottoNumbers;
import com.starter.lotto.draw.LottoDraw;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class NumberStatisticsTest {

  // 최신 회차가 앞에 오도록 정렬된 샘플 (1번째가 가장 최신)
  private static final List<LottoDraw> DRAWS = List.of(
      draw(3, 1, 2, 3, 4, 5, 6, 7),
      draw(2, 1, 8, 9, 10, 11, 12, 13),
      draw(1, 1, 14, 15, 16, 17, 18, 19));

  @Test
  void 번호별_전체_출현_횟수를_센다() {
    NumberStatistics stats = NumberStatistics.of(DRAWS, 3);

    assertThat(stats.frequency(1)).isEqualTo(3);
    assertThat(stats.frequency(6)).isEqualTo(1);
    // 보너스 번호(7)는 당첨 번호 통계에 들어가지 않는다
    assertThat(stats.frequency(7)).isZero();
    assertThat(stats.frequency(45)).isZero();
  }

  @Test
  void 최근_N회_출현_횟수는_윈도우_안에서만_센다() {
    NumberStatistics stats = NumberStatistics.of(DRAWS, 2);

    assertThat(stats.recentFrequency(1)).isEqualTo(2);
    assertThat(stats.recentFrequency(14)).isZero();
  }

  @Test
  void 미출현_기간은_마지막_출현_이후_지난_회차_수다() {
    NumberStatistics stats = NumberStatistics.of(DRAWS, 3);

    assertThat(stats.gap(1)).isZero();
    assertThat(stats.gap(8)).isEqualTo(1);
    assertThat(stats.gap(14)).isEqualTo(2);
    assertThat(stats.gap(45)).isEqualTo(3);
  }

  @Test
  void 핫_번호는_최근_출현이_많은_순이고_동률이면_번호가_작은_순이다() {
    NumberStatistics stats = NumberStatistics.of(DRAWS, 3);

    assertThat(stats.hottest(1)).containsExactly(1);
    assertThat(stats.hottest(3)).containsExactly(1, 2, 3);
  }

  @Test
  void 콜드_번호는_gap이_큰_순이다() {
    NumberStatistics stats = NumberStatistics.of(DRAWS, 3);

    // 7은 보너스로만 나왔으므로 당첨 번호 기준으로는 한 번도 안 나온 것이다
    assertThat(stats.coldest(1)).containsExactly(7);
  }

  @Test
  void 회차가_없으면_모든_값이_0이다() {
    NumberStatistics stats = NumberStatistics.of(List.of(), 20);

    assertThat(stats.totalDraws()).isZero();
    assertThat(stats.frequency(1)).isZero();
    assertThat(stats.gap(1)).isZero();
  }

  @Test
  void 분포는_홀수_개수와_구간과_합계를_계산한다() {
    DrawDistribution distribution = DrawDistribution.of(DRAWS);

    // 세 회차 모두 홀수 3개
    assertThat(distribution.oddCountHistogram().get(3)).isEqualTo(3);
    assertThat(distribution.oddCountHistogram().get(4)).isZero();
    // 1-10 구간: 회차1은 6개, 회차2는 4개, 회차3은 1개
    assertThat(distribution.rangeHistogram().get("1-10")).isEqualTo(11);
    assertThat(distribution.rangeHistogram().get("41-45")).isZero();
    // 합계: 회차1=21, 회차2=51, 회차3=81
    assertThat(distribution.sumMin()).isEqualTo(21);
    assertThat(distribution.sumMax()).isEqualTo(81);
  }

  private static LottoDraw draw(int drawNo, int n1, int n2, int n3, int n4, int n5, int n6, int bonus) {
    return new LottoDraw(drawNo, LocalDate.of(2025, 1, 1),
        new LottoNumbers(List.of(n1, n2, n3, n4, n5, n6)), bonus, null, null);
  }
}
