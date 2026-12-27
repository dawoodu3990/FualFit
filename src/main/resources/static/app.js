const $ = s => document.querySelector(s);
const today = () => new Date().toLocaleDateString('en-CA'); // YYYY-MM-DD, local time
const token = () => decodeURIComponent(document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1] ?? '');

function api(path, method = 'GET', body) {
  const headers = { 'X-XSRF-TOKEN': token() };
  if (body && !(body instanceof URLSearchParams)) {
    headers['Content-Type'] = 'application/json';
    body = JSON.stringify(body);
  }
  return fetch('/api' + path, { method, headers, body });
}

async function load() {
  const me = await api('/me');
  $('#auth').hidden = me.ok;
  $('#app').hidden = $('#logout').hidden = !me.ok;
  if (!me.ok) return;
  const { maintenance } = await me.json();
  $('#goal').textContent = `About ${maintenance} calories a day would maintain your weight (an estimate).`;
  const foods = await (await api('/foods?date=' + today())).json();
  $('#total').textContent = foods.reduce((sum, f) => sum + f.calories, 0);
  $('#list').replaceChildren(...foods.map(f => {
    const item = document.createElement('li');
    const button = document.createElement('button');
    item.textContent = `${f.name}: ${f.calories}`;
    button.textContent = 'Delete';
    button.onclick = async () => { await api('/foods/' + f.id, 'DELETE'); load(); };
    item.append(button);
    return item;
  }));
}

function onSubmit(id, send, error) {
  $(id).onsubmit = async event => {
    event.preventDefault();
    const form = event.target;
    const res = await send(Object.fromEntries(new FormData(form)));
    $('#msg').textContent = res.ok ? '' : error;
    if (res.ok) { form.reset(); await load(); }
  };
}

const logIn = d => api('/login', 'POST', new URLSearchParams({ username: d.email, password: d.password }));

onSubmit('#login', logIn, 'Wrong email or password.');
onSubmit('#signup', async d => {
  const res = await api('/register', 'POST', {
    email: d.email, password: d.password, age: +d.age, weightLb: +d.weight,
    heightIn: d.feet * 12 + +d.inches, sex: d.sex, activity: +d.activity
  });
  return res.ok ? logIn(d) : res;
}, 'Could not sign up. Check your details or try another email.');
onSubmit('#food', d => api('/foods', 'POST', { name: d.name, calories: +d.calories, date: today() }),
  'Could not save that food.');

$('#logout').onclick = async () => { await api('/logout', 'POST'); location.reload(); };
load();
