// Latris - toggles the flashlight with a double shake
// SPDX-License-Identifier: GPL-3.0-only
//
// The page only draws what Android answers. "Latris" is the bridge created in
// MainActivity.java, and each of its answers brings the whole state of the app

// \u00AD is a hyphen that only appears when the word does not fit in the line (very large fonts)
var TEXTS = {
  en: {
    unrestricted: 'Unrestricted use',
    vibration: 'Vibration',
    light: 'Light', medium: 'Medium', strong: 'Strong',
    levelName: 'Vibration strength',
    canClose: 'You can close the app. Latris keeps working and lights up when you shake the phone',
    off: ['Off', 'Tap the lamp to turn it on'],
    on: ['Running', 'Shake twice to light up'],
    retry: ['Running', 'Shake twice to light up. If the screen is off, you may have to repeat it'],
    risk: ['May stop', 'Allow unrestricted use, so Android does not stop Latris'],
    screen: ['Screen on only', 'Movement cannot wake this phone. The gesture works while the screen is on, even if locked'],
    noFlash: ['Not supported', 'This phone has no flash'],
    noSensor: ['Not supported', 'This phone has no motion sensor']
  },
  pt: {
    unrestricted: 'Uso sem restrição',
    vibration: 'Vibração',
    light: 'Leve', medium: 'Média', strong: 'Forte',
    levelName: 'Intensidade da vibração',
    canClose: 'Pode fechar o app. A Latris continua funcionando e acende quando você chacoalhar',
    off: ['Desli\u00ADgada', 'Toque na lanterna para ligar'],
    on: ['Funcio\u00ADnando', 'Chacoalhe duas vezes para acender'],
    retry: ['Funcio\u00ADnando', 'Chacoalhe duas vezes para acender. Com a tela apagada, talvez precise repetir'],
    risk: ['Pode parar', 'Libere o uso sem restrição para o Android não encerrar a Latris'],
    screen: ['Só com a tela acesa', 'Este celular não acorda com o movimento. O gesto funciona com a tela acesa, mesmo bloqueada'],
    noFlash: ['Incompa\u00ADtível', 'Este celular não tem flash'],
    noSensor: ['Incompa\u00ADtível', 'Este celular não tem sensor de movimento']
  }
};

var LEVELS = ['light', 'medium', 'strong'];

var state = {};
var texts = TEXTS.en;

function find(id) { return document.getElementById(id); }

// Finds out which of the situations the phone is in
function situation() {
  if (!state.flash) return 'noFlash';
  if (!state.accelerometer) return 'noSensor';
  if (!state.enabled) return 'off';
  if (!state.unrestricted) return 'risk';
  if (!state.wakes) return 'screen';
  if (!state.stores) return 'retry';
  return 'on';
}

// ---------- Drawing ----------

function draw() {
  var now = situation();
  var supported = now !== 'noFlash' && now !== 'noSensor';
  var lit = supported && state.enabled;

  document.body.classList.toggle('on', lit);
  document.body.classList.toggle('risk', now === 'risk');
  document.body.classList.toggle('unsupported', !supported);

  find('status').textContent = texts[now][0];
  find('hint').textContent = texts[now][1];

  // With the yellow light Android may stop Latris, so the page cannot promise that it keeps working
  find('balloon').classList.toggle('open', lit && now !== 'risk');

  find('lamp').setAttribute('aria-checked', lit);
  find('battery').setAttribute('aria-checked', state.unrestricted);
  find('vibration').setAttribute('aria-checked', state.vibration);
  ['lamp', 'battery', 'vibration', 'level'].forEach(function (id) { find(id).disabled = !supported; });

  find('vibration-row').hidden = !state.vibrator;
  find('levels').classList.toggle('open', state.vibration && state.vibrator);
  find('level').value = state.level;
  find('level').setAttribute('aria-valuetext', texts[LEVELS[state.level]]);

  Latris.paintStatusBar(!lit ? '#06303A' : now === 'risk' ? '#FAC775' : '#BAF4FF', lit);
  aimBeam();
}

function drawTexts() {
  texts = TEXTS[state.language] || TEXTS.en;
  document.documentElement.lang = state.language === 'pt' ? 'pt-BR' : 'en';
  document.querySelectorAll('[data-text]').forEach(function (item) {
    item.textContent = texts[item.getAttribute('data-text')];
  });
  find('level').setAttribute('aria-label', texts.levelName);
}

// The light is born in the middle of the lamp and opens below the controls and the balloon,
// at any screen size
function aimBeam() {
  var lamp = find('lamp').getBoundingClientRect();
  var controls = find('controls').getBoundingClientRect();
  var balloon = find('balloon').getBoundingClientRect();
  var top = document.body.getBoundingClientRect().top;
  var beam = find('beam').style;
  beam.setProperty('--lamp', (lamp.bottom - 60 - top) + 'px');
  beam.setProperty('--open', (Math.max(controls.bottom + 20, balloon.bottom) - top) + 'px');
}

// ---------- Talking to Android ----------

// Receives the answer in JSON. If Android could not answer, keeps what was on the screen
function receive(answer) {
  var news = JSON.parse(answer);
  if (news.language === undefined) return;
  state = news;
  drawTexts();
  draw();
}

// MainActivity calls this function when the person comes back to the app
function refresh() {
  try { receive(Latris.state()); } catch (error) { console.error(error); }
  // Nothing on the screen yet: asks again in half a second
  if (state.language === undefined) setTimeout(refresh, 500);
}

find('lamp').addEventListener('click', function () {
  receive(Latris.setEnabled(!state.enabled));
});

// This switch only moves after the person confirms in Android's own window
find('battery').addEventListener('click', function () { Latris.askUnrestricted(!state.unrestricted); });

find('vibration').addEventListener('click', function () { receive(Latris.setVibration(!state.vibration)); });

find('level').addEventListener('change', function () { receive(Latris.setLevel(Number(this.value))); });

// ---------- Start ----------

find('levels').addEventListener('transitionend', aimBeam);
window.addEventListener('resize', aimBeam);

refresh();

// The first drawing appears ready, and only the next changes are animated
requestAnimationFrame(function () {
  requestAnimationFrame(function () { document.body.classList.remove('still'); });
});