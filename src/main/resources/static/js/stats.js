// 번호 통계 화면: 핫·콜드 번호, 번호별 표, 분포 막대 그래프.
$(function () {
  const ui = window.LottoUi
  const BAR_CLASS = 'h-2 rounded-full bg-primary'
  const BAR_MIN_PERCENT = 0
  const PERCENT = 100
  const DECIMAL_DIGITS = 1
  const MSG_EMPTY = '회차가 없습니다. 회차를 먼저 등록하세요.'
  const MSG_LOAD_FAILED = '통계를 불러오지 못했습니다.'
  const LABEL_ODD = '홀수 %d개'
  const TEXT_SUMMARY = '총 %d회차 · 최근 %d회 기준'
  const TEXT_SUM = '합계 최소 %d · 최대 %d · 평균 %s'

  const $message = $('#stats-message')

  function fill(template, ...values) {
    let index = 0
    return template.replace(/%[ds]/g, () => values[index++])
  }

  function renderNumberGrid(numbers) {
    const $grid = $('#number-grid').empty()
    numbers.forEach(item => {
      const $cell = $('<div>').addClass('card space-y-1 p-2 text-center text-xs')
      ui.renderBalls($('<div>').addClass('flex justify-center').appendTo($cell), [item.number])
      $('<div>').addClass('text-muted-foreground').text('출현 ' + item.frequency).appendTo($cell)
      $('<div>').addClass('text-muted-foreground').text('최근 ' + item.recentFrequency).appendTo($cell)
      $('<div>').addClass('text-muted-foreground').text('미출현 ' + item.gap).appendTo($cell)
      $grid.append($cell)
    })
  }

  function renderBars($container, entries) {
    $container.empty()
    const max = Math.max(BAR_MIN_PERCENT, ...entries.map(entry => entry.count))
    entries.forEach(entry => {
      const $row = $('<div>').addClass('flex items-center gap-3').appendTo($container)
      $('<span>').addClass('w-24 shrink-0').text(entry.label).appendTo($row)
      const $track = $('<div>').addClass('flex-1 rounded-full bg-muted').appendTo($row)
      const width = max === 0 ? BAR_MIN_PERCENT : (entry.count / max) * PERCENT
      $('<div>').addClass(BAR_CLASS).css('width', width + '%').appendTo($track)
      $('<span>').addClass('w-8 text-right').text(entry.count).appendTo($row)
    })
  }

  function toEntries(histogram, labelOf) {
    return Object.keys(histogram).map(key => ({ label: labelOf(key), count: histogram[key] }))
  }

  function renderStats(stats) {
    if (stats.totalDraws === 0) {
      ui.showMessage($message, MSG_EMPTY, 'info')
    } else {
      ui.hideMessage($message)
    }
    $('#stats-summary').text(fill(TEXT_SUMMARY, stats.totalDraws, stats.recentWindow))
    ui.renderBalls($('#hot-balls'), stats.hot)
    ui.renderBalls($('#cold-balls'), stats.cold)
    renderNumberGrid(stats.numbers)
    renderBars($('#odd-bars'), toEntries(stats.oddCountHistogram, key => fill(LABEL_ODD, key)))
    renderBars($('#range-bars'), toEntries(stats.rangeHistogram, key => key))
    $('#sum-info').text(fill(TEXT_SUM, stats.sumMin, stats.sumMax, Number(stats.sumAverage).toFixed(DECIMAL_DIGITS)))
  }

  function loadStats() {
    const windowValue = $('#stats-window').val()
    const query = windowValue ? '?window=' + encodeURIComponent(windowValue) : ''
    ui.call('GET', ui.API.STATS + query)
      .done(renderStats)
      .fail(msg => ui.showMessage($message, msg || MSG_LOAD_FAILED, 'error'))
  }

  $('#stats-load').on('click', loadStats)
  loadStats()
})
