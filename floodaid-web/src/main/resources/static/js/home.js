const $ = (id) => document.getElementById(id);
const notice = $('authNotice');
function showNotice(message, type='info') { notice.textContent = message; notice.className = `notice ${type}`; notice.hidden = false; }
function clearNotice() { notice.hidden = true; notice.textContent = ''; notice.className = 'notice'; }
function setAuthTab(tab) {
  const login = tab === 'login';
  $('loginForm').hidden = !login;
  $('registerForm').hidden = login;
  $('loginTab').classList.toggle('active', login);
  $('registerTab').classList.toggle('active', !login);
  $('loginTab').setAttribute('aria-selected', String(login));
  $('registerTab').setAttribute('aria-selected', String(!login));
  clearNotice();
}
$('loginTab').addEventListener('click', () => setAuthTab('login'));
$('registerTab').addEventListener('click', () => setAuthTab('register'));
$('regRole').addEventListener('change', () => {
  const medical = $('regRole').value === 'MEDICAL_VOLUNTEER';
  $('specializationWrap').hidden = !medical;
  $('regSpec').required = medical;
});
$('loginForm').addEventListener('submit', async (event) => {
  event.preventDefault(); clearNotice();
  const button = $('loginForm').querySelector('button[type="submit"]');
  button.disabled = true; button.textContent = 'Signing in…';
  try {
    const result = await apiPost('/auth/login', { username: $('loginUser').value.trim(), password: $('loginPass').value });
    if (!result.ok) { showNotice(result.error || 'Unable to sign in.', 'error'); return; }
    localStorage.setItem('floodaid_user', JSON.stringify(result));
    if (result.role === 'ADMIN') location.href = '/admin.html';
    else if (result.role.includes('VOLUNTEER')) location.href = '/volunteer.html';
    else location.href = '/victim.html';
  } catch (error) { showNotice(error.message || 'A network error occurred.', 'error'); }
  finally { button.disabled = false; button.innerHTML = 'Sign in <span>→</span>'; }
});
$('registerForm').addEventListener('submit', async (event) => {
  event.preventDefault(); clearNotice();
  const button = $('registerForm').querySelector('button[type="submit"]');
  button.disabled = true; button.textContent = 'Creating account…';
  const role = $('regRole').value;
  try {
    const result = await apiPost('/auth/register', {
      role, username: $('regUser').value.trim(), password: $('regPass').value,
      name: $('regName').value.trim(), phone: $('regPhone').value.trim(),
      area: $('regArea').value.trim(), specialization: $('regSpec').value.trim() || 'General'
    });
    if (!result.ok) { showNotice(result.error || 'Registration failed. Please try again.', 'error'); return; }
    $('registerForm').reset();
    $('specializationWrap').hidden = true; $('regSpec').required = false;
    const message = role === 'VICTIM'
      ? 'Your account has been created. You can now sign in.'
      : 'Registration successful. Your account is waiting for admin approval. You can sign in after it has been approved.';
    setAuthTab('login'); showNotice(message, 'success');
    $('loginUser').value = '';
    $('loginPass').value = '';
  } catch (error) { showNotice(error.message || 'A network error occurred.', 'error'); }
  finally { button.disabled = false; button.innerHTML = 'Create account <span>→</span>'; }
});
async function loadPublicAlerts() {
  try {
    const alerts = await apiGet('/alert/public');
    $('publicAlerts').innerHTML = alerts.length ? alerts.map(a => `
      <article class="public-card"><span class="status-pill">COMMUNITY ALERT</span><strong>${escapeHtml(a.area || 'General area')}</strong>
      <p>${escapeHtml(a.message || '')}</p><small>${escapeHtml(a.dateTime || '')}</small></article>`).join('') : '<div class="empty-state">There are no public alerts right now.</div>';
  } catch (e) { $('publicAlerts').innerHTML = '<div class="empty-state">Public alerts are temporarily unavailable.</div>'; }
}
function escapeHtml(value) { return String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
let missingTimer;
$('searchMissing').addEventListener('input', () => { clearTimeout(missingTimer); missingTimer = setTimeout(loadMissing, 250); });
async function loadMissing() {
  try {
    const list = await apiGet('/missing/search?q=' + encodeURIComponent($('searchMissing').value));
    $('publicMissing').innerHTML = list.length ? list.map(m => `
      <article class="public-card"><span class="status-pill">${m.found ? 'FOUND' : 'MISSING PERSON'}</span><strong>${escapeHtml(m.name)}</strong>
      <p>${escapeHtml(m.description)}</p><small>Last seen: ${escapeHtml(m.lastSeen)} · Contact: ${escapeHtml(m.reporterContact)}</small></article>`).join('') : '<div class="empty-state">No matching reports found.</div>';
  } catch (e) { $('publicMissing').innerHTML = '<div class="empty-state">Missing-person reports are temporarily unavailable.</div>'; }
}
loadPublicAlerts(); loadMissing();
