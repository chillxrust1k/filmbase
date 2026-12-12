// Постер фильма. Если ссылки на картинку нет — рисуем цветную заглушку с первой буквой.
const PALETTE = [
  ["#ff9bd3", "#b793ff"],
  ["#7fd1ff", "#9b8cff"],
  ["#ffb88c", "#ff8cc6"],
  ["#8cf0c0", "#6fb6ff"],
  ["#ffd36e", "#ff8f8f"],
];

function Poster({ film, small = false }) {
  const cls = "poster" + (small ? " poster-small" : "");
  if (film.posterUrl) {
    return <img className={cls} src={film.posterUrl} alt={film.title} loading="lazy" />;
  }
  const [a, b] = PALETTE[(film.id ?? 0) % PALETTE.length];
  return (
    <div className={cls} style={{ background: `linear-gradient(135deg, ${a}, ${b})` }} aria-hidden="true">
      <span>{film.title?.[0] ?? "?"}</span>
    </div>
  );
}

export default Poster;
