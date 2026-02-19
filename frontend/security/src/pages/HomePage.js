import { useEffect, useState } from "react";
import { parseJwt } from "../utils/jwtUtil";

const REFRESH_COOLDOWN_SECONDS = 5;

function HomePage({ user, token, onRefresh, onLogout, loading, error }) {
  const [now, setNow] = useState(Date.now());
  const [cooldownLeft, setCooldownLeft] = useState(0);

  useEffect(() => {
    const timerId = window.setInterval(() => {
      setNow(Date.now());
      setCooldownLeft((prev) => Math.max(0, prev - 1));
    }, 1000);

    return () => {
      window.clearInterval(timerId);
    };
  }, []);

  const payload = parseJwt(token || "");
  const expMs = payload?.exp ? payload.exp * 1000 : null;
  const expiresAt = expMs ? new Date(expMs) : null;

  const remainingMs = expMs ? Math.max(0, expMs - now) : 0;
  const remainingMinutes = Math.floor(remainingMs / 60000);
  const remainingSeconds = Math.floor((remainingMs % 60000) / 1000);
  const refreshDisabled = loading || cooldownLeft > 0;

  const handleRefresh = async () => {
    if (refreshDisabled) {
      return;
    }
    try {
      await onRefresh();
      setCooldownLeft(REFRESH_COOLDOWN_SECONDS);
    } catch (refreshError) {
      // Error message is handled by auth state.
    }
  };

  return (
    <main className="page-wrap">
      <div className="auth-card">
        <h2>Authenticated</h2>
        <p><strong>Email:</strong> {user?.email || "-"}</p>
        <p><strong>Nickname:</strong> {user?.nickname || "-"}</p>
        <p><strong>Roles:</strong> {(user?.roles || []).join(", ") || "-"}</p>

        <p><strong>Access Token Status:</strong> {token ? "Issued" : "Missing"}</p>
        <p><strong>Expires At:</strong> {expiresAt ? expiresAt.toLocaleString() : "-"}</p>
        <p><strong>Time Left:</strong> {token ? `${remainingMinutes}m ${remainingSeconds}s` : "-"}</p>

        <div className="row-buttons">
          <button type="button" onClick={handleRefresh} disabled={refreshDisabled}>
            {loading ? "Refreshing..." : cooldownLeft > 0 ? `Refresh (${cooldownLeft}s)` : "Refresh Access Token"}
          </button>
          <button type="button" onClick={onLogout}>Logout</button>
        </div>

        {error ? <p className="auth-error">{error}</p> : null}
      </div>
    </main>
  );
}

export default HomePage;
