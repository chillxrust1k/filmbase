import { useState } from "react";
import api, { errorMessage } from "../api/client";
import Message, { ok, fail } from "../components/Message";

function Toggle({ checked, onChange }) {
  return (
    <div
      role="switch"
      aria-checked={checked}
      tabIndex={0}
      className={"switch-toggle " + (checked ? "on" : "")}
      onClick={() => onChange(!checked)}
      onKeyDown={(e) => (e.key === " " || e.key === "Enter") && onChange(!checked)}
    >
      <div className="switch-toggle-circle" />
    </div>
  );
}

function AccountPage({ user, setUser }) {
  const [settings, setSettings] = useState({
    allowFriendRequests: user.allowFriendRequests,
    collectionPublic: user.collectionPublic,
  });
  const [settingsMsg, setSettingsMsg] = useState(null);
  const [pass, setPass] = useState({ oldPassword: "", newPassword: "", confirm: "" });
  const [passMsg, setPassMsg] = useState(null);

  const saveSettings = async () => {
    setSettingsMsg(null);
    try {
      const res = await api.put("/me/settings", settings);
      setUser(res.data);
      setSettingsMsg(ok("Настройки сохранены"));
    } catch (err) {
      setSettingsMsg(fail(errorMessage(err)));
    }
  };

  const onPassChange = (e) => setPass((p) => ({ ...p, [e.target.name]: e.target.value }));

  const changePassword = async (e) => {
    e.preventDefault();
    setPassMsg(null);
    if (pass.newPassword !== pass.confirm) {
      setPassMsg(fail("Новый пароль и подтверждение не совпадают"));
      return;
    }
    try {
      await api.post("/me/password", { oldPassword: pass.oldPassword, newPassword: pass.newPassword });
      setPassMsg(ok("Пароль изменён"));
      setPass({ oldPassword: "", newPassword: "", confirm: "" });
    } catch (err) {
      setPassMsg(fail(errorMessage(err)));
    }
  };

  return (
    <div className="card">
      <div className="page-title">Аккаунт</div>
      <div style={{ marginBottom: 18 }}>
        <div className="status-badge">
          <div className="status-dot" />
          <span>
            {user.login}
            {user.role === "ADMIN" && " · администратор"}
          </span>
        </div>
        <div className="muted" style={{ marginTop: 6 }}>Email: {user.email}</div>
      </div>

      <div className="flex-row">
        <div className="flex-col">
          <h3>Приватность</h3>
          <div className="switch-row">
            <label>Разрешить добавлять меня в друзья</label>
            <Toggle
              checked={settings.allowFriendRequests}
              onChange={(v) => setSettings((s) => ({ ...s, allowFriendRequests: v }))}
            />
          </div>
          <div className="switch-row">
            <label>Показывать мою коллекцию друзьям</label>
            <Toggle
              checked={settings.collectionPublic}
              onChange={(v) => setSettings((s) => ({ ...s, collectionPublic: v }))}
            />
          </div>
          <button className="btn" onClick={saveSettings}>Сохранить настройки</button>
          <Message msg={settingsMsg} />
        </div>

        <div className="flex-col">
          <h3>Смена пароля</h3>
          <form onSubmit={changePassword}>
            <div className="input-row">
              <label>Текущий пароль</label>
              <input type="password" name="oldPassword" value={pass.oldPassword} onChange={onPassChange}
                     autoComplete="current-password" required />
            </div>
            <div className="input-row">
              <label>Новый пароль</label>
              <input type="password" name="newPassword" value={pass.newPassword} onChange={onPassChange}
                     autoComplete="new-password" minLength={6} required />
            </div>
            <div className="input-row">
              <label>Повторите новый пароль</label>
              <input type="password" name="confirm" value={pass.confirm} onChange={onPassChange}
                     autoComplete="new-password" required />
            </div>
            <button type="submit" className="btn">Изменить пароль</button>
            <Message msg={passMsg} />
          </form>
        </div>
      </div>
    </div>
  );
}

export default AccountPage;
