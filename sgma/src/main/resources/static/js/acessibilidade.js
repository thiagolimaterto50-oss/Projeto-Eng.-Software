(() => {
  const toggle = document.querySelector('#acessibilidade-botao');
  const panel = document.querySelector('#acessibilidade-painel');
  const contrast = document.querySelector('#acessibilidade-contraste');
  const smaller = document.querySelector('#acessibilidade-reduzir');
  const larger = document.querySelector('#acessibilidade-ampliar');
  const read = document.querySelector('#acessibilidade-ler');
  const content = document.querySelector('#conteudo-principal');

  function restore(key) {
    try { return localStorage.getItem(key); } catch { return null; }
  }

  function save(key, value) {
    try { localStorage.setItem(key, value); } catch { /* Preferência aplicada na página atual. */ }
  }

  let size = Math.min(200, Math.max(80, Number(restore('sgma.fonte')) || 100));
  let highContrast = restore('sgma.contraste') === 'true';

  function applyPreferences() {
    document.documentElement.style.fontSize = size + '%';
    document.documentElement.classList.toggle('alto-contraste', highContrast);
    document.documentElement.classList.toggle('fonte-ampliada', size > 120);
    contrast.setAttribute('aria-pressed', String(highContrast));
    smaller.disabled = size <= 80;
    larger.disabled = size >= 200;
  }

  function resize(step) {
    size = Math.min(200, Math.max(80, size + step));
    applyPreferences();
    save('sgma.fonte', size);
    if (document.activeElement === document.body) (step > 0 ? smaller : larger).focus();
  }

  function setOpen(open, returnFocus = false) {
    panel.hidden = !open;
    toggle.setAttribute('aria-expanded', String(open));
    if (open) panel.querySelector('a').focus();
    if (returnFocus) toggle.focus();
  }

  toggle.addEventListener('click', () => setOpen(panel.hidden));
  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && !panel.hidden) setOpen(false, true);
  });
  document.addEventListener('pointerdown', (event) => {
    if (!panel.hidden && !panel.contains(event.target) && !toggle.contains(event.target)) setOpen(false);
  });

  contrast.addEventListener('click', () => {
    highContrast = !highContrast;
    applyPreferences();
    save('sgma.contraste', highContrast);
  });
  smaller.addEventListener('click', () => resize(-10));
  larger.addEventListener('click', () => resize(10));
  applyPreferences();

  panel.querySelectorAll('[data-idioma]').forEach((link) => {
    const url = new URL(window.location.href);
    url.searchParams.set('lang', link.dataset.idioma);
    link.href = url.href;
  });

  document.querySelectorAll('[href="#conteudo-principal"]').forEach((link) => {
    link.addEventListener('click', () => {
      setOpen(false);
      content.focus();
    });
  });

  const speech = window.speechSynthesis;
  if (!speech || !window.SpeechSynthesisUtterance) return;
  read.hidden = false;
  let current;

  function resetReading() {
    current = undefined;
    read.textContent = read.dataset.ler;
    read.setAttribute('aria-pressed', 'false');
  }

  read.addEventListener('click', () => {
    if (current) {
      resetReading();
      speech.cancel();
      return;
    }
    const text = content.innerText.trim();
    if (!text) return;
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.lang = document.documentElement.lang;
    utterance.onend = utterance.onerror = () => {
      if (current === utterance) resetReading();
    };
    current = utterance;
    read.textContent = read.dataset.parar;
    read.setAttribute('aria-pressed', 'true');
    speech.speak(utterance);
  });
  window.addEventListener('pagehide', () => {
    if (current) {
      resetReading();
      speech.cancel();
    }
  });
})();
