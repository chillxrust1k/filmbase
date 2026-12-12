// Если браузер показал закэшированную старую страницу, а на сервере уже новая сборка,
// один раз перезагружаемся, чтобы посетитель сразу увидел актуальную версию.
export function reloadIfStale() {
  if (import.meta.env.DEV) return;
  const url = `${import.meta.env.BASE_URL}version.json?t=${Date.now()}`;
  fetch(url, { cache: "no-store" })
    .then((r) => (r.ok ? r.json() : null))
    .then((v) => {
      if (!v || v.build === __BUILD_ID__) return;
      const key = "filmbase-reloaded-for";
      if (sessionStorage.getItem(key) === v.build) return; // не зацикливаемся
      sessionStorage.setItem(key, v.build);
      window.location.reload();
    })
    .catch(() => {});
}
