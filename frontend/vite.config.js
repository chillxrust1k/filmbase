import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Уникальный номер сборки: клиент сверяет его с version.json и подгружает свежую версию,
// если браузер взял из кэша старую страницу (GitHub Pages кэширует HTML на 10 минут).
const BUILD_ID = Date.now().toString(36);

const versionFile = {
  name: "version-file",
  generateBundle() {
    this.emitFile({ type: "asset", fileName: "version.json", source: JSON.stringify({ build: BUILD_ID }) });
  },
};

// В разработке запросы /api проксируются на Spring Boot,
// поэтому cookie сессии и CSRF работают как на одном домене.
export default defineConfig({
  // для GitHub Pages сайт лежит в подпапке /filmbase/
  base: process.env.VITE_BASE || "/",
  plugins: [react(), versionFile],
  define: {
    __BUILD_ID__: JSON.stringify(BUILD_ID),
  },
  server: {
    port: 5173,
    proxy: {
      "/api": process.env.API_URL || "http://localhost:8080",
    },
  },
});
