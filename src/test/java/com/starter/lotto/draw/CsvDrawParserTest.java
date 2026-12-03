package com.starter.lotto.draw;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.starter.common.exception.BusinessException;
import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class CsvDrawParserTest {

  private static final String HEADER = "draw_no,draw_date,n1,n2,n3,n4,n5,n6,bonus,first_prize,first_winners";

  @Test
  void 헤더와_BOM이_있어도_데이터_행을_파싱한다() {
    String csv = "﻿" + HEADER + "\n"
        + "1100,2025-01-04,1,8,14,21,33,45,7,2000000000,9\n";

    var requests = CsvDrawParser.parse(csv);

    assertThat(requests).hasSize(1);
    DrawRequest request = requests.get(0);
    assertThat(request.drawNo()).isEqualTo(1100);
    assertThat(request.drawDate()).isEqualTo(LocalDate.of(2025, 1, 4));
    assertThat(request.numbers()).containsExactly(1, 8, 14, 21, 33, 45);
    assertThat(request.bonusNumber()).isEqualTo(7);
    assertThat(request.firstPrizeAmount()).isEqualTo(2_000_000_000L);
    assertThat(request.firstWinnerCount()).isEqualTo(9);
  }

  @Test
  void 선택_열이_비어_있으면_null로_둔다() {
    String csv = "1100,2025-01-04,1,8,14,21,33,45,7,,";

    DrawRequest request = CsvDrawParser.parse(csv).get(0);

    assertThat(request.firstPrizeAmount()).isNull();
    assertThat(request.firstWinnerCount()).isNull();
  }

  @Test
  void 헤더가_없으면_첫_행도_데이터로_읽는다() {
    String csv = "1100,2025-01-04,1,8,14,21,33,45,7\n";

    assertThat(CsvDrawParser.parse(csv)).hasSize(1);
  }

  @Test
  void 빈_줄은_무시한다() {
    String csv = HEADER + "\n\n1100,2025-01-04,1,8,14,21,33,45,7\n\n";

    assertThat(CsvDrawParser.parse(csv)).hasSize(1);
  }

  @Test
  void 날짜_형식이_틀리면_행_번호와_함께_실패한다() {
    String csv = HEADER + "\n1100,2025/01/04,1,8,14,21,33,45,7\n";

    assertThatThrownBy(() -> CsvDrawParser.parse(csv))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("1행");
  }

  @Test
  void 숫자_칸에_문자가_있으면_실패한다() {
    String csv = "1100,2025-01-04,1,8,abc,21,33,45,7\n";

    assertThatThrownBy(() -> CsvDrawParser.parse(csv))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void 열_개수가_부족하면_실패한다() {
    String csv = "1100,2025-01-04,1,8,14\n";

    assertThatThrownBy(() -> CsvDrawParser.parse(csv))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("열 개수");
  }

  @Test
  void 최대_행_수를_넘으면_실패한다() {
    String rows = IntStream.rangeClosed(1, 1001)
        .mapToObj(i -> i + ",2025-01-04,1,8,14,21,33,45,7")
        .collect(Collectors.joining("\n"));

    assertThatThrownBy(() -> CsvDrawParser.parse(rows))
        .isInstanceOf(BusinessException.class);
  }
}
