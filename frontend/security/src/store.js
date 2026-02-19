import { useCallback, useEffect, useReducer } from "react";
import { login, logout, refresh, signup } from "./api/authAPI";
import { AUTH_ACTIONS, authReducer, initialAuthState } from "./slice/authSlice";
import { isTokenExpired } from "./utils/jwtUtil";

const ACCESS_TOKEN_KEY = "accessToken";

export function useAuthStore() {
  const [state, dispatch] = useReducer(authReducer, initialAuthState);

  const saveToken = useCallback((token) => {
    localStorage.setItem(ACCESS_TOKEN_KEY, token);
  }, []);

  const clearToken = useCallback(() => {
    localStorage.removeItem(ACCESS_TOKEN_KEY);
  }, []);

  const refreshAccessToken = useCallback(async () => {
    const result = await refresh();
    if (!result.accessToken) {
      throw new Error("No access token returned");
    }
    saveToken(result.accessToken);
    dispatch({ type: AUTH_ACTIONS.LOGIN_SUCCESS, payload: { token: result.accessToken } });
    return result.accessToken;
  }, [saveToken]);

  const initialize = useCallback(async () => {
    const savedToken = localStorage.getItem(ACCESS_TOKEN_KEY) || "";

    if (savedToken && !isTokenExpired(savedToken)) {
      dispatch({ type: AUTH_ACTIONS.INIT, payload: { token: savedToken } });
      return;
    }

    try {
      const token = await refreshAccessToken();
      dispatch({ type: AUTH_ACTIONS.INIT, payload: { token } });
    } catch (error) {
      clearToken();
      dispatch({ type: AUTH_ACTIONS.INIT, payload: { token: "" } });
    }
  }, [clearToken, refreshAccessToken]);

  useEffect(() => {
    initialize();
  }, [initialize]);

  const loginAction = useCallback(
    async ({ email, password }) => {
      dispatch({ type: AUTH_ACTIONS.START });
      try {
        const result = await login({ email, password });
        saveToken(result.accessToken);
        dispatch({ type: AUTH_ACTIONS.LOGIN_SUCCESS, payload: { token: result.accessToken } });
      } catch (error) {
        dispatch({ type: AUTH_ACTIONS.ERROR, payload: { message: error.message } });
        throw error;
      }
    },
    [saveToken]
  );

  const signupAction = useCallback(
    async ({ email, password, nickname }) => {
      dispatch({ type: AUTH_ACTIONS.START });
      try {
        await signup({ email, password, nickname });
        dispatch({ type: AUTH_ACTIONS.ERROR, payload: { message: "Signup success. Please login." } });
      } catch (error) {
        dispatch({ type: AUTH_ACTIONS.ERROR, payload: { message: error.message } });
        throw error;
      }
    },
    []
  );

  const logoutAction = useCallback(async () => {
    try {
      await logout();
    } finally {
      clearToken();
      dispatch({ type: AUTH_ACTIONS.LOGOUT });
    }
  }, [clearToken]);

  return {
    state,
    actions: {
      login: loginAction,
      signup: signupAction,
      logout: logoutAction,
      refresh: refreshAccessToken,
    },
  };
}
