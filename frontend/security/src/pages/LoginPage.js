import LoginComponent from "../components/LoginComponent";

function LoginPage({ loading, error, onLogin, onSignup }) {
  return (
    <main className="page-wrap">
      <h1>Security Practice</h1>
      <p>JWT + Spring Security auth flow test page</p>
      <LoginComponent loading={loading} error={error} onLogin={onLogin} onSignup={onSignup} />
    </main>
  );
}

export default LoginPage;
