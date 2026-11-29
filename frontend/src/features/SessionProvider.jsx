import { createContext, useContext, useEffect, useState } from 'react';
import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { authApi, usersApi } from '../services/api';
import { getAccessToken, onSessionExpired, setAccessToken } from '../services/session';
import { Loading, RequestError } from '../components/Ui';

const SessionContext = createContext(null);

export function SessionProvider({ children }) {
  const [state, setState] = useState(() => ({ status: getAccessToken() ? 'checking' : 'guest' }));
  const [attempt, setAttempt] = useState(0);

  useEffect(() => onSessionExpired(() => setState({ status: 'guest' })), []);
  useEffect(() => {
    const token = getAccessToken();
    if (!token) return;
    const controller = new AbortController();

    usersApi.getCurrentUser({}, { signal: controller.signal }).then(
      ({ user }) => {
        if (!controller.signal.aborted && token === getAccessToken()) {
          setState({ status: 'active', user });
        }
      },
      (error) => {
        if (!controller.signal.aborted && token === getAccessToken()) {
          setState({ status: 'error', error });
        }
      },
    );
    return () => controller.abort();
  }, [attempt]);

  async function signIn(credentials) {
    const { token, userId, username, email, role } = await authApi.login(credentials);
    if (!token || !userId) throw new Error('Missing login response');
    setAccessToken(token);
    setState({ status: 'active', user: { id: userId, username, email, role } });
  }

  function signOut() {
    setAccessToken('');
    setState({ status: 'guest' });
  }

  function retry() {
    setState({ status: 'checking' });
    setAttempt((value) => value + 1);
  }

  function setUser(user) {
    setState((current) => current.status === 'active' && current.user.id === user.id
      ? { ...current, user }
      : current);
  }

  return (
    <SessionContext.Provider value={{ ...state, signIn, signOut, retry, setUser }}>
      {children}
    </SessionContext.Provider>
  );
}

export function useSession() {
  return useContext(SessionContext);
}

export function ProtectedRoute() {
  const session = useSession();
  const location = useLocation();

  if (session.status === 'guest') {
    return <Navigate to="/login" replace state={{ from: location.pathname + location.search }} />;
  }
  if (session.status === 'checking') {
    return <div className="container page"><Loading label="Проверяем сессию…" /></div>;
  }
  if (session.status === 'error') {
    return (
      <div className="container page">
        <RequestError error={session.error} retry={session.retry} />
        <button className="button button-secondary" onClick={session.signOut}>Войти снова</button>
      </div>
    );
  }
  return <Outlet />;
}
