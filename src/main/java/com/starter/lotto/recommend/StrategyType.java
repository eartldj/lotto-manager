package com.starter.lotto.recommend;

/**
 * 추천 전략 종류. API 요청 값이자 DB에 저장하는 전략 이름이다.
 */
public enum StrategyType {
  FREQUENCY,
  COLD,
  BALANCED
}
