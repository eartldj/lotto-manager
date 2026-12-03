// 회차 관리 화면: 등록·수정·삭제, CSV 가져오기.
$(function () {
  const ui = window.LottoUi
  const NO_VALUE = '-'
  const EDIT_BUTTON_CLASS = 'btn btn-outline h-8'
  const DELETE_BUTTON_CLASS = 'btn btn-destructive h-8'
  const EMPTY_TEXT = '등록된 회차가 없습니다.'
  const MSG_NUMBER_COUNT = '당첨 번호는 6개여야 합니다.'
  const MSG_CSV_EMPTY = 'CSV 파일을 선택하세요.'
  const MSG_SAVED = '저장되었습니다.'
  const MSG_DELETED = '삭제되었습니다.'
  const MSG_IMPORTED = '개 회차를 가져왔습니다.'
  const MSG_CONFIRM_DELETE = '회차 %d를 삭제할까요? 이 회차의 판정 결과도 함께 지워집니다.'

  const $message = $('#draw-message')
  const $csvMessage = $('#csv-message')
  const $rows = $('#draw-rows')
  let editingDrawNo = null

  function optionalNumber(selector) {
    const value = $(selector).val().trim()
    return value === '' ? null : Number(value)
  }

  function readForm() {
    return {
      drawNo: Number($('#draw-no').val()),
      drawDate: $('#draw-date').val(),
      numbers: ui.parseNumbers($('#draw-numbers').val()),
      bonusNumber: Number($('#draw-bonus').val()),
      firstPrizeAmount: optionalNumber('#draw-prize'),
      firstWinnerCount: optionalNumber('#draw-winners')
    }
  }

  function fillForm(draw) {
    editingDrawNo = draw.drawNo
    $('#draw-no').val(draw.drawNo).prop('readonly', true)
    $('#draw-date').val(draw.drawDate)
    $('#draw-numbers').val(draw.numbers.join(' '))
    $('#draw-bonus').val(draw.bonusNumber)
    $('#draw-prize').val(draw.firstPrizeAmount == null ? '' : draw.firstPrizeAmount)
    $('#draw-winners').val(draw.firstWinnerCount == null ? '' : draw.firstWinnerCount)
    $('#draw-submit').text('수정 저장')
  }

  function resetForm() {
    editingDrawNo = null
    $('#draw-form')[0].reset()
    $('#draw-no').prop('readonly', false)
    $('#draw-submit').text('등록')
    ui.hideMessage($message)
  }

  function buildRow(draw) {
    const $tr = $('<tr>').addClass('border-b last:border-0')
    $('<td>').addClass('py-2 pr-3 font-medium').text(draw.drawNo).appendTo($tr)
    $('<td>').addClass('py-2 pr-3').text(draw.drawDate).appendTo($tr)
    const $balls = $('<td>').addClass('py-2 pr-3').appendTo($tr)
    ui.renderBalls($balls, draw.numbers)
    $('<td>').addClass('py-2 pr-3').text(draw.bonusNumber).appendTo($tr)
    $('<td>').addClass('py-2 pr-3').text(draw.firstPrizeAmount == null ? NO_VALUE : ui.formatWon(draw.firstPrizeAmount)).appendTo($tr)
    $('<td>').addClass('py-2 pr-3').text(draw.firstWinnerCount == null ? NO_VALUE : draw.firstWinnerCount).appendTo($tr)
    const $actions = $('<td>').addClass('py-2 flex gap-2').appendTo($tr)
    $('<button>').attr('type', 'button').addClass(EDIT_BUTTON_CLASS).text('수정')
      .on('click', () => fillForm(draw)).appendTo($actions)
    $('<button>').attr('type', 'button').addClass(DELETE_BUTTON_CLASS).text('삭제')
      .on('click', () => removeDraw(draw.drawNo)).appendTo($actions)
    return $tr
  }

  function renderRows(draws) {
    $rows.empty()
    if (draws.length === 0) {
      $('<tr>').append($('<td>').addClass('py-4 text-muted-foreground').attr('colspan', 7).text(EMPTY_TEXT))
        .appendTo($rows)
      return
    }
    draws.forEach(draw => $rows.append(buildRow(draw)))
  }

  function loadDraws() {
    ui.call('GET', ui.API.DRAWS)
      .done(renderRows)
      .fail(msg => ui.showMessage($message, msg, 'error'))
  }

  function validateForm(form) {
    if (form.numbers.length !== ui.RULE.GAME_SIZE) {
      return MSG_NUMBER_COUNT
    }
    return null
  }

  function submitForm(event) {
    event.preventDefault()
    const form = readForm()
    const invalid = validateForm(form)
    if (invalid) {
      return ui.showMessage($message, invalid, 'error')
    }
    const request = editingDrawNo === null
      ? ui.call('POST', ui.API.DRAWS, form)
      : ui.call('PUT', ui.API.DRAWS + '/' + editingDrawNo, form)
    request
      .done(() => {
        ui.showMessage($message, MSG_SAVED, 'success')
        resetForm()
        loadDraws()
      })
      .fail(msg => ui.showMessage($message, msg, 'error'))
  }

  function removeDraw(drawNo) {
    if (!window.confirm(MSG_CONFIRM_DELETE.replace('%d', drawNo))) {
      return
    }
    ui.call('DELETE', ui.API.DRAWS + '/' + drawNo)
      .done(() => {
        ui.showMessage($message, MSG_DELETED, 'success')
        loadDraws()
      })
      .fail(msg => ui.showMessage($message, msg, 'error'))
  }

  function importCsv() {
    const file = $('#csv-file')[0].files[0]
    if (!file) {
      return ui.showMessage($csvMessage, MSG_CSV_EMPTY, 'error')
    }
    const formData = new FormData()
    formData.append('file', file)
    ui.upload(ui.API.DRAWS + '/import', formData)
      .done(count => {
        ui.showMessage($csvMessage, count + MSG_IMPORTED, 'success')
        loadDraws()
      })
      .fail(msg => ui.showMessage($csvMessage, msg, 'error'))
  }

  $('#draw-form').on('submit', submitForm)
  $('#draw-reset').on('click', resetForm)
  $('#csv-import').on('click', importCsv)
  loadDraws()
})
