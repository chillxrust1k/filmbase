import { useState } from "react";

function SearchBar({ label, placeholder, onSearch }) {
  const [value, setValue] = useState("");
  const submit = (e) => {
    e.preventDefault();
    onSearch(value.trim());
  };
  return (
    <form onSubmit={submit} className="input-inline">
      <div className="input-row">
        <label>{label}</label>
        <input placeholder={placeholder} value={value} onChange={(e) => setValue(e.target.value)} />
      </div>
      <div className="search-btn">
        <button type="submit" className="btn btn-secondary">Найти</button>
      </div>
    </form>
  );
}

export default SearchBar;
