import { useEffect, useState } from "react";
import { Routes, Route, Navigate } from "react-router-dom";
import Header from "./components/Header";
import CatalogPage from "./pages/CatalogPage";
import AuthPage from "./pages/AuthPage";
import MyFilmsPage from "./pages/MyFilmsPage";
import FriendsPage from "./pages/FriendsPage";
import AccountPage from "./pages/AccountPage";
import api from "./api/client";

function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // заодно получаем CSRF-cookie для последующих POST-запросов
    api
      .get("/auth/me")
      .then((res) => setUser(res.status === 200 ? res.data : null))
      .catch(() => setUser(null))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="app-shell">
        <div className="card">
          <div className="page-title">Загрузка…</div>
          <p className="page-subtitle">Подключаемся к серверу.</p>
        </div>
      </div>
    );
  }

  const privateRoute = (el) => (user ? el : <Navigate to="/auth" replace />);

  return (
    <div className="app-shell">
      <Header user={user} setUser={setUser} />
      <Routes>
        <Route path="/" element={<CatalogPage user={user} />} />
        <Route path="/auth" element={user ? <Navigate to="/" replace /> : <AuthPage setUser={setUser} />} />
        <Route path="/my-films" element={privateRoute(<MyFilmsPage />)} />
        <Route path="/friends" element={privateRoute(<FriendsPage />)} />
        <Route path="/account" element={privateRoute(<AccountPage user={user} setUser={setUser} />)} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </div>
  );
}

export default App;
