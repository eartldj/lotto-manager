// 구매 관리 화면: 구매 등록, 회차별 이력 조회, 구매 삭제.
$(function () {
  const ui = window.LottoUi
  const SOURCE_MANUAL = 'MANUAL'
  const GAME_SEPARATOR = /\r?\n/
  const BUTTON_DELETE = 'btn btn-destructive h-8'
  const BADGE_RANK = 'badge badge-secondary'
  const BADGE_NONE = 'badge'
  const RANK_NONE = 'NONE'
  const MSG_NO_GAMES = '게임 번호를 한 줄 이상 입력하세요.'
  const MSG_TOO_MANY_GAMES = '한 번에 최대 %d게임까지 등록할 수 있습니다.'
  const MSG_REGISTERED = '구매가 등록되었습니다. 금액: '
  const MSG_DELETED = '구매를 삭제했습니다.'
  const MSG_CONFIRM_DELETE = '이 구매 이력을 삭제할까요?'
  const MSG_EMPTY_LIST = '이 회차에 등록된 구매가 없습니다.'
  const MSG_NO_DRAW = '회차 번호를 입력하세요.'
  const MSG_UNJUDGED = '미판정'

  const $message = $('#ticket-message')
  const $listMessage = $('#list-message')
  const $list = $('#ticket-list')

  function parseGames(text) {
    return text.split(GAME_SEPARATOR)
      .map(line => ui.parseNumbers(line))
      .filter(numbers => numbers.length > 0)
  }

  function readForm() {
    return {
      drawNo: Number($('#ticket-draw').val()),
      purchaseDate: $('#ticket-date').val(),
      games: parseGames($('#ticket-games').val()),
      source: SOURCE_MANUAL
    }
  }

  function validateForm(form) {
    if (form.games.length === 0) {
      return MSG_NO_GAMES
    }
    if (form.games.length > ui.RULE.MAX_GAMES) {
      return MSG_TOO_MANY_GAMES.replace('%d', ui.RULE.MAX_GAMES)
    }
    return null
  }

  function rankBadge(rank) {
    if (rank === null) {
      return $('<span>').addClass(BADGE_NONE).text(MSG_UNJUDGED)
    }
    const variant = rank === RANK_NONE ? BADGE_NONE : BADGE_RANK
    return $('<span>').addClass(variant).text(ui.RANK_LABELS[rank])
  }

  function buildGame(game) {
    const $row = $('<div>').addClass('flex flex-wrap items-center gap-3')
    $('<span>').addClass('w-12 text-sm text-muted-foreground').text(game.lineNo + '게임').appendTo($row)
    ui.renderBalls($('<div>').addClass('flex gap-2').appendTo($row), game.numbers)
    rankBadge(game.rank).appendTo($row)
    return $row
  }

  function buildTicket(ticket) {
    const $card = $('<div>').addClass('card space-y-3 p-4')
    const $header = $('<div>').addClass('flex flex-wrap items-center justify-between gap-2').appendTo($card)
    const $info = $('<div>').addClass('flex flex-wrap items-center gap-2 text-sm').appendTo($header)
    $('<span>').addClass('font-medium').text('구매 #' + ticket.id).appendTo($info)
    $('<span>').addClass('text-muted-foreground').text(ticket.purchaseDate).appendTo($info)
    $('<span>').addClass('badge badge-secondary').text(ticket.sourceType).appendTo($info)
    $('<span>').addClass('text-muted-foreground').text(ui.formatWon(ticket.amount)).appendTo($info)
    $('<button>').attr('type', 'button').addClass(BUTTON_DELETE).text('삭제')
      .on('click', () => removeTicket(ticket.id)).appendTo($header)
    ticket.games.forEach(game => buildGame(game).appendTo($card))
    return $card
  }

  function renderTickets(tickets) {
    $list.empty()
    if (tickets.length === 0) {
      ui.showMessage($listMessage, MSG_EMPTY_LIST, 'info')
      return
    }
    ui.hideMessage($listMessage)
    tickets.forEach(ticket => $list.append(buildTicket(ticket)))
  }

  function loadTickets() {
    const drawNo = $('#list-draw').val()
    if (!drawNo) {
      return ui.showMessage($listMessage, MSG_NO_DRAW, 'error')
    }
    ui.call('GET', ui.API.TICKETS + '?drawNo=' + encodeURIComponent(drawNo))
      .done(renderTickets)
      .fail(msg => ui.showMessage($listMessage, msg, 'error'))
  }

  function submitTicket(event) {
    event.preventDefault()
    const form = readForm()
    const invalid = validateForm(form)
    if (invalid) {
      return ui.showMessage($message, invalid, 'error')
    }
    ui.call('POST', ui.API.TICKETS, form)
      .done(ticket => {
        ui.showMessage($message, MSG_REGISTERED + ui.formatWon(ticket.amount), 'success')
        $('#ticket-games').val('')
        $('#list-draw').val(form.drawNo)
        loadTickets()
      })
      .fail(msg => ui.showMessage($message, msg, 'error'))
  }

  function removeTicket(ticketId) {
    if (!window.confirm(MSG_CONFIRM_DELETE)) {
      return
    }
    ui.call('DELETE', ui.API.TICKETS + '/' + ticketId)
      .done(() => {
        ui.showMessage($listMessage, MSG_DELETED, 'success')
        loadTickets()
      })
      .fail(msg => ui.showMessage($listMessage, msg, 'error'))
  }

  $('#ticket-date').val(ui.todayIso())
  $('#ticket-form').on('submit', submitTicket)
  $('#list-load').on('click', loadTickets)
})
