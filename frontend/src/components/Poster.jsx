import { useState } from "react";

// Постер фильма. Если ссылки нет или картинка не загрузилась — рисуем цветную заглушку с первой буквой.
const PALETTE = [
  ["#ff9bd3", "#b793ff"],
  ["#7fd1ff", "#9b8cff"],
  ["#ffb88c", "#ff8cc6"],
  ["#8cf0c0", "#6fb6ff"],
  ["#ffd36e", "#ff8f8f"],
];

function Poster({ film, small = false }) {
  // 0 — первая попытка, 1 — повторная (иногда первый запрос к картинке обрывается), 2 — сдаёмся
  const [attempt, setAttempt] = useState(0);
  const cls = "poster" + (small ? " poster-small" : "");
  if (film.posterUrl && attempt < 2) {
    const src = attempt === 0 ? film.posterUrl : `${film.posterUrl}?retry=1`;
    return (
      <img
        className={cls}
        src={src}
        alt={`Постер: ${film.title}`}
        referrerPolicy="no-referrer"
        onError={() => setTimeout(() => setAttempt((a) => a + 1), attempt === 0 ? 800 : 0)}
      />
    );
  }
  const [a, b] = PALETTE[(film.id ?? 0) % PALETTE.length];
  return (
    <div className={cls} style={{ background: `linear-gradient(135deg, ${a}, ${b})` }} aria-hidden="true">
      <span>{film.title?.[0] ?? "?"}</span>
    </div>
  );
}

export default Poster;
