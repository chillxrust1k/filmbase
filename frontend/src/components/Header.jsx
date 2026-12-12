import { NavLink, useNavigate } from "react-router-dom";
import api from "../api/client";

function Header({ user, setUser }) {
  const navigate = useNavigate();

  const logout = async () => {
    try {
      await api.post("/auth/logout");
    } catch {
      // даже если сервер недоступен, на клиенте выходим
    }
    setUser(null);
    navigate("/auth");
  };

  const link = ({ isActive }) => "nav-btn " + (isActive ? "nav-btn-active" : "");

  return (
    <div className="card">
      <div className="header-shell">
        <div className="logo-title">
          <span>FilmBase</span>
          <span>коллекция фильмов с друзьями</span>
        </div>
        <nav className="nav-row">
          <NavLink to="/" end className={link}>Каталог</NavLink>
          {user && (
            <>
              <NavLink to="/my-films" className={link}>Мои фильмы</NavLink>
              <NavLink to="/friends" className={link}>Друзья</NavLink>
              <NavLink to="/account" className={link}>{user.login}</NavLink>
              <button className="nav-btn" onClick={logout}>Выйти</button>
            </>
          )}
          {!user && <NavLink to="/auth" className={link}>Вход / Регистрация</NavLink>}
        </nav>
      </div>
    </div>
  );
}

export default Header;
