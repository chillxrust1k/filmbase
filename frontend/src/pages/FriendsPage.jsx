import { useEffect, useState } from "react";
import api, { errorMessage } from "../api/client";
import Poster from "../components/Poster";
import SearchBar from "../components/SearchBar";
import Message, { ok, fail } from "../components/Message";
import { STATUSES } from "../statuses";

function FriendsPage() {
  const [friends, setFriends] = useState([]);
  const [friendsQuery, setFriendsQuery] = useState("");
  const [candidates, setCandidates] = useState([]);
  const [candidatesQuery, setCandidatesQuery] = useState("");
  const [selected, setSelected] = useState(null);
  const [collection, setCollection] = useState([]);
  const [collectionError, setCollectionError] = useState("");
  const [msg, setMsg] = useState(null);

  const loadFriends = (q = friendsQuery) =>
    api.get("/friends", { params: { q } }).then((r) => setFriends(r.data)).catch((e) => setMsg(fail(errorMessage(e))));
  const loadCandidates = (q = candidatesQuery) =>
    api.get("/users/candidates", { params: { q } }).then((r) => setCandidates(r.data)).catch((e) => setMsg(fail(errorMessage(e))));

  useEffect(() => { loadFriends(friendsQuery); }, [friendsQuery]); // eslint-disable-line react-hooks/exhaustive-deps
  useEffect(() => { loadCandidates(candidatesQuery); }, [candidatesQuery]); // eslint-disable-line react-hooks/exhaustive-deps

  const addFriend = async (u) => {
    setMsg(null);
    try {
      await api.post(`/friends/${u.id}`);
      setMsg(ok(`${u.login} добавлен(а) в друзья`));
      loadFriends();
      loadCandidates();
    } catch (err) {
      setMsg(fail(errorMessage(err)));
    }
  };

  const removeFriend = async (u) => {
    setMsg(null);
    try {
      await api.delete(`/friends/${u.id}`);
      setMsg(ok(`${u.login} удалён(а) из друзей`));
      if (selected?.id === u.id) setSelected(null);
      loadFriends();
      loadCandidates();
    } catch (err) {
      setMsg(fail(errorMessage(err)));
    }
  };

  const openCollection = async (u, q = "") => {
    setSelected(u);
    setCollectionError("");
    try {
      const res = await api.get(`/users/${u.id}/films`, { params: { q } });
      setCollection(res.data);
    } catch (err) {
      setCollection([]);
      setCollectionError(errorMessage(err));
    }
  };

  return (
    <div className="card">
      <div className="page-title">Друзья</div>
      <p className="page-subtitle">
        Добавляйте людей в друзья и смотрите их коллекции — если они открыли их в настройках.
      </p>
      <Message msg={msg} />

      <div className="flex-row">
        <div className="flex-col">
          <h3>Мои друзья</h3>
          <SearchBar label="Поиск по логину" onSearch={setFriendsQuery} />
          {friends.length === 0 ? (
            <p className="muted">Пока нет друзей.</p>
          ) : (
            <table>
              <tbody>
                {friends.map((u) => (
                  <tr key={u.id} className={selected?.id === u.id ? "row-selected" : ""}>
                    <td>
                      <b>{u.login}</b>
                      {!u.collectionPublic && <div className="muted">коллекция скрыта</div>}
                    </td>
                    <td className="actions">
                      <button className="btn btn-small btn-secondary" onClick={() => openCollection(u)}>
                        Коллекция
                      </button>
                      <button className="btn btn-small btn-danger" onClick={() => removeFriend(u)}>
                        Удалить
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>

        <div className="flex-col">
          <h3>Найти друзей</h3>
          <SearchBar label="Поиск по логину" onSearch={setCandidatesQuery} />
          {candidates.length === 0 ? (
            <p className="muted">Некого добавить: нет пользователей, открытых для дружбы.</p>
          ) : (
            <table>
              <tbody>
                {candidates.map((u) => (
                  <tr key={u.id}>
                    <td><b>{u.login}</b></td>
                    <td className="actions">
                      <button className="btn btn-small" onClick={() => addFriend(u)}>Добавить</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>

      <div style={{ marginTop: 24 }}>
        <h3>Коллекция {selected ? `«${selected.login}»` : "друга"}</h3>
        {!selected ? (
          <p className="muted">Выберите друга, чтобы увидеть его коллекцию.</p>
        ) : collectionError ? (
          <p className="error-text">{collectionError}</p>
        ) : (
          <>
            <SearchBar label="Фильтр по названию" onSearch={(q) => openCollection(selected, q)} />
            {collection.length === 0 ? (
              <p className="muted">В коллекции пока пусто.</p>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr><th /><th>Фильм</th><th>Оценка</th><th>Статус</th></tr>
                  </thead>
                  <tbody>
                    {collection.map((e) => (
                      <tr key={e.id}>
                        <td><Poster film={e.film} small /></td>
                        <td>
                          <b>{e.film.title}</b>
                          <div className="muted">{e.film.year} · {e.film.genre}</div>
                        </td>
                        <td>{e.rating ?? "—"}</td>
                        <td>{STATUSES[e.status]}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}

export default FriendsPage;
