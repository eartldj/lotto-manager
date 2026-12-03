// 당첨 결과 화면: 회차 선택 후 등수별 집계를 보여준다.
$(function () {
  const ui = window.LottoUi
  const RANK_ORDER = ['FIRST', 'SECOND', 'THIRD', 'FOURTH', 'FIFTH', 'NONE']
  const WON_RANKS = ['FIRST', 'SECOND', 'THIRD', 'FOURTH', 'FIFTH']
  const EMPTY_VALUE = '-'
  const MSG_NO_DRAW = '등록된 회차가 없습니다. 회차를 먼저 등록하세요.'

  const $message = $('#result-message')
  const $select = $('#result-draw')

  function countOf(rankCounts, rank) {
    return rankCounts[rank] || 0
  }

  function renderSummary(summary) {
    const won = WON_RANKS.reduce((sum, rank) => sum + countOf(summary.rankCounts, rank), 0)
    $('#summary-games').text(summary.gameCount)
    $('#summary-amount').text(ui.formatWon(summary.totalAmount))
    $('#summary-won').text(won)
    const $rows = $('#rank-rows').empty()
    RANK_ORDER.forEach(rank => {
      const $tr = $('<tr>').addClass('border-b last:border-0')
      $('<td>').addClass('py-2 pr-3').text(ui.RANK_LABELS[rank]).appendTo($tr)
      $('<td>').addClass('py-2').text(countOf(summary.rankCounts, rank)).appendTo($tr)
      $rows.append($tr)
    })
  }

  function resetSummary() {
    $('#summary-games, #summary-amount, #summary-won').text(EMPTY_VALUE)
    $('#rank-rows').empty()
  }

  function loadSummary() {
    const drawNo = $select.val()
    if (!drawNo) {
      return
    }
    ui.call('GET', ui.API.DRAWS + '/' + drawNo + '/result')
      .done(summary => {
        ui.hideMessage($message)
        renderSummary(summary)
      })
      .fail(msg => {
        resetSummary()
        ui.showMessage($message, msg, 'error')
      })
  }

  function fillDrawOptions(draws) {
    $select.empty()
    if (draws.length === 0) {
      ui.showMessage($message, MSG_NO_DRAW, 'info')
      return
    }
    draws.forEach(draw => {
      $('<option>').val(draw.drawNo).text('회차 ' + draw.drawNo + ' (' + draw.drawDate + ')').appendTo($select)
    })
    loadSummary()
  }

  ui.call('GET', ui.API.DRAWS)
    .done(fillDrawOptions)
    .fail(msg => ui.showMessage($message, msg, 'error'))

  $('#result-load').on('click', loadSummary)
  $select.on('change', loadSummary)
})
