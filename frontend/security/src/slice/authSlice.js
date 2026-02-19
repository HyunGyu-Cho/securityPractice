import { parseJwt } from "../utils/jwtUtil";

export const initialAuthState = {
  initialized: false,
  loading: false,
  isAuthenticated: false,
  accessToken: "",
  user: null,
  error: "",
};

export const AUTH_ACTIONS = {
  INIT: "auth/init",
  START: "auth/start",
  FINISH: "auth/finish",
  LOGIN_SUCCESS: "auth/loginSuccess",
  ERROR: "auth/error",
  LOGOUT: "auth/logout",
};

function createUserFromToken(token) {
  const payload = parseJwt(token);
  if (!payload) {
    return null;
  }

  return {
    email: payload.email || "",
    nickname: payload.nickname || "",
    roles: payload.roleNames || [],
  };
}

export function authReducer(state, action) {
  switch (action.type) {
    case AUTH_ACTIONS.INIT:
      return {
        ...state,
        initialized: true,
        isAuthenticated: Boolean(action.payload.token),
        accessToken: action.payload.token || "",
        user: action.payload.token ? createUserFromToken(action.payload.token) : null,
        error: "",
      };
    case AUTH_ACTIONS.START:
      return {
        ...state,
        loading: true,
        error: "",
      };
    case AUTH_ACTIONS.FINISH:
      return {
        ...state,
        loading: false,
        initialized: true,
        error: "",
      };
    case AUTH_ACTIONS.LOGIN_SUCCESS:
      return {
        ...state,
        loading: false,
        initialized: true,
        isAuthenticated: true,
        accessToken: action.payload.token,
        user: createUserFromToken(action.payload.token),
        error: "",
      };
    case AUTH_ACTIONS.ERROR:
      return {
        ...state,
        loading: false,
        initialized: true,
        error: action.payload.message || "Request failed",
      };
    case AUTH_ACTIONS.LOGOUT:
      return {
        ...initialAuthState,
        initialized: true,
      };
    default:
      return state;
  }
}
