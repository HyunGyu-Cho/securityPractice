import "./App.css";
import HomePage from "./pages/HomePage";
import LoginPage from "./pages/LoginPage";
import { useAuthStore } from "./store";

function App() {
  const { state, actions } = useAuthStore();

  if (!state.initialized) {
    return <main className="page-wrap"><p>Initializing auth...</p></main>;
  }

  if (!state.isAuthenticated) {
    return (
      <LoginPage
        loading={state.loading}
        error={state.error}
        onLogin={actions.login}
        onSignup={actions.signup}
      />
    );
  }

  return (
    <HomePage
      user={state.user}
      token={state.accessToken}
      loading={state.loading}
      error={state.error}
      onRefresh={actions.refresh}
      onLogout={actions.logout}
    />
  );
}

export default App;
