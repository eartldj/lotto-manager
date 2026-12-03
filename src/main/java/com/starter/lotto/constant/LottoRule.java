package com.starter.lotto.constant;

/**
 * 로또 규칙 상수. 매직 넘버를 코드 곳곳에 두지 않기 위해 한 곳에 모은다.
 */
public final class LottoRule {

  public static final int MIN_NUMBER = 1;
  public static final int MAX_NUMBER = 45;
  public static final int NUMBERS_PER_GAME = 6;
  public static final int MAX_GAMES_PER_TICKET = 5;
  public static final int GAME_PRICE = 1000;

  /** "최근 흐름" 통계에서 기본으로 보는 최근 회차 수 */
  public static final int RECENT_DRAW_WINDOW = 20;

  private LottoRule() {
  }
}
