import { useEffect, useState } from "react";
import api, { errorMessage } from "../api/client";
import Poster from "../components/Poster";
import SearchBar from "../components/SearchBar";
import Message, { ok, fail } from "../components/Message";
import { STATUSES } from "../statuses";

function MyFilmsPage() {
  const [entries, setEntries] = useState([]);
  const [query, setQuery] = useState("");
  const [edits, setEdits] = useState({});
  const [msg, setMsg] = useState(null);

  const load = async (q = query) => {
    try {
      const res = await api.get("/me/films", { params: { q } });
      setEntries(res.data);
      setEdits({});
    } catch (err) {
      setMsg(fail(errorMessage(err)));
    }
  };

  useEffect(() => {
    load(query);
  }, [query]); // eslint-disable-line react-hooks/exhaustive-deps

  const edit = (id, field, value) =>
    setEdits((prev) => ({ ...prev, [id]: { ...prev[id], [field]: value } }));

  const save = async (entry) => {
    setMsg(null);
    const e = { status: entry.status, rating: entry.rating ?? "", ...edits[entry.id] };
    try {
      await api.patch(`/me/films/entries/${entry.id}`, {
        status: e.status,
        rating: e.rating === "" ? null : Number(e.rating),
      });
      setMsg(ok(`Сохранено: «${entry.film.title}»`));
      load();
    } catch (err) {
      setMsg(fail(errorMessage(err)));
    }
  };

  const remove = async (entry) => {
    setMsg(null);
    try {
      await api.delete(`/me/films/entries/${entry.id}`);
      setMsg(ok(`«${entry.film.title}» удалён из коллекции`));
      load();
    } catch (err) {
      setMsg(fail(errorMessage(err)));
    }
  };

  return (
    <div className="card">
      <div className="page-title">Моя коллекция</div>
      <p className="page-subtitle">
        Отмечайте статус просмотра и ставьте оценки от 1 до 10 — из них складывается рейтинг фильма в каталоге.
      </p>
      <SearchBar label="Фильтр по названию" placeholder="Начните вводить название" onSearch={setQuery} />
      <Message msg={msg} />

      {entries.length === 0 ? (
        <p className="muted">Коллекция пуста. Добавьте фильмы из каталога.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th />
                <th>Фильм</th>
                <th>Моя оценка</th>
                <th>Статус</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {entries.map((entry) => {
                const e = edits[entry.id] || {};
                return (
                  <tr key={entry.id}>
                    <td><Poster film={entry.film} small /></td>
                    <td>
                      <b>{entry.film.title}</b>
                      <div className="muted">{entry.film.year} · {entry.film.genre}</div>
                    </td>
                    <td>
                      <select
                        value={e.rating ?? entry.rating ?? ""}
                        onChange={(ev) => edit(entry.id, "rating", ev.target.value)}
                      >
                        <option value="">—</option>
                        {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((n) => (
                          <option key={n} value={n}>{n}</option>
                        ))}
                      </select>
                    </td>
                    <td>
                      <select
                        value={e.status ?? entry.status}
                        onChange={(ev) => edit(entry.id, "status", ev.target.value)}
                      >
                        {Object.entries(STATUSES).map(([k, v]) => (
                          <option key={k} value={k}>{v}</option>
                        ))}
                      </select>
                    </td>
                    <td className="actions">
                      <button className="btn btn-small" disabled={!edits[entry.id]} onClick={() => save(entry)}>
                        Сохранить
                      </button>
                      <button className="btn btn-small btn-danger" onClick={() => remove(entry)}>
                        Удалить
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default MyFilmsPage;
