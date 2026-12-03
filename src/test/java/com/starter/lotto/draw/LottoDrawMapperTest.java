package com.starter.lotto.draw;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LottoDrawMapperTest {

  private static final int DRAW_NO = 1100;
  private static final LocalDate DRAW_DATE = LocalDate.of(2025, 1, 4);

  @Autowired
  private LottoDrawMapper lottoDrawMapper;

  @Test
  void 등록한_회차를_회차_번호로_조회할_수_있다() {
    lottoDrawMapper.insert(sampleRow(DRAW_NO, 1, 2, 3, 4, 5, 6, 7));

    LottoDrawRow found = lottoDrawMapper.findByDrawNo(DRAW_NO);

    assertThat(found).isNotNull();
    assertThat(found.drawDate()).isEqualTo(DRAW_DATE);
    assertThat(found.n6()).isEqualTo(6);
    assertThat(found.bonusNumber()).isEqualTo(7);
    assertThat(found.firstPrizeAmount()).isNull();
  }

  @Test
  void 회차를_수정하면_번호와_당첨금이_바뀐다() {
    lottoDrawMapper.insert(sampleRow(DRAW_NO, 1, 2, 3, 4, 5, 6, 7));
    LottoDrawRow changed = new LottoDrawRow(DRAW_NO, DRAW_DATE, 10, 11, 12, 13, 14, 15, 16, 2_000_000_000L, 9);

    int updated = lottoDrawMapper.update(changed);
    LottoDrawRow found = lottoDrawMapper.findByDrawNo(DRAW_NO);

    assertThat(updated).isEqualTo(1);
    assertThat(found.n1()).isEqualTo(10);
    assertThat(found.firstPrizeAmount()).isEqualTo(2_000_000_000L);
    assertThat(found.firstWinnerCount()).isEqualTo(9);
  }

  @Test
  void 회차를_삭제하면_조회되지_않는다() {
    lottoDrawMapper.insert(sampleRow(DRAW_NO, 1, 2, 3, 4, 5, 6, 7));

    lottoDrawMapper.deleteByDrawNo(DRAW_NO);

    assertThat(lottoDrawMapper.findByDrawNo(DRAW_NO)).isNull();
  }

  @Test
  void 전체_회차는_최신순으로_조회된다() {
    lottoDrawMapper.insert(sampleRow(DRAW_NO, 1, 2, 3, 4, 5, 6, 7));
    lottoDrawMapper.insert(sampleRow(DRAW_NO + 1, 1, 2, 3, 4, 5, 6, 8));

    assertThat(lottoDrawMapper.findAllDesc())
        .extracting(LottoDrawRow::drawNo)
        .containsSubsequence(DRAW_NO + 1, DRAW_NO);
  }

  @Test
  void 같은_회차_번호는_중복_등록할_수_없다() {
    lottoDrawMapper.insert(sampleRow(DRAW_NO, 1, 2, 3, 4, 5, 6, 7));

    assertThatThrownBy(() -> lottoDrawMapper.insert(sampleRow(DRAW_NO, 8, 9, 10, 11, 12, 13, 14)))
        .isInstanceOf(DataAccessException.class);
  }

  @Test
  void 번호가_45를_넘으면_DB가_거부한다() {
    assertThatThrownBy(() -> lottoDrawMapper.insert(sampleRow(DRAW_NO, 1, 2, 3, 4, 5, 6, 46)))
        .isInstanceOf(DataAccessException.class);
  }

  @Test
  void 번호가_오름차순이_아니면_DB가_거부한다() {
    assertThatThrownBy(() -> lottoDrawMapper.insert(sampleRow(DRAW_NO, 2, 1, 3, 4, 5, 6, 7)))
        .isInstanceOf(DataAccessException.class);
  }

  @Test
  void 보너스_번호가_당첨_번호와_같으면_DB가_거부한다() {
    assertThatThrownBy(() -> lottoDrawMapper.insert(sampleRow(DRAW_NO, 1, 2, 3, 4, 5, 6, 6)))
        .isInstanceOf(DataAccessException.class);
  }

  private LottoDrawRow sampleRow(int drawNo, int n1, int n2, int n3, int n4, int n5, int n6, int bonus) {
    return new LottoDrawRow(drawNo, DRAW_DATE, n1, n2, n3, n4, n5, n6, bonus, null, null);
  }
}
