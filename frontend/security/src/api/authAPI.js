import { apiRequest } from "./axiosInstace";

export function signup({ email, password, nickname }) {
  return apiRequest("/api/auth/signup", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ email, password, nickname }),
  });
}

export function login({ email, password }) {
  const form = new URLSearchParams();
  form.set("username", email);
  form.set("password", password);

  return apiRequest("/api/auth/login", {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
    },
    body: form.toString(),
  });
}

export function refresh() {
  return apiRequest("/api/auth/refresh", {
    method: "POST",
  });
}

export function logout() {
  return apiRequest("/api/auth/logout", {
    method: "POST",
  });
}
