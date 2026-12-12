import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api, { errorMessage } from "../api/client";
import Message, { ok, fail } from "../components/Message";

function AuthPage({ setUser }) {
  const [mode, setMode] = useState("login");
  const [form, setForm] = useState({ login: "", email: "", password: "" });
  const [msg, setMsg] = useState(null);
  const navigate = useNavigate();

  const onChange = (e) => setForm((f) => ({ ...f, [e.target.name]: e.target.value }));

  const submit = async (e) => {
    e.preventDefault();
    setMsg(null);
    try {
      if (mode === "register") {
        await api.post("/auth/register", form);
        setMsg(ok("Аккаунт создан, теперь можно войти."));
        setMode("login");
        return;
      }
      const res = await api.post("/auth/login", { login: form.login, password: form.password });
      setUser(res.data);
      navigate("/");
    } catch (err) {
      setMsg(fail(errorMessage(err)));
    }
  };

  return (
    <div className="card auth-card">
      <div className="page-title">{mode === "login" ? "Вход" : "Регистрация"}</div>
      <p className="page-subtitle">
        Войдите, чтобы собирать свою коллекцию, ставить оценки и смотреть коллекции друзей.
      </p>

      <div className="chips-row" style={{ marginBottom: 16 }}>
        <div className={"chip " + (mode === "login" ? "chip-active" : "")} onClick={() => setMode("login")}>
          Вход
        </div>
        <div className={"chip " + (mode === "register" ? "chip-active" : "")} onClick={() => setMode("register")}>
          Регистрация
        </div>
      </div>

      <form onSubmit={submit}>
        <div className="input-row">
          <label>Логин</label>
          <input name="login" value={form.login} onChange={onChange} autoComplete="username" required />
        </div>
        {mode === "register" && (
          <div className="input-row">
            <label>Email</label>
            <input type="email" name="email" value={form.email} onChange={onChange} required />
          </div>
        )}
        <div className="input-row">
          <label>Пароль{mode === "register" && " (от 6 символов)"}</label>
          <input
            type="password"
            name="password"
            value={form.password}
            onChange={onChange}
            autoComplete={mode === "login" ? "current-password" : "new-password"}
            minLength={mode === "register" ? 6 : undefined}
            required
          />
        </div>
        <button type="submit" className="btn" style={{ marginTop: 8 }}>
          {mode === "login" ? "Войти" : "Зарегистрироваться"}
        </button>
        <Message msg={msg} />
      </form>

      <p className="muted" style={{ marginTop: 14 }}>
        Демо-аккаунты: <b>anna</b> / demo123, <b>max</b> / demo123, администратор <b>admin</b> / admin123.
      </p>
    </div>
  );
}

export default AuthPage;
