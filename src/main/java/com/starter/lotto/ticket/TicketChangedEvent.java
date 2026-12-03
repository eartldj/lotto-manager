package com.starter.lotto.ticket;

/**
 * 구매 이력이 추가되었음을 알린다. 당첨 판정 모듈이 받아 해당 회차를 재판정한다.
 */
public record TicketChangedEvent(int drawNo) {
}
