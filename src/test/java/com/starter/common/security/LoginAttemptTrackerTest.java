package com.starter.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class LoginAttemptTrackerTest {

  private static final int MAX_FAILURES = 3;
  private static final Duration LOCK = Duration.ofMinutes(15);
  private static final String USER = "admin";

  private final MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
  private final LoginAttemptTracker tracker = new LoginAttemptTracker(clock, MAX_FAILURES, LOCK);

  @Test
  void 기준_횟수에_도달하면_잠긴다() {
    failTimes(MAX_FAILURES - 1);
    assertThat(tracker.isLocked(USER)).isFalse();

    tracker.recordFailure(USER);
    assertThat(tracker.isLocked(USER)).isTrue();
  }

  @Test
  void 잠금_기간이_지나면_다시_풀리고_실패_횟수도_새로_센다() {
    failTimes(MAX_FAILURES);
    clock.advance(LOCK.plusSeconds(1));

    assertThat(tracker.isLocked(USER)).isFalse();
    tracker.recordFailure(USER);
    assertThat(tracker.isLocked(USER)).isFalse();
  }

  @Test
  void 성공하면_실패_횟수가_초기화된다() {
    failTimes(MAX_FAILURES - 1);
    tracker.recordSuccess(USER);

    failTimes(MAX_FAILURES - 1);
    assertThat(tracker.isLocked(USER)).isFalse();
  }

  private void failTimes(int times) {
    for (int i = 0; i < times; i++) {
      tracker.recordFailure(USER);
    }
  }

  /** 테스트에서 시간을 직접 옮기기 위한 가변 시계 */
  private static final class MutableClock extends Clock {

    private Instant now;

    MutableClock(Instant start) {
      this.now = start;
    }

    void advance(Duration duration) {
      now = now.plus(duration);
    }

    @Override
    public ZoneOffset getZone() {
      return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(java.time.ZoneId zone) {
      return this;
    }

    @Override
    public Instant instant() {
      return now;
    }
  }
}
