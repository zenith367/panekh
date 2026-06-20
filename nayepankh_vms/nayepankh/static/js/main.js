/**
 * NayePankh Foundation – Main JS
 * Handles: dark mode, nav scroll, mobile menu, animations, flash auto-dismiss
 */

// ── DARK MODE ──────────────────────────────────────────────
const html       = document.documentElement;
const themeToggle = document.getElementById('themeToggle');
const themeIcon   = document.getElementById('themeIcon');

const savedTheme = localStorage.getItem('npTheme') || 'light';
html.setAttribute('data-theme', savedTheme);
updateThemeIcon(savedTheme);

themeToggle?.addEventListener('click', () => {
  const current = html.getAttribute('data-theme');
  const next    = current === 'dark' ? 'light' : 'dark';
  html.setAttribute('data-theme', next);
  localStorage.setItem('npTheme', next);
  updateThemeIcon(next);
});

function updateThemeIcon(theme) {
  if (!themeIcon) return;
  themeIcon.className = theme === 'dark' ? 'fas fa-sun' : 'fas fa-moon';
}

// ── NAV SCROLL ─────────────────────────────────────────────
const navbar = document.getElementById('navbar');

window.addEventListener('scroll', () => {
  if (window.scrollY > 20) {
    navbar?.classList.add('scrolled');
  } else {
    navbar?.classList.remove('scrolled');
  }
}, { passive: true });

// ── MOBILE MENU ────────────────────────────────────────────
const hamburger = document.getElementById('hamburger');
const navLinks  = document.getElementById('navLinks');

hamburger?.addEventListener('click', () => {
  const open = navLinks.classList.toggle('open');
  hamburger.setAttribute('aria-expanded', open);
  // Animate burger lines
  const spans = hamburger.querySelectorAll('span');
  if (open) {
    spans[0].style.transform = 'rotate(45deg) translate(5px, 5px)';
    spans[1].style.opacity = '0';
    spans[2].style.transform = 'rotate(-45deg) translate(5px, -5px)';
  } else {
    spans.forEach(s => { s.style.transform = ''; s.style.opacity = ''; });
  }
});

// Close menu on outside click
document.addEventListener('click', (e) => {
  if (!navbar?.contains(e.target)) {
    navLinks?.classList.remove('open');
    const spans = hamburger?.querySelectorAll('span');
    spans?.forEach(s => { s.style.transform = ''; s.style.opacity = ''; });
  }
});

// ── AUTO-DISMISS FLASHES ────────────────────────────────────
document.querySelectorAll('.flash').forEach(flash => {
  setTimeout(() => flash.remove(), 5000);
});

// ── SCROLL ANIMATION (Intersection Observer) ───────────────
const animateEls = document.querySelectorAll('.animate-fade-up');

if (animateEls.length) {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.style.animationPlayState = 'running';
        observer.unobserve(entry.target);
      }
    });
  }, { threshold: 0.15 });

  animateEls.forEach(el => {
    el.style.animationPlayState = 'paused';
    observer.observe(el);
  });
}

// ── COUNTER ANIMATION ──────────────────────────────────────
function animateCounter(el, target, duration = 1800) {
  let start = null;
  const step = (ts) => {
    if (!start) start = ts;
    const progress = Math.min((ts - start) / duration, 1);
    const eased = 1 - Math.pow(1 - progress, 3);
    el.textContent = Math.floor(eased * target).toLocaleString();
    if (progress < 1) requestAnimationFrame(step);
  };
  requestAnimationFrame(step);
}

const counterEls = document.querySelectorAll('[data-counter]');
if (counterEls.length) {
  const counterObserver = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const target = parseInt(entry.target.getAttribute('data-counter'));
        animateCounter(entry.target, target);
        counterObserver.unobserve(entry.target);
      }
    });
  }, { threshold: 0.5 });

  counterEls.forEach(el => counterObserver.observe(el));
}

// ── FORM VALIDATION FEEDBACK ───────────────────────────────
document.querySelectorAll('form').forEach(form => {
  form.addEventListener('submit', (e) => {
    const required = form.querySelectorAll('[required]');
    let valid = true;
    required.forEach(input => {
      if (!input.value.trim()) {
        input.style.borderColor = '#ef4444';
        valid = false;
        input.addEventListener('input', () => {
          input.style.borderColor = '';
        }, { once: true });
      }
    });
    if (!valid) {
      e.preventDefault();
      const first = form.querySelector('[required]:invalid, [style*="ef4444"]');
      first?.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
  });
});

// ── PASSWORD TOGGLE ────────────────────────────────────────
document.querySelectorAll('.password-toggle').forEach(btn => {
  btn.addEventListener('click', () => {
    const input = btn.previousElementSibling;
    const icon  = btn.querySelector('i');
    if (input.type === 'password') {
      input.type = 'text';
      icon.className = 'fas fa-eye-slash';
    } else {
      input.type = 'password';
      icon.className = 'fas fa-eye';
    }
  });
});

// ── FADE-UP OBSERVER (used by .fade-up class) ──────────────
const fadeEls = document.querySelectorAll('.fade-up');
if (fadeEls.length) {
  const fadeObserver = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('visible');
        fadeObserver.unobserve(entry.target);
      }
    });
  }, { threshold: 0.12 });
  fadeEls.forEach(el => fadeObserver.observe(el));
}

// ── GLOBAL ALERT HELPER ────────────────────────────────────
function showAlert(id, type, message) {
  const el = document.getElementById(id);
  if (!el) return;
  el.className = `alert alert-${type} show`;
  el.innerHTML = (type === 'success' ? '✅ ' : '❌ ') + message;
  el.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
  setTimeout(() => el.classList.remove('show'), 5000);
}

// ── MOBILE NAV TOGGLE ──────────────────────────────────────
function toggleNav() {
  const links = document.getElementById('navLinks');
  const ham   = document.getElementById('hamburger');
  const open  = links.classList.toggle('open');
  const spans = ham.querySelectorAll('span');
  if (open) {
    spans[0].style.transform = 'rotate(45deg) translate(5px,5px)';
    spans[1].style.opacity   = '0';
    spans[2].style.transform = 'rotate(-45deg) translate(5px,-5px)';
  } else {
    spans.forEach(s => { s.style.transform = ''; s.style.opacity = ''; });
  }
}

// ── THEME TOGGLE ───────────────────────────────────────────
const _html = document.documentElement;
const _btn  = document.getElementById('themeToggle');
const _saved = localStorage.getItem('npTheme') || 'light';
_html.setAttribute('data-theme', _saved);
if (_btn) _btn.textContent = _saved === 'dark' ? '☀️' : '🌙';

_btn?.addEventListener('click', () => {
  const next = _html.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
  _html.setAttribute('data-theme', next);
  localStorage.setItem('npTheme', next);
  _btn.textContent = next === 'dark' ? '☀️' : '🌙';
});
