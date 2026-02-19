export function getCookie(name) {
  const target = `${name}=`;
  const parts = document.cookie.split(";");

  for (const part of parts) {
    const item = part.trim();
    if (item.startsWith(target)) {
      return decodeURIComponent(item.substring(target.length));
    }
  }

  return "";
}

export function setCookie(name, value, maxAgeSeconds = 3600) {
  document.cookie = `${name}=${encodeURIComponent(value)}; path=/; max-age=${maxAgeSeconds}`;
}

export function removeCookie(name) {
  document.cookie = `${name}=; path=/; max-age=0`;
}
