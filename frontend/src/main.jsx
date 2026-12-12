import React from "react";
import ReactDOM from "react-dom/client";
import { BrowserRouter, HashRouter } from "react-router-dom";
import { DEMO } from "./api/client";
import App from "./App";
import "./index.css";
import { applyTheme, initialTheme } from "./theme";
import { reloadIfStale } from "./freshness";

applyTheme(initialTheme());
reloadIfStale();

ReactDOM.createRoot(document.getElementById("root")).render(
  <React.StrictMode>
    {/* На GitHub Pages нет серверной маршрутизации, поэтому в демо используем адреса с # */}
    {DEMO ? (
      <HashRouter>
        <App />
      </HashRouter>
    ) : (
      <BrowserRouter>
        <App />
      </BrowserRouter>
    )}
  </React.StrictMode>
);
