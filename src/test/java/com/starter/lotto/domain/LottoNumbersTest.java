package com.starter.lotto.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.starter.common.exception.BusinessException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class LottoNumbersTest {

  @Test
  void 입력_순서와_관계없이_오름차순으로_저장한다() {
    LottoNumbers numbers = new LottoNumbers(List.of(45, 3, 17, 1, 30, 8));

    assertThat(numbers.values()).containsExactly(1, 3, 8, 17, 30, 45);
  }

  @Test
  void 번호_개수가_6개가_아니면_거부한다() {
    assertThatThrownBy(() -> new LottoNumbers(List.of(1, 2, 3, 4, 5)))
        .isInstanceOf(BusinessException.class);
    assertThatThrownBy(() -> new LottoNumbers(List.of(1, 2, 3, 4, 5, 6, 7)))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void 범위_밖_번호는_거부한다() {
    assertThatThrownBy(() -> new LottoNumbers(List.of(0, 2, 3, 4, 5, 6)))
        .isInstanceOf(BusinessException.class);
    assertThatThrownBy(() -> new LottoNumbers(List.of(1, 2, 3, 4, 5, 46)))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void 중복_번호는_거부한다() {
    assertThatThrownBy(() -> new LottoNumbers(List.of(1, 1, 3, 4, 5, 6)))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void null이_포함되거나_목록이_null이면_거부한다() {
    assertThatThrownBy(() -> new LottoNumbers(Arrays.asList(1, 2, 3, 4, 5, null)))
        .isInstanceOf(BusinessException.class);
    assertThatThrownBy(() -> new LottoNumbers(null))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void 일치하는_개수를_센다() {
    LottoNumbers game = new LottoNumbers(List.of(1, 2, 3, 4, 5, 6));
    LottoNumbers winning = new LottoNumbers(List.of(4, 5, 6, 7, 8, 9));

    assertThat(game.matchCount(winning)).isEqualTo(3);
  }
}
