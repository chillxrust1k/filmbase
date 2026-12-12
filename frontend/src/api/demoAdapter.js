// Демо-режим для GitHub Pages: вместо Spring Boot сервера запросы обрабатываются
// прямо в браузере, а данные хранятся в localStorage. Логика повторяет серверную.
import { AxiosError } from "axios";

const KEY = "filmbase-demo-v2";

// Постеры подгружаются по ссылкам из Википедии, права принадлежат правообладателям фильмов.
const WIKI = "https://upload.wikimedia.org/wikipedia/en/";

function seed() {
  const films = [
    ["Интерстеллар", "Кристофер Нолан", "Фантастика", "Группа исследователей отправляется через червоточину в поисках нового дома для человечества.", 2014, "b/bc/Interstellar_film_poster.jpg"],
    ["Начало", "Кристофер Нолан", "Фантастика", "Вор, крадущий идеи из снов, получает задание наоборот — внедрить мысль.", 2010, "2/2e/Inception_%282010%29_theatrical_poster.jpg"],
    ["Остров проклятых", "Мартин Скорсезе", "Триллер", "Два маршала расследуют исчезновение пациентки из психиатрической клиники на острове.", 2010, "7/76/Shutterislandposter.jpg"],
    ["Паразиты", "Пон Джун-хо", "Драма", "Бедная семья по одному устраивается работать в дом богачей.", 2019, "5/53/Parasite_%282019_film%29.png"],
    ["Унесённые призраками", "Хаяо Миядзаки", "Анимация", "Девочка Тихиро попадает в мир духов и пытается спасти родителей.", 2001, "d/db/Spirited_Away_Japanese_poster.png"],
    ["Бегущий по лезвию 2049", "Дени Вильнёв", "Фантастика", "Офицер полиции находит тайну, способную погрузить общество в хаос.", 2017, "9/9b/Blade_Runner_2049_poster.png"],
    ["Зелёная миля", "Фрэнк Дарабонт", "Драма", "Надзиратель блока смертников знакомится с необычным заключённым.", 1999, "e/e2/The_Green_Mile_%28movie_poster%29.jpg"],
    ["Одержимость", "Дэмьен Шазелл", "Драма", "Молодой барабанщик и жёсткий преподаватель джаза.", 2014, "0/01/Whiplash_poster.jpg"],
    ["Достать ножи", "Райан Джонсон", "Детектив", "Детектив расследует смерть известного автора детективов.", 2019, "1/1f/Knives_Out_poster.jpeg"],
    ["Дюна", "Дени Вильнёв", "Фантастика", "Пол Атрейдес прибывает на опасную пустынную планету Арракис.", 2021, "8/8e/Dune_%282021_film%29.jpg"],
  ].map(([title, director, genre, description, year, poster], i) => ({
    id: i + 1, title, director, genre, description, year, posterUrl: WIKI + poster,
  }));
  const users = [
    { id: 1, login: "admin", email: "admin@filmbase.local", password: "admin123", role: "ADMIN", allowFriendRequests: false, collectionPublic: false },
    { id: 2, login: "anna", email: "anna@filmbase.local", password: "demo123", role: "USER", allowFriendRequests: true, collectionPublic: true },
    { id: 3, login: "max", email: "max@filmbase.local", password: "demo123", role: "USER", allowFriendRequests: true, collectionPublic: true },
    { id: 4, login: "kate", email: "kate@filmbase.local", password: "demo123", role: "USER", allowFriendRequests: true, collectionPublic: false },
  ];
  const entries = [
    [2, 1, "WATCHED", 10], [2, 4, "WATCHED", 9], [2, 5, "WATCHED", 9], [2, 10, "PLANNED", null],
    [3, 1, "WATCHED", 8], [3, 2, "WATCHED", 9], [3, 6, "WATCHING", null], [3, 9, "WATCHED", 7],
    [4, 7, "WATCHED", 10], [4, 8, "DROPPED", 5],
  ].map(([userId, filmId, status, rating], i) => ({ id: i + 1, userId, filmId, status, rating, addedAt: i }));
  const friendships = [[2, 3], [2, 4], [3, 2]].map(([ownerId, friendId]) => ({ ownerId, friendId }));
  return { films, users, entries, friendships, session: null, seq: 100 };
}

function load() {
  try {
    const raw = localStorage.getItem(KEY);
    if (raw) return JSON.parse(raw);
  } catch {
    // повреждённые данные — начинаем заново
  }
  return seed();
}

let db = load();
const save = () => localStorage.setItem(KEY, JSON.stringify(db));
const nextId = () => ++db.seq;

class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

const has = (value, q) => (value || "").toLowerCase().includes(q.toLowerCase());

function me() {
  const u = db.users.find((x) => x.id === db.session);
  if (!u) throw new ApiError(401, "Нужно войти в аккаунт");
  return u;
}

const userDto = ({ password, ...u }) => u; // eslint-disable-line no-unused-vars
const summary = (u) => ({ id: u.id, login: u.login, collectionPublic: u.collectionPublic });

function filmDto(f, inMyCollection) {
  const rated = db.entries.filter((e) => e.filmId === f.id && e.rating != null);
  const avg = rated.length ? rated.reduce((s, e) => s + e.rating, 0) / rated.length : 0;
  return { ...f, rating: Math.round(avg * 10) / 10, ratingCount: rated.length, inMyCollection };
}

const entryDto = (e) => ({
  id: e.id,
  film: filmDto(db.films.find((f) => f.id === e.filmId), true),
  status: e.status,
  rating: e.rating,
});

function collection(userId, q) {
  return db.entries
    .filter((e) => e.userId === userId && has(db.films.find((f) => f.id === e.filmId).title, q))
    .sort((a, b) => b.addedAt - a.addedAt)
    .map(entryDto);
}

function validateFilm(b) {
  if (!b.title?.trim()) throw new ApiError(400, "Укажите название фильма");
  if (!(b.year >= 1888 && b.year <= 2100)) throw new ApiError(400, "Некорректный год");
}

function handle(method, path, q, body) {
  let m;
  // ---------- авторизация ----------
  if (method === "post" && path === "/auth/register") {
    if (!body.login || body.login.length < 3) throw new ApiError(400, "Логин — от 3 символов");
    if (!body.password || body.password.length < 6) throw new ApiError(400, "Пароль — от 6 символов");
    if (db.users.some((u) => u.login.toLowerCase() === body.login.toLowerCase()))
      throw new ApiError(409, "Пользователь с таким логином уже существует");
    if (db.users.some((u) => u.email.toLowerCase() === body.email.toLowerCase()))
      throw new ApiError(409, "Пользователь с таким email уже существует");
    const u = { id: nextId(), login: body.login, email: body.email.toLowerCase(), password: body.password,
      role: "USER", allowFriendRequests: false, collectionPublic: false };
    db.users.push(u);
    return [201, userDto(u)];
  }
  if (method === "post" && path === "/auth/login") {
    const u = db.users.find((x) => x.login === body.login && x.password === body.password);
    if (!u) throw new ApiError(401, "Неверный логин или пароль");
    db.session = u.id;
    return [200, userDto(u)];
  }
  if (method === "post" && path === "/auth/logout") {
    db.session = null;
    return [204, ""];
  }
  if (method === "get" && path === "/auth/me") {
    const u = db.users.find((x) => x.id === db.session);
    return u ? [200, userDto(u)] : [204, ""];
  }

  // ---------- каталог ----------
  if (method === "get" && path === "/films") {
    const mine = db.session ? new Set(db.entries.filter((e) => e.userId === db.session).map((e) => e.filmId)) : new Set();
    return [200, db.films
      .filter((f) => has(f.title, q) || has(f.genre, q) || has(f.director, q))
      .sort((a, b) => a.title.localeCompare(b.title, "ru"))
      .map((f) => filmDto(f, mine.has(f.id)))];
  }
  if (method === "post" && path === "/films") {
    if (me().role !== "ADMIN") throw new ApiError(403, "Доступно только администратору");
    validateFilm(body);
    if (db.films.some((f) => f.title.toLowerCase() === body.title.trim().toLowerCase() && f.year === body.year))
      throw new ApiError(409, "Этот фильм уже есть в каталоге");
    const f = { id: nextId(), title: body.title.trim(), director: body.director, genre: body.genre,
      description: body.description, year: body.year, posterUrl: body.posterUrl };
    db.films.push(f);
    return [201, filmDto(f, false)];
  }

  // ---------- моя коллекция ----------
  if (method === "get" && path === "/me/films") return [200, collection(me().id, q)];
  if (method === "post" && (m = path.match(/^\/me\/films\/(\d+)$/))) {
    const u = me();
    const filmId = Number(m[1]);
    if (!db.films.some((f) => f.id === filmId)) throw new ApiError(404, "Фильм не найден");
    if (db.entries.some((e) => e.userId === u.id && e.filmId === filmId))
      throw new ApiError(409, "Фильм уже в вашей коллекции");
    const e = { id: nextId(), userId: u.id, filmId, status: "NONE", rating: null, addedAt: Date.now() };
    db.entries.push(e);
    return [201, entryDto(e)];
  }
  if ((m = path.match(/^\/me\/films\/entries\/(\d+)$/))) {
    const u = me();
    const e = db.entries.find((x) => x.id === Number(m[1]) && x.userId === u.id);
    if (!e) throw new ApiError(404, "Запись не найдена");
    if (method === "patch") {
      e.status = body.status;
      e.rating = body.rating;
      return [200, entryDto(e)];
    }
    if (method === "delete") {
      db.entries = db.entries.filter((x) => x !== e);
      return [204, ""];
    }
  }
  if (method === "put" && path === "/me/settings") {
    const u = me();
    u.allowFriendRequests = !!body.allowFriendRequests;
    u.collectionPublic = !!body.collectionPublic;
    return [200, userDto(u)];
  }
  if (method === "post" && path === "/me/password") {
    const u = me();
    if (u.password !== body.oldPassword) throw new ApiError(400, "Старый пароль введён неверно");
    if (!body.newPassword || body.newPassword.length < 6) throw new ApiError(400, "Пароль — от 6 символов");
    u.password = body.newPassword;
    return [204, ""];
  }

  // ---------- друзья ----------
  if (method === "get" && path === "/friends") {
    const u = me();
    return [200, db.friendships
      .filter((f) => f.ownerId === u.id)
      .map((f) => db.users.find((x) => x.id === f.friendId))
      .filter((x) => has(x.login, q))
      .sort((a, b) => a.login.localeCompare(b.login))
      .map(summary)];
  }
  if ((m = path.match(/^\/friends\/(\d+)$/))) {
    const u = me();
    const friendId = Number(m[1]);
    const exists = db.friendships.some((f) => f.ownerId === u.id && f.friendId === friendId);
    if (method === "post") {
      if (friendId === u.id) throw new ApiError(400, "Нельзя добавить в друзья самого себя");
      const other = db.users.find((x) => x.id === friendId);
      if (!other) throw new ApiError(404, "Пользователь не найден");
      if (!other.allowFriendRequests) throw new ApiError(403, "Пользователь запретил добавлять себя в друзья");
      if (exists) throw new ApiError(409, "Пользователь уже у вас в друзьях");
      db.friendships.push({ ownerId: u.id, friendId });
      return [201, summary(other)];
    }
    if (method === "delete") {
      if (!exists) throw new ApiError(404, "Этого пользователя нет в друзьях");
      db.friendships = db.friendships.filter((f) => !(f.ownerId === u.id && f.friendId === friendId));
      return [204, ""];
    }
  }
  if (method === "get" && path === "/users/candidates") {
    const u = me();
    const friendIds = new Set(db.friendships.filter((f) => f.ownerId === u.id).map((f) => f.friendId));
    return [200, db.users
      .filter((x) => x.allowFriendRequests && x.id !== u.id && !friendIds.has(x.id) && has(x.login, q))
      .sort((a, b) => a.login.localeCompare(b.login))
      .map(summary)];
  }
  if (method === "get" && (m = path.match(/^\/users\/(\d+)\/films$/))) {
    const u = me();
    const other = db.users.find((x) => x.id === Number(m[1]));
    if (!other) throw new ApiError(404, "Пользователь не найден");
    if (other.id !== u.id) {
      if (!db.friendships.some((f) => f.ownerId === u.id && f.friendId === other.id))
        throw new ApiError(403, "Коллекцию можно смотреть только у друзей");
      if (!other.collectionPublic) throw new ApiError(403, "Пользователь скрыл свою коллекцию");
    }
    return [200, collection(other.id, q)];
  }

  throw new ApiError(404, "Не найдено");
}

export default async function demoAdapter(config) {
  await new Promise((r) => setTimeout(r, 120)); // имитация сети
  const method = (config.method || "get").toLowerCase();
  const path = config.url.replace(/^\/api/, "").split("?")[0];
  const q = (config.params?.q ?? "").toString();
  let body = {};
  if (typeof config.data === "string" && config.data) body = JSON.parse(config.data);
  else if (config.data) body = config.data;

  try {
    const [status, data] = handle(method, path, q, body);
    save();
    return { data, status, statusText: "OK", headers: {}, config, request: {} };
  } catch (e) {
    if (!(e instanceof ApiError)) throw e;
    const response = { data: { message: e.message }, status: e.status, statusText: "", headers: {}, config, request: {} };
    throw new AxiosError(e.message, AxiosError.ERR_BAD_REQUEST, config, {}, response);
  }
}

export function resetDemo() {
  db = seed();
  save();
}
