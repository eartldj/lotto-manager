package com.starter.lotto.recommend;

import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import com.starter.lotto.constant.PrizeRank;
import com.starter.lotto.domain.LottoNumbers;
import com.starter.lotto.draw.LottoDraw;
import com.starter.lotto.draw.LottoDrawService;
import com.starter.lotto.result.JudgeResult;
import com.starter.lotto.result.PrizeJudge;
import com.starter.lotto.stats.NumberStatistics;
import com.starter.lotto.stats.StatsService;
import com.starter.lotto.ticket.TicketLineRow;
import com.starter.lotto.ticket.TicketMapper;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecommendService {

  private static final int MAX_ATTEMPTS = 1000;
  private static final int FIRST_DRAW_NO = 1;
  private static final String MSG_EXHAUSTED = "추천 조건을 만족하는 번호를 찾지 못했습니다.";

  private final Map<StrategyType, RecommendStrategy> strategies;
  private final StatsService statsService;
  private final LottoDrawService drawService;
  private final TicketMapper ticketMapper;
  private final RecommendationMapper recommendationMapper;

  public RecommendService(List<RecommendStrategy> strategyList, StatsService statsService,
      LottoDrawService drawService, TicketMapper ticketMapper, RecommendationMapper recommendationMapper) {
    this.strategies = toStrategyMap(strategyList);
    this.statsService = statsService;
    this.drawService = drawService;
    this.ticketMapper = ticketMapper;
    this.recommendationMapper = recommendationMapper;
  }

  @Transactional
  public RecommendationBatch recommend(RecommendRequest request) {
    RecommendStrategy strategy = strategies.get(request.strategy());
    int targetDrawNo = request.targetDrawNo() != null ? request.targetDrawNo() : nextDrawNo();
    long seed = request.seed() != null ? request.seed() : ThreadLocalRandom.current().nextLong();
    List<LottoNumbers> games = generateGames(strategy, request.gameCount(), new Random(seed),
        takenGames(targetDrawNo));
    games.forEach(game -> recommendationMapper.insert(toRow(targetDrawNo, strategy.type(), game)));
    return new RecommendationBatch(targetDrawNo, strategy.type(), seed,
        games.stream().map(LottoNumbers::values).toList());
  }

  @Transactional(readOnly = true)
  public List<RecommendationView> history(int targetDrawNo) {
    return recommendationMapper.findByTargetDrawNo(targetDrawNo).stream()
        .map(RecommendService::toView)
        .toList();
  }

  /**
   * 전략별로 추천 게임을 실제 당첨 번호와 비교한 결과를 모은다.
   */
  @Transactional(readOnly = true)
  public List<StrategyPerformance> performance() {
    Map<Integer, LottoDraw> draws = drawService.findAll().stream()
        .collect(Collectors.toMap(LottoDraw::drawNo, Function.identity()));
    Map<String, Map<PrizeRank, Long>> byStrategy = new LinkedHashMap<>();
    for (RecommendationRow row : recommendationMapper.findAll()) {
      LottoDraw draw = draws.get(row.targetDrawNo());
      if (draw != null) {
        recordJudgement(byStrategy, row, draw);
      }
    }
    return byStrategy.entrySet().stream()
        .map(entry -> new StrategyPerformance(entry.getKey(),
            entry.getValue().values().stream().mapToLong(Long::longValue).sum(),
            entry.getValue()))
        .toList();
  }

  private List<LottoNumbers> generateGames(RecommendStrategy strategy, int gameCount, Random random,
      Set<LottoNumbers> taken) {
    NumberStatistics stats = statsService.currentStatistics();
    List<LottoNumbers> games = new ArrayList<>();
    for (int i = 0; i < gameCount; i++) {
      LottoNumbers game = proposeUnique(strategy, stats, random, taken);
      taken.add(game);
      games.add(game);
    }
    return games;
  }

  private LottoNumbers proposeUnique(RecommendStrategy strategy, NumberStatistics stats, Random random,
      Set<LottoNumbers> taken) {
    for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
      LottoNumbers candidate = strategy.propose(stats, random);
      if (strategy.isAcceptable(candidate) && !taken.contains(candidate)) {
        return candidate;
      }
    }
    throw new BusinessException(ErrorCode.INTERNAL_ERROR, MSG_EXHAUSTED);
  }

  /**
   * 같은 회차에 이미 있는 구매·추천 번호는 다시 추천하지 않는다.
   */
  private Set<LottoNumbers> takenGames(int targetDrawNo) {
    Set<LottoNumbers> taken = new HashSet<>();
    for (TicketLineRow line : ticketMapper.findLinesByDrawNo(targetDrawNo)) {
      taken.add(new LottoNumbers(List.of(line.n1(), line.n2(), line.n3(), line.n4(), line.n5(), line.n6())));
    }
    for (RecommendationRow row : recommendationMapper.findByTargetDrawNo(targetDrawNo)) {
      taken.add(new LottoNumbers(List.of(row.n1(), row.n2(), row.n3(), row.n4(), row.n5(), row.n6())));
    }
    return taken;
  }

  private int nextDrawNo() {
    return drawService.findAll().stream()
        .mapToInt(LottoDraw::drawNo)
        .max()
        .orElse(FIRST_DRAW_NO - 1) + 1;
  }

  private static void recordJudgement(Map<String, Map<PrizeRank, Long>> byStrategy,
      RecommendationRow row, LottoDraw draw) {
    LottoNumbers game = new LottoNumbers(List.of(row.n1(), row.n2(), row.n3(), row.n4(), row.n5(), row.n6()));
    JudgeResult judged = PrizeJudge.judge(game, draw.numbers(), draw.bonusNumber());
    byStrategy.computeIfAbsent(row.strategy(), key -> emptyRankCounts())
        .merge(judged.rank(), 1L, Long::sum);
  }

  private static Map<PrizeRank, Long> emptyRankCounts() {
    Map<PrizeRank, Long> counts = new EnumMap<>(PrizeRank.class);
    for (PrizeRank rank : PrizeRank.values()) {
      counts.put(rank, 0L);
    }
    return counts;
  }

  private static RecommendationRow toRow(int targetDrawNo, StrategyType type, LottoNumbers game) {
    List<Integer> v = game.values();
    return new RecommendationRow(null, targetDrawNo, type.name(),
        v.get(0), v.get(1), v.get(2), v.get(3), v.get(4), v.get(5));
  }

  private static RecommendationView toView(RecommendationRow row) {
    return new RecommendationView(row.id(), row.targetDrawNo(), row.strategy(),
        List.of(row.n1(), row.n2(), row.n3(), row.n4(), row.n5(), row.n6()));
  }

  private static Map<StrategyType, RecommendStrategy> toStrategyMap(List<RecommendStrategy> strategyList) {
    Map<StrategyType, RecommendStrategy> map = new EnumMap<>(StrategyType.class);
    for (RecommendStrategy strategy : strategyList) {
      map.put(strategy.type(), strategy);
    }
    return map;
  }
}
