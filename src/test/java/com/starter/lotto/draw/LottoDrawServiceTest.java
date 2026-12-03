package com.starter.lotto.draw;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LottoDrawServiceTest {

  private static final LocalDate DATE = LocalDate.of(2025, 2, 1);

  @Autowired
  private LottoDrawService drawService;

  @Test
  void 회차를_등록하고_조회할_수_있다() {
    drawService.register(request(2001, 1, 2, 3, 4, 5, 6, 7));

    LottoDraw found = drawService.findOne(2001);

    assertThat(found.numbers().values()).containsExactly(1, 2, 3, 4, 5, 6);
    assertThat(found.bonusNumber()).isEqualTo(7);
  }

  @Test
  void 이미_있는_회차를_다시_등록하면_중복_오류가_난다() {
    drawService.register(request(2002, 1, 2, 3, 4, 5, 6, 7));

    assertErrorCode(() -> drawService.register(request(2002, 8, 9, 10, 11, 12, 13, 14)),
        ErrorCode.DUPLICATE_RESOURCE);
  }

  @Test
  void 경로와_본문의_회차_번호가_다르면_수정을_거부한다() {
    drawService.register(request(2003, 1, 2, 3, 4, 5, 6, 7));

    assertErrorCode(() -> drawService.update(2003, request(2004, 1, 2, 3, 4, 5, 6, 7)),
        ErrorCode.INVALID_INPUT);
  }

  @Test
  void 없는_회차를_삭제하려면_NOT_FOUND다() {
    assertErrorCode(() -> drawService.delete(9999), ErrorCode.NOT_FOUND);
  }

  @Test
  void CSV_가져오기는_여러_회차를_한번에_저장한다() {
    String csv = "draw_no,draw_date,n1,n2,n3,n4,n5,n6,bonus\n"
        + "2010,2025-03-01,1,2,3,4,5,6,7\n"
        + "2011,2025-03-08,10,20,30,40,41,42,43\n";

    int count = drawService.importCsv(csv);

    assertThat(count).isEqualTo(2);
    assertThat(drawService.findOne(2011).bonusNumber()).isEqualTo(43);
  }

  @Test
  void CSV_안에_같은_회차가_두_번_있으면_전부_거부한다() {
    String csv = "2020,2025-03-01,1,2,3,4,5,6,7\n"
        + "2020,2025-03-08,10,20,30,40,41,42,43\n";

    assertErrorCode(() -> drawService.importCsv(csv), ErrorCode.INVALID_INPUT);
    assertNotFound(2020);
  }

  @Test
  void CSV에_이미_등록된_회차가_있으면_다른_행도_저장하지_않는다() {
    drawService.register(request(2030, 1, 2, 3, 4, 5, 6, 7));
    String csv = "2031,2025-03-01,1,2,3,4,5,6,7\n"
        + "2030,2025-03-08,10,20,30,40,41,42,43\n";

    assertErrorCode(() -> drawService.importCsv(csv), ErrorCode.DUPLICATE_RESOURCE);
    assertNotFound(2031);
  }

  @Test
  void 보너스가_당첨_번호와_겹치면_등록을_거부한다() {
    assertErrorCode(() -> drawService.register(request(2040, 1, 2, 3, 4, 5, 6, 6)),
        ErrorCode.INVALID_INPUT);
  }

  private void assertErrorCode(Runnable action, ErrorCode expected) {
    assertThatThrownBy(action::run)
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(expected);
  }

  private void assertNotFound(int drawNo) {
    assertErrorCode(() -> drawService.findOne(drawNo), ErrorCode.NOT_FOUND);
  }

  private static DrawRequest request(int drawNo, int n1, int n2, int n3, int n4, int n5, int n6, int bonus) {
    return new DrawRequest(drawNo, DATE, List.of(n1, n2, n3, n4, n5, n6), bonus, null, null);
  }
}
