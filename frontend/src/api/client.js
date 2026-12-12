import axios from "axios";
import demoAdapter from "./demoAdapter";

export const DEMO = import.meta.env.VITE_DEMO === "true";

// Обычный режим: cookie сессии отправляются автоматически (тот же домен),
// а axios сам подставляет CSRF-токен из cookie XSRF-TOKEN в заголовок X-XSRF-TOKEN.
// Демо-режим (GitHub Pages): запросы обрабатываются в браузере, см. demoAdapter.js.
const api = axios.create({
  baseURL: "/api",
  ...(DEMO ? { adapter: demoAdapter } : {}),
});

/** Достаёт понятное сообщение об ошибке из ответа сервера. */
export function errorMessage(err, fallback = "Ошибка соединения с сервером") {
  return err?.response?.data?.message || fallback;
}

export default api;
