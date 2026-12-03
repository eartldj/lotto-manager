package com.starter.lotto.result;

import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import com.starter.lotto.constant.PrizeRank;
import com.starter.lotto.domain.LottoNumbers;
import com.starter.lotto.draw.DrawChangedEvent;
import com.starter.lotto.draw.LottoDraw;
import com.starter.lotto.draw.LottoDrawConverter;
import com.starter.lotto.draw.LottoDrawMapper;
import com.starter.lotto.draw.LottoDrawRow;
import com.starter.lotto.ticket.TicketChangedEvent;
import com.starter.lotto.ticket.TicketLineRow;
import com.starter.lotto.ticket.TicketMapper;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회차 또는 구매가 바뀌면 해당 회차의 모든 게임을 다시 판정한다.
 * 개인 규모 데이터라 전체 재계산이 단순하고 안전하다.
 */
@Service
public class ResultService {

  private static final String MSG_NOT_FOUND = "회차 %d를 찾을 수 없습니다.";
  private static final int BONUS_MATCHED = 1;
  private static final int BONUS_NOT_MATCHED = 0;

  private final ResultMapper resultMapper;
  private final LottoDrawMapper drawMapper;
  private final TicketMapper ticketMapper;

  public ResultService(ResultMapper resultMapper, LottoDrawMapper drawMapper, TicketMapper ticketMapper) {
    this.resultMapper = resultMapper;
    this.drawMapper = drawMapper;
    this.ticketMapper = ticketMapper;
  }

  @EventListener
  public void onDrawChanged(DrawChangedEvent event) {
    judgeDraw(event.drawNo());
  }

  @EventListener
  public void onTicketChanged(TicketChangedEvent event) {
    judgeDraw(event.drawNo());
  }

  /**
   * 기존 판정을 지우고 현재 당첨 번호 기준으로 다시 판정한다. 회차가 없으면 판정 결과만 지운다.
   */
  @Transactional
  public void judgeDraw(int drawNo) {
    resultMapper.deleteByDrawNo(drawNo);
    LottoDrawRow row = drawMapper.findByDrawNo(drawNo);
    if (row == null) {
      return;
    }
    LottoDraw draw = LottoDrawConverter.toDomain(row);
    ticketMapper.findLinesByDrawNo(drawNo).forEach(line -> saveJudgement(line, draw));
  }

  @Transactional(readOnly = true)
  public ResultSummary summarize(int drawNo) {
    if (drawMapper.findByDrawNo(drawNo) == null) {
      throw new BusinessException(ErrorCode.NOT_FOUND, String.format(MSG_NOT_FOUND, drawNo));
    }
    Map<PrizeRank, Long> counts = countsByRank(drawNo);
    long gameCount = counts.values().stream().mapToLong(Long::longValue).sum();
    long totalAmount = ticketMapper.sumAmountByDrawNo(drawNo);
    return new ResultSummary(drawNo, gameCount, totalAmount, counts);
  }

  private void saveJudgement(TicketLineRow line, LottoDraw draw) {
    LottoNumbers game = new LottoNumbers(
        List.of(line.n1(), line.n2(), line.n3(), line.n4(), line.n5(), line.n6()));
    JudgeResult judged = PrizeJudge.judge(game, draw.numbers(), draw.bonusNumber());
    resultMapper.insert(new ResultRow(
        line.lineId(),
        draw.drawNo(),
        judged.matchCount(),
        judged.bonusMatched() ? BONUS_MATCHED : BONUS_NOT_MATCHED,
        judged.rank().getRank()));
  }

  private Map<PrizeRank, Long> countsByRank(int drawNo) {
    Map<PrizeRank, Long> counts = new EnumMap<>(PrizeRank.class);
    for (PrizeRank rank : PrizeRank.values()) {
      counts.put(rank, 0L);
    }
    for (RankCountRow row : resultMapper.countByRank(drawNo)) {
      counts.put(PrizeRank.fromRank(row.prizeRank()), row.count());
    }
    return counts;
  }
}
