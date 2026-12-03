// 공통 UI 모듈: API 호출, 메시지, 로또 공, 내비게이션, 다크 모드.
// 서버·사용자 값은 항상 .text() 로 넣어 HTML 주입(XSS)을 막는다.
window.LottoUi = (function ($) {
  const RULE = { GAME_SIZE: 6, MAX_GAMES: 5 }
  const API = {
    DRAWS: '/api/draws',
    TICKETS: '/api/tickets',
    STATS: '/api/stats',
    RECOMMENDATIONS: '/api/recommendations'
  }
  const NAV_ITEMS = [
    { href: '/draws.html', label: '회차' },
    { href: '/tickets.html', label: '구매' },
    { href: '/results.html', label: '당첨 결과' },
    { href: '/stats.html', label: '통계' },
    { href: '/recommend.html', label: '추천' }
  ]
  const HOME_PATH = '/'
  const INDEX_PATH = '/index.html'
  const BALL_COLOR_BY_MAX_NUMBER = [
    { maxNumber: 10, className: 'lotto-ball-yellow' },
    { maxNumber: 20, className: 'lotto-ball-blue' },
    { maxNumber: 30, className: 'lotto-ball-red' },
    { maxNumber: 40, className: 'lotto-ball-gray' },
    { maxNumber: 45, className: 'lotto-ball-green' }
  ]
  const RANK_LABELS = { FIRST: '1등', SECOND: '2등', THIRD: '3등', FOURTH: '4등', FIFTH: '5등', NONE: '낙첨' }
  const STRATEGY_LABELS = { FREQUENCY: '빈도형', COLD: '미출현형', BALANCED: '균형형' }
  const TONE_CLASSES = { success: 'text-primary', error: 'text-destructive', info: 'text-muted-foreground' }
  const ALL_TONE_CLASSES = 'text-primary text-destructive text-muted-foreground'
  const DARK_CLASS = 'dark'
  const THEME_STORAGE_KEY = 'lotto-theme'
  const THEME_DARK = 'dark'
  const DEFAULT_ERROR = '요청을 처리하지 못했습니다.'
  const NETWORK_ERROR = '서버에 연결할 수 없습니다.'
  const NO_CONNECTION_STATUS = 0
  const WON_LOCALE = 'ko-KR'
  const WON_UNIT = '원'
  const ISO_DATE_LENGTH = 10
  const MINUTE_MS = 60000
  // Spring Security 가 내려주는 CSRF 쿠키와, 상태 변경 요청에 되돌려 보낼 헤더 이름
  const CSRF_COOKIE = 'XSRF-TOKEN'
  const CSRF_HEADER = 'X-XSRF-TOKEN'
  const LOGIN_PAGE = '/login.html'
  const LOGOUT_URL = '/logout'
  const UNAUTHORIZED_STATUS = 401

  function messageOf(xhr) {
    if (xhr.status === NO_CONNECTION_STATUS) {
      return NETWORK_ERROR
    }
    return (xhr.responseJSON && xhr.responseJSON.message) || DEFAULT_ERROR
  }

  function readCookie(name) {
    const match = document.cookie.match(new RegExp('(?:^|; )' + name + '=([^;]*)'))
    return match ? decodeURIComponent(match[1]) : null
  }

  function csrfHeaders() {
    const token = readCookie(CSRF_COOKIE)
    return token ? { [CSRF_HEADER]: token } : {}
  }

  // 세션이 만료되면 로그인 화면으로 보낸다
  function handleFailure(xhr, deferred) {
    if (xhr.status === UNAUTHORIZED_STATUS) {
      window.location.href = LOGIN_PAGE
    }
    deferred.reject(messageOf(xhr))
  }

  // 응답의 data 를 풀고, 실패하면 사용자에게 보여줄 메시지로 reject 한다.
  function call(method, url, body) {
    const deferred = $.Deferred()
    const options = { url: url, method: method, dataType: 'json', headers: csrfHeaders() }
    if (body !== undefined) {
      options.contentType = 'application/json'
      options.data = JSON.stringify(body)
    }
    $.ajax(options)
      .done(res => deferred.resolve(res.data))
      .fail(xhr => handleFailure(xhr, deferred))
    return deferred.promise()
  }

  function upload(url, formData) {
    const deferred = $.Deferred()
    const options = {
      url: url,
      method: 'POST',
      data: formData,
      processData: false,
      contentType: false,
      dataType: 'json',
      headers: csrfHeaders()
    }
    $.ajax(options)
      .done(res => deferred.resolve(res.data))
      .fail(xhr => handleFailure(xhr, deferred))
    return deferred.promise()
  }

  function logout() {
    $.ajax({ url: LOGOUT_URL, method: 'POST', headers: csrfHeaders() })
      .always(() => {
        window.location.href = LOGIN_PAGE
      })
  }

  function showMessage($el, text, tone) {
    $el.removeClass(ALL_TONE_CLASSES + ' hidden')
      .addClass(TONE_CLASSES[tone || 'info'])
      .text(text)
  }

  function hideMessage($el) {
    $el.addClass('hidden').text('')
  }

  function ballClassOf(number) {
    const range = BALL_COLOR_BY_MAX_NUMBER.find(item => number <= item.maxNumber)
    return 'lotto-ball ' + (range ? range.className : BALL_COLOR_BY_MAX_NUMBER[0].className)
  }

  function renderBalls($container, numbers) {
    $container.empty()
    numbers.forEach(number => {
      $('<span>').addClass(ballClassOf(number)).text(number).appendTo($container)
    })
  }

  function formatWon(amount) {
    return Number(amount).toLocaleString(WON_LOCALE) + WON_UNIT
  }

  // 입력란의 번호 문자열("1, 8 14 21")을 숫자 배열로 바꾼다. 숫자가 아닌 문자는 구분자로 본다.
  function parseNumbers(text) {
    return String(text || '').split(/[^0-9]+/).filter(Boolean).map(Number)
  }

  // 한국 시각 기준 오늘 날짜(yyyy-MM-dd)
  function todayIso() {
    const local = new Date(Date.now() - new Date().getTimezoneOffset() * MINUTE_MS)
    return local.toISOString().slice(0, ISO_DATE_LENGTH)
  }

  function applyTheme() {
    if (window.localStorage.getItem(THEME_STORAGE_KEY) === THEME_DARK) {
      $('html').addClass(DARK_CLASS)
    }
  }

  function toggleTheme() {
    const isDark = $('html').toggleClass(DARK_CLASS).hasClass(DARK_CLASS)
    window.localStorage.setItem(THEME_STORAGE_KEY, isDark ? THEME_DARK : 'light')
  }

  function isCurrentPage(href) {
    const path = window.location.pathname === INDEX_PATH ? HOME_PATH : window.location.pathname
    return href === path
  }

  function renderNav($root) {
    const $inner = $('<div>').addClass('mx-auto flex max-w-5xl flex-wrap items-center gap-2 p-3')
    $('<a>').attr('href', HOME_PATH).addClass('mr-4 font-bold').text('Lotto Manager').appendTo($inner)
    NAV_ITEMS.forEach(item => {
      const variant = isCurrentPage(item.href) ? 'btn-primary' : 'btn-outline'
      $('<a>').attr('href', item.href).addClass('btn h-8 ' + variant).text(item.label).appendTo($inner)
    })
    $('<button>').attr('type', 'button').addClass('btn btn-outline ml-auto h-8')
      .text('다크 모드').on('click', toggleTheme).appendTo($inner)
    $('<button>').attr('type', 'button').addClass('btn btn-outline h-8')
      .text('로그아웃').on('click', logout).appendTo($inner)
    $root.empty().append($('<nav>').addClass('border-b bg-card').append($inner))
  }

  $(function () {
    applyTheme()
    renderNav($('#site-nav'))
  })

  return {
    RULE: RULE,
    API: API,
    RANK_LABELS: RANK_LABELS,
    STRATEGY_LABELS: STRATEGY_LABELS,
    call: call,
    upload: upload,
    showMessage: showMessage,
    hideMessage: hideMessage,
    renderBalls: renderBalls,
    formatWon: formatWon,
    parseNumbers: parseNumbers,
    todayIso: todayIso,
    csrfHeaders: csrfHeaders
  }
})(window.jQuery)
