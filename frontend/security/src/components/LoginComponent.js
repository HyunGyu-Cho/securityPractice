import { useState } from "react";

const defaultLogin = {
  email: "",
  password: "",
};

const defaultSignup = {
  email: "",
  password: "",
  nickname: "",
};

function LoginComponent({ loading, error, onLogin, onSignup }) {
  const [mode, setMode] = useState("login");
  const [loginForm, setLoginForm] = useState(defaultLogin);
  const [signupForm, setSignupForm] = useState(defaultSignup);

  const submitLogin = async (event) => {
    event.preventDefault();
    await onLogin(loginForm);
  };

  const submitSignup = async (event) => {
    event.preventDefault();
    try {
      await onSignup(signupForm);
      const moveToLogin = window.confirm("회원가입이 완료되었습니다. 로그인 화면으로 이동할까요?");
      if (moveToLogin) {
        setLoginForm((prev) => ({ ...prev, email: signupForm.email }));
        setMode("login");
      }
      setSignupForm(defaultSignup);
    } catch (error) {
      // Errors are handled by auth state.
    }
  };

  return (
    <div className="auth-card">
      <div className="auth-tabs">
        <button className={mode === "login" ? "active" : ""} type="button" onClick={() => setMode("login")}>Login</button>
        <button className={mode === "signup" ? "active" : ""} type="button" onClick={() => setMode("signup")}>Signup</button>
      </div>

      {mode === "login" ? (
        <form className="auth-form" onSubmit={submitLogin}>
          <label>Email</label>
          <input
            type="email"
            value={loginForm.email}
            onChange={(event) => setLoginForm((prev) => ({ ...prev, email: event.target.value }))}
            required
          />
          <label>Password</label>
          <input
            type="password"
            value={loginForm.password}
            onChange={(event) => setLoginForm((prev) => ({ ...prev, password: event.target.value }))}
            required
          />
          <button type="submit" disabled={loading}>Login</button>
        </form>
      ) : (
        <form className="auth-form" onSubmit={submitSignup}>
          <label>Email</label>
          <input
            type="email"
            value={signupForm.email}
            onChange={(event) => setSignupForm((prev) => ({ ...prev, email: event.target.value }))}
            required
          />
          <label>Password</label>
          <input
            type="password"
            value={signupForm.password}
            onChange={(event) => setSignupForm((prev) => ({ ...prev, password: event.target.value }))}
            minLength={8}
            required
          />
          <label>Nickname</label>
          <input
            type="text"
            value={signupForm.nickname}
            onChange={(event) => setSignupForm((prev) => ({ ...prev, nickname: event.target.value }))}
            minLength={2}
            required
          />
          <button type="submit" disabled={loading}>Create account</button>
        </form>
      )}

      {error ? <p className="auth-error">{error}</p> : null}
    </div>
  );
}

export default LoginComponent;
