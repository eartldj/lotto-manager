package com.starter.lotto.ticket;

import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import com.starter.lotto.constant.LottoRule;
import com.starter.lotto.constant.PrizeRank;
import com.starter.lotto.domain.LottoNumbers;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

  private static final String MSG_NOT_FOUND = "구매 이력 %d를 찾을 수 없습니다.";

  private final TicketMapper ticketMapper;
  private final ApplicationEventPublisher eventPublisher;

  public TicketService(TicketMapper ticketMapper, ApplicationEventPublisher eventPublisher) {
    this.ticketMapper = ticketMapper;
    this.eventPublisher = eventPublisher;
  }

  @Transactional
  public TicketView purchase(PurchaseRequest request) {
    List<LottoNumbers> games = request.games().stream().map(LottoNumbers::new).toList();
    TicketRow ticket = newTicket(request, games.size());
    ticketMapper.insertTicket(ticket);
    insertLines(ticket.getId(), games);
    eventPublisher.publishEvent(new TicketChangedEvent(request.drawNo()));
    return findView(ticket.getId(), request.drawNo());
  }

  @Transactional(readOnly = true)
  public List<TicketView> listByDraw(int drawNo) {
    List<TicketLineRow> lines = ticketMapper.findLinesByDrawNo(drawNo);
    Map<Long, List<TicketLineRow>> byTicket = lines.stream()
        .collect(Collectors.groupingBy(TicketLineRow::ticketId, LinkedHashMap::new, Collectors.toList()));
    return byTicket.values().stream().map(TicketService::toView).toList();
  }

  @Transactional
  public void delete(long ticketId) {
    if (ticketMapper.findTicketById(ticketId) == null) {
      throw new BusinessException(ErrorCode.NOT_FOUND, String.format(MSG_NOT_FOUND, ticketId));
    }
    ticketMapper.deleteTicket(ticketId);
  }

  private static TicketRow newTicket(PurchaseRequest request, int gameCount) {
    TicketRow ticket = new TicketRow();
    ticket.setDrawNo(request.drawNo());
    ticket.setSourceType(request.source() == null ? TicketSource.MANUAL.name() : request.source().name());
    ticket.setPurchaseDate(request.purchaseDate());
    ticket.setAmount(gameCount * LottoRule.GAME_PRICE);
    return ticket;
  }

  private void insertLines(long ticketId, List<LottoNumbers> games) {
    for (int i = 0; i < games.size(); i++) {
      List<Integer> v = games.get(i).values();
      ticketMapper.insertLine(new LineRow(ticketId, i + 1,
          v.get(0), v.get(1), v.get(2), v.get(3), v.get(4), v.get(5)));
    }
  }

  private TicketView findView(long ticketId, int drawNo) {
    return listByDraw(drawNo).stream()
        .filter(view -> view.id() == ticketId)
        .findFirst()
        .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_ERROR, String.format(MSG_NOT_FOUND, ticketId)));
  }

  private static TicketView toView(List<TicketLineRow> rows) {
    TicketLineRow first = rows.get(0);
    List<TicketView.GameView> games = rows.stream()
        .map(row -> new TicketView.GameView(row.lineNo(), numbersOf(row), rankName(row.prizeRank())))
        .toList();
    return new TicketView(first.ticketId(), first.drawNo(), first.sourceType(),
        first.purchaseDate(), first.amount(), games);
  }

  private static List<Integer> numbersOf(TicketLineRow row) {
    return List.of(row.n1(), row.n2(), row.n3(), row.n4(), row.n5(), row.n6());
  }

  private static String rankName(Integer rank) {
    return rank == null ? null : PrizeRank.fromRank(rank).name();
  }
}
