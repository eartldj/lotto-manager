package com.starter.common.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 로그인 실패 횟수를 세고, 기준을 넘으면 일정 시간 동안 로그인을 막는다.
 * 무차별 대입(brute force) 공격을 늦추기 위한 장치다. 메모리에만 두므로 재기동하면 초기화된다.
 */
public class LoginAttemptTracker {

  public static final int DEFAULT_MAX_FAILURES = 5;
  public static final Duration DEFAULT_LOCK_DURATION = Duration.ofMinutes(15);

  private final Clock clock;
  private final int maxFailures;
  private final Duration lockDuration;
  private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

  private record Attempt(int failures, Instant lockedUntil) {
  }

  public LoginAttemptTracker(Clock clock, int maxFailures, Duration lockDuration) {
    this.clock = clock;
    this.maxFailures = maxFailures;
    this.lockDuration = lockDuration;
  }

  public boolean isLocked(String username) {
    Attempt attempt = attempts.get(username);
    return attempt != null && attempt.lockedUntil() != null && clock.instant().isBefore(attempt.lockedUntil());
  }

  public void recordFailure(String username) {
    attempts.compute(username, (name, current) -> {
      Attempt base = isExpired(current) ? null : current;
      int failures = (base == null ? 0 : base.failures()) + 1;
      Instant lockedUntil = failures >= maxFailures ? clock.instant().plus(lockDuration) : null;
      return new Attempt(failures, lockedUntil);
    });
  }

  public void recordSuccess(String username) {
    attempts.remove(username);
  }

  // 잠금 기간이 지났으면 실패 횟수도 새로 센다
  private boolean isExpired(Attempt attempt) {
    return attempt != null && attempt.lockedUntil() != null && !clock.instant().isBefore(attempt.lockedUntil());
  }
}
