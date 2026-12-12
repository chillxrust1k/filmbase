import { useCallback, useEffect, useState } from "react";
import api, { errorMessage } from "../api/client";
import Poster from "../components/Poster";
import SearchBar from "../components/SearchBar";
import Message, { ok, fail } from "../components/Message";

const EMPTY_FILM = { title: "", director: "", genre: "", description: "", year: "", posterUrl: "" };

function CatalogPage({ user }) {
  const [films, setFilms] = useState([]);
  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(true);
  const [msg, setMsg] = useState(null);
  const [newFilm, setNewFilm] = useState(EMPTY_FILM);
  const [adminMsg, setAdminMsg] = useState(null);

  const load = useCallback(async (q = query) => {
    setLoading(true);
    try {
      const res = await api.get("/films", { params: { q } });
      setFilms(res.data);
    } catch (err) {
      setMsg(fail(errorMessage(err)));
    } finally {
      setLoading(false);
    }
  }, [query]);

  useEffect(() => {
    load(query);
  }, [query]); // eslint-disable-line react-hooks/exhaustive-deps

  const addToCollection = async (film) => {
    setMsg(null);
    try {
      await api.post(`/me/films/${film.id}`);
      setMsg(ok(`«${film.title}» добавлен в вашу коллекцию`));
      setFilms((list) => list.map((f) => (f.id === film.id ? { ...f, inMyCollection: true } : f)));
    } catch (err) {
      setMsg(fail(errorMessage(err)));
    }
  };

  const onNewFilmChange = (e) => setNewFilm((f) => ({ ...f, [e.target.name]: e.target.value }));

  const createFilm = async (e) => {
    e.preventDefault();
    setAdminMsg(null);
    try {
      await api.post("/films", { ...newFilm, year: Number(newFilm.year), posterUrl: newFilm.posterUrl || null });
      setAdminMsg(ok("Фильм добавлен в каталог"));
      setNewFilm(EMPTY_FILM);
      load();
    } catch (err) {
      setAdminMsg(fail(errorMessage(err)));
    }
  };

  return (
    <>
      <div className="card">
        <div className="page-title">Каталог фильмов</div>
        <p className="page-subtitle">
          Все фильмы сервиса. Поиск работает по названию, жанру и режиссёру. Рейтинг — средняя оценка пользователей.
        </p>
        <SearchBar label="Поиск по каталогу" placeholder="Например: Нолан или фантастика" onSearch={setQuery} />
        <Message msg={msg} />

        {loading ? (
          <p className="muted">Загружаем фильмы…</p>
        ) : films.length === 0 ? (
          <p className="muted">Ничего не найдено.</p>
        ) : (
          <div className="film-grid">
            {films.map((f) => (
              <div className="film-card" key={f.id}>
                <Poster film={f} />
                <div className="film-info">
                  <div className="film-title">{f.title}</div>
                  <div className="muted">{f.year} · {f.director}</div>
                  <div>
                    {f.genre && <span className="tag-pill">{f.genre}</span>}
                    <span className="tag-pill">
                      ★ {f.ratingCount ? f.rating.toFixed(1) : "—"}
                      {f.ratingCount > 0 && <span className="muted"> ({f.ratingCount})</span>}
                    </span>
                  </div>
                  {f.description && <p className="film-desc">{f.description}</p>}
                  {user && (
                    <button
                      className="btn btn-small"
                      disabled={f.inMyCollection}
                      onClick={() => addToCollection(f)}
                    >
                      {f.inMyCollection ? "В коллекции" : "+ В коллекцию"}
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {user?.role === "ADMIN" && (
        <div className="card">
          <div className="page-title">Добавить фильм</div>
          <p className="page-subtitle">Доступно только администратору.</p>
          <form onSubmit={createFilm}>
            <div className="input-inline">
              <div className="input-row">
                <label>Название</label>
                <input name="title" value={newFilm.title} onChange={onNewFilmChange} required />
              </div>
              <div className="input-row">
                <label>Режиссёр</label>
                <input name="director" value={newFilm.director} onChange={onNewFilmChange} />
              </div>
              <div className="input-row">
                <label>Жанр</label>
                <input name="genre" value={newFilm.genre} onChange={onNewFilmChange} />
              </div>
            </div>
            <div className="input-inline">
              <div className="input-row">
                <label>Год</label>
                <input name="year" type="number" min="1888" max="2100" value={newFilm.year} onChange={onNewFilmChange} required />
              </div>
              <div className="input-row">
                <label>Ссылка на постер</label>
                <input name="posterUrl" type="url" value={newFilm.posterUrl} onChange={onNewFilmChange} />
              </div>
            </div>
            <div className="input-row">
              <label>Описание</label>
              <textarea name="description" rows={3} value={newFilm.description} onChange={onNewFilmChange} />
            </div>
            <button type="submit" className="btn">Сохранить</button>
            <Message msg={adminMsg} />
          </form>
        </div>
      )}
    </>
  );
}

export default CatalogPage;
