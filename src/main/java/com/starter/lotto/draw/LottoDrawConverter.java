package com.starter.lotto.draw;

import com.starter.lotto.domain.LottoNumbers;
import java.util.List;

/**
 * DB 행(LottoDrawRow)과 도메인 객체(LottoDraw) 사이를 변환한다.
 */
public final class LottoDrawConverter {

  private LottoDrawConverter() {
  }

  public static LottoDraw toDomain(LottoDrawRow row) {
    LottoNumbers numbers = new LottoNumbers(
        List.of(row.n1(), row.n2(), row.n3(), row.n4(), row.n5(), row.n6()));
    return new LottoDraw(row.drawNo(), row.drawDate(), numbers, row.bonusNumber(),
        row.firstPrizeAmount(), row.firstWinnerCount());
  }

  public static LottoDrawRow toRow(LottoDraw draw) {
    List<Integer> values = draw.numbers().values();
    return new LottoDrawRow(draw.drawNo(), draw.drawDate(),
        values.get(0), values.get(1), values.get(2), values.get(3), values.get(4), values.get(5),
        draw.bonusNumber(), draw.firstPrizeAmount(), draw.firstWinnerCount());
  }
}
