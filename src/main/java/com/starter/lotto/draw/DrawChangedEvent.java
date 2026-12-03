package com.starter.lotto.draw;

/**
 * 회차가 등록·수정·삭제되었음을 알린다.
 * 당첨 판정 모듈이 이 이벤트를 받아 재판정하므로 회차 모듈은 결과 모듈을 알 필요가 없다.
 */
public record DrawChangedEvent(int drawNo) {
}
