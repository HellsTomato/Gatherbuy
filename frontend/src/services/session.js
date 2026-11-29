const key = 'gatherbuy.access-token';
const expiredListeners = new Set();

let accessToken = '';
try {
  accessToken = sessionStorage.getItem(key) ?? '';
} catch {
  // The current tab can still use an in-memory session when storage is disabled.
}

export function getAccessToken() {
  return accessToken;
}

export function setAccessToken(token) {
  accessToken = token;
  try {
    if (token) {
      sessionStorage.setItem(key, token);
    } else {
      sessionStorage.removeItem(key);
    }
  } catch {
    // Storage is optional for the current session.
  }
}

export function expireSession(token) {
  if (!token || token !== accessToken) return;
  setAccessToken('');
  for (const listener of expiredListeners) listener();
}

export function onSessionExpired(listener) {
  expiredListeners.add(listener);
  return () => expiredListeners.delete(listener);
}
