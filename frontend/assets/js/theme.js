/* InternConnect theme bootstrap - first script in every page <head>.
   Applies stored theme (localStorage "ic_theme") or system preference before CSS paints. */
(function () {
  try {
    var stored = localStorage.getItem('ic_theme');
    var theme = stored === 'light' || stored === 'dark'
      ? stored
      : (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');
    document.documentElement.setAttribute('data-theme', theme);
  } catch (_) {
    document.documentElement.setAttribute('data-theme', 'light');
  }
})();
