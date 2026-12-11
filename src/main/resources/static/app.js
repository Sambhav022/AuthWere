const $ = (selector) => document.querySelector(selector);
const notice = $('#notice');
const panels = ['login-panel', 'register-panel', 'verify-panel', 'dashboard-panel'];

function showNotice(message, type = 'error') {
  notice.textContent = message;
  notice.className = `notice ${type}`;
  notice.hidden = false;
}

function showPanel(id) {
  panels.forEach((panel) => { const element = $(`#${panel}`); element.hidden = panel !== id; });
  notice.hidden = true;
}

async function request(path, options = {}) {
  const response = await fetch(`/api/auth${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
  });
  const body = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) throw new Error(body?.error || `Request failed (${response.status}). Check the application log.`);
  return body;
}

document.querySelectorAll('.tab').forEach((tab) => tab.addEventListener('click', () => {
  document.querySelectorAll('.tab').forEach((item) => item.classList.remove('active'));
  tab.classList.add('active');
  showPanel(tab.dataset.panel);
}));

$('#register-panel').addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(event.target));
  try {
    await request('/register', { method: 'POST', body: JSON.stringify(data) });
    $('#verify-email').textContent = data.email;
    $('#verify-panel [name="email"]').value = data.email;
    showPanel('verify-panel');
    showNotice('Verification code sent. Check your email.', 'success');
  } catch (error) { showNotice(error.message); }
});

$('#verify-panel').addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(event.target));
  try {
    await request('/verify', { method: 'POST', body: JSON.stringify(data) });
    showPanel('login-panel');
    $('.tab[data-panel="login-panel"]').click();
    showNotice('Email verified. You can now sign in.', 'success');
  } catch (error) { showNotice(error.message); }
});

$('#login-panel').addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(event.target));
  try {
    const result = await request('/login', { method: 'POST', body: JSON.stringify(data) });
    sessionStorage.setItem('auth_token', result.token);
    const user = await request('/me', { headers: { Authorization: `Bearer ${result.token}` } });
    $('#user-email').textContent = user.email;
    showPanel('dashboard-panel');
  } catch (error) { showNotice(error.message); }
});

$('#logout').addEventListener('click', async () => {
  const token = sessionStorage.getItem('auth_token');
  if (token) await request('/logout', { method: 'POST', headers: { Authorization: `Bearer ${token}` } }).catch(() => {});
  sessionStorage.removeItem('auth_token');
  $('.tab[data-panel="login-panel"]').click();
});

$('#back-to-register').addEventListener('click', () => $('.tab[data-panel="register-panel"]').click());
