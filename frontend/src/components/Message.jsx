function Message({ msg }) {
  if (!msg) return null;
  return <div className={msg.ok ? "success-text" : "error-text"}>{msg.text}</div>;
}

export const ok = (text) => ({ ok: true, text });
export const fail = (text) => ({ ok: false, text });

export default Message;
