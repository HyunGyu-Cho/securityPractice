import { useCallback, useEffect, useReducer } from "react";
import { login, logout, refresh, signup } from "./api/authAPI";
import { AUTH_ACTIONS, authReducer, initialAuthState } from "./slice/authSlice";

export function useAuthStore() {
  const [state, dispatch] = useReducer(authReducer, initialAuthState);

  const refreshAccessToken = useCallback(async () => {
    const result = await refresh();
    if (!result.accessToken) {
      throw new Error("No access token returned");
    }
    dispatch({ type: AUTH_ACTIONS.LOGIN_SUCCESS, payload: { token: result.accessToken } });
    return result.accessToken;
  }, []);

  const initialize = useCallback(async () => {
    try {
      const token = await refreshAccessToken();
      dispatch({ type: AUTH_ACTIONS.INIT, payload: { token } });
    } catch (error) {
      dispatch({ type: AUTH_ACTIONS.INIT, payload: { token: "" } });
    }
  }, [refreshAccessToken]);

  useEffect(() => {
    initialize();
  }, [initialize]);

  const loginAction = useCallback(
    async ({ email, password }) => {
      dispatch({ type: AUTH_ACTIONS.START });
      try {
        const result = await login({ email, password });
        dispatch({ type: AUTH_ACTIONS.LOGIN_SUCCESS, payload: { token: result.accessToken } });
      } catch (error) {
        dispatch({ type: AUTH_ACTIONS.ERROR, payload: { message: error.message } });
        throw error;
      }
    },
    []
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
      dispatch({ type: AUTH_ACTIONS.LOGOUT });
    }
  }, []);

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
