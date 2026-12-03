package com.starter.common.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class PageResponseTest {

  @Test
  void 전체_건수로_전체_페이지_수를_올림_계산한다() {
    PageResponse<Integer> page = PageResponse.of(List.of(1, 2), 0, 10, 21);

    assertThat(page.totalPages()).isEqualTo(3);
    assertThat(page.totalElements()).isEqualTo(21);
  }

  @Test
  void 건수가_0이면_페이지_수도_0이다() {
    PageResponse<Integer> page = PageResponse.of(List.of(), 0, 10, 0);

    assertThat(page.totalPages()).isZero();
  }

  @Test
  void 페이지_크기가_0이하이면_예외를_던진다() {
    assertThatThrownBy(() -> PageResponse.of(List.of(), 0, 0, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
