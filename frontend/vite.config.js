import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// В разработке запросы /api проксируются на Spring Boot,
// поэтому cookie сессии и CSRF работают как на одном домене.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      "/api": process.env.API_URL || "http://localhost:8080",
    },
  },
});
