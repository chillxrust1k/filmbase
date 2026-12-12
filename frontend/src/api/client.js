import axios from "axios";

// Cookie сессии отправляются автоматически (тот же домен),
// а axios сам подставляет CSRF-токен из cookie XSRF-TOKEN в заголовок X-XSRF-TOKEN.
const api = axios.create({ baseURL: "/api" });

/** Достаёт понятное сообщение об ошибке из ответа сервера. */
export function errorMessage(err, fallback = "Ошибка соединения с сервером") {
  return err?.response?.data?.message || fallback;
}

export default api;
