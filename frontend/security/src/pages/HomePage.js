function HomePage({ user, token, onRefresh, onLogout, loading, error }) {
  return (
    <main className="page-wrap">
      <div className="auth-card">
        <h2>Authenticated</h2>
        <p><strong>Email:</strong> {user?.email || "-"}</p>
        <p><strong>Nickname:</strong> {user?.nickname || "-"}</p>
        <p><strong>Roles:</strong> {(user?.roles || []).join(", ") || "-"}</p>

        <label>Access Token</label>
        <textarea readOnly value={token || ""} rows={6} />

        <div className="row-buttons">
          <button type="button" onClick={onRefresh} disabled={loading}>Refresh Access Token</button>
          <button type="button" onClick={onLogout}>Logout</button>
        </div>

        {error ? <p className="auth-error">{error}</p> : null}
      </div>
    </main>
  );
}

export default HomePage;
