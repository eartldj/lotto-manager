// 추천 화면: 번호 추천, 추천 번호 구매 등록, 회차별 이력, 전략별 성과.
$(function () {
  const ui = window.LottoUi
  const SOURCE_RECOMMEND = 'RECOMMEND'
  const PERF_RANK_ORDER = ['FIRST', 'SECOND', 'THIRD', 'FOURTH', 'FIFTH', 'NONE']
  const BADGE_CLASS = 'badge badge-secondary'
  const EMPTY_TEXT = '추천 이력이 없습니다.'
  const MSG_NO_TARGET = '회차 번호를 입력하세요.'
  const MSG_PURCHASED = '추천 번호를 구매 등록했습니다. 금액: '
  const MSG_NO_BATCH = '먼저 추천을 받으세요.'
  const TEXT_META = '대상 회차 %d · 전략 %s · 시드 %d'

  let currentBatch = null

  const $message = $('#rec-message')
  const $buyMessage = $('#rec-buy-message')
  const $histMessage = $('#hist-message')
  const $perfMessage = $('#perf-message')

  function fill(template, ...values) {
    let index = 0
    return template.replace(/%[ds]/g, () => values[index++])
  }

  function readForm() {
    const body = {
      strategy: $('#rec-strategy').val(),
      gameCount: Number($('#rec-count').val())
    }
    const target = $('#rec-target').val()
    const seed = $('#rec-seed').val()
    if (target) {
      body.targetDrawNo = Number(target)
    }
    if (seed) {
      body.seed = Number(seed)
    }
    return body
  }

  function renderGames($container, games) {
    $container.empty()
    games.forEach((numbers, index) => {
      const $row = $('<div>').addClass('flex flex-wrap items-center gap-3')
      $('<span>').addClass('w-12 text-sm text-muted-foreground').text((index + 1) + '게임').appendTo($row)
      ui.renderBalls($('<div>').addClass('flex gap-2').appendTo($row), numbers)
      $container.append($row)
    })
  }

  function renderBatch(batch) {
    currentBatch = batch
    $('#rec-result').removeClass('hidden')
    $('#rec-meta').text(fill(TEXT_META, batch.targetDrawNo, ui.STRATEGY_LABELS[batch.strategy], batch.seed))
    renderGames($('#rec-games'), batch.games)
    ui.hideMessage($buyMessage)
  }

  function recommend(event) {
    event.preventDefault()
    ui.call('POST', ui.API.RECOMMENDATIONS, readForm())
      .done(batch => {
        ui.hideMessage($message)
        renderBatch(batch)
      })
      .fail(msg => ui.showMessage($message, msg, 'error'))
  }

  function purchaseCurrent() {
    if (currentBatch === null) {
      return ui.showMessage($buyMessage, MSG_NO_BATCH, 'error')
    }
    const body = {
      drawNo: currentBatch.targetDrawNo,
      purchaseDate: ui.todayIso(),
      games: currentBatch.games,
      source: SOURCE_RECOMMEND
    }
    ui.call('POST', ui.API.TICKETS, body)
      .done(ticket => ui.showMessage($buyMessage, MSG_PURCHASED + ui.formatWon(ticket.amount), 'success'))
      .fail(msg => ui.showMessage($buyMessage, msg, 'error'))
  }

  function renderHistory(items) {
    const $list = $('#hist-list').empty()
    if (items.length === 0) {
      return $list.append($('<p>').addClass('text-sm text-muted-foreground').text(EMPTY_TEXT))
    }
    items.forEach((item, index) => {
      const $card = $('<div>').addClass('card flex flex-wrap items-center gap-3 p-4')
      $('<span>').addClass('w-12 text-sm text-muted-foreground').text((index + 1) + '번').appendTo($card)
      $('<span>').addClass(BADGE_CLASS).text(ui.STRATEGY_LABELS[item.strategy]).appendTo($card)
      ui.renderBalls($('<div>').addClass('flex gap-2').appendTo($card), item.numbers)
      $list.append($card)
    })
  }

  function loadHistory() {
    const target = $('#hist-target').val()
    if (!target) {
      return ui.showMessage($histMessage, MSG_NO_TARGET, 'error')
    }
    ui.call('GET', ui.API.RECOMMENDATIONS + '?targetDrawNo=' + encodeURIComponent(target))
      .done(items => {
        ui.hideMessage($histMessage)
        renderHistory(items)
      })
      .fail(msg => ui.showMessage($histMessage, msg, 'error'))
  }

  function performanceCell(rankCounts, rank) {
    return rankCounts[rank] || 0
  }

  function renderPerformance(rows) {
    const $body = $('#perf-rows').empty()
    if (rows.length === 0) {
      return $body.append($('<tr>').append($('<td>').addClass('py-3 text-muted-foreground').attr('colspan', 8).text(EMPTY_TEXT)))
    }
    rows.forEach(row => {
      const $tr = $('<tr>').addClass('border-b last:border-0')
      $('<td>').addClass('py-2 pr-3').text(ui.STRATEGY_LABELS[row.strategy]).appendTo($tr)
      $('<td>').addClass('py-2 pr-3').text(row.gameCount).appendTo($tr)
      PERF_RANK_ORDER.forEach(rank => {
        $('<td>').addClass('py-2 pr-3').text(performanceCell(row.rankCounts, rank)).appendTo($tr)
      })
      $body.append($tr)
    })
  }

  function loadPerformance() {
    ui.call('GET', ui.API.RECOMMENDATIONS + '/performance')
      .done(rows => {
        ui.hideMessage($perfMessage)
        renderPerformance(rows)
      })
      .fail(msg => ui.showMessage($perfMessage, msg, 'error'))
  }

  $('#rec-form').on('submit', recommend)
  $('#rec-buy').on('click', purchaseCurrent)
  $('#hist-load').on('click', loadHistory)
  $('#perf-load').on('click', loadPerformance)
  loadPerformance()
})
