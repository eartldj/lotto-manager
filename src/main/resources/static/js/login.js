// 로그인 화면: 폼 값을 /login 으로 보내고, 성공하면 홈으로 이동한다.
$(function () {
  const ui = window.LottoUi
  const LOGIN_URL = '/login'
  const HOME_URL = '/'
  const MSG_FAILED = '로그인하지 못했습니다. 잠시 후 다시 시도하세요.'

  const $message = $('#login-message')

  function submitLogin(event) {
    event.preventDefault()
    ui.hideMessage($message)
    $.ajax({
      url: LOGIN_URL,
      method: 'POST',
      dataType: 'json',
      headers: ui.csrfHeaders(),
      data: {
        username: $('#login-username').val(),
        password: $('#login-password').val()
      }
    })
      .done(() => {
        window.location.href = HOME_URL
      })
      .fail(xhr => {
        const message = (xhr.responseJSON && xhr.responseJSON.message) || MSG_FAILED
        ui.showMessage($message, message, 'error')
      })
  }

  $('#login-form').on('submit', submitLogin)
})
