import { useState } from 'react';
import { ArrowLeft, ArrowRight, Eye, EyeOff } from 'lucide-react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { BackLink, Field, Loading, Notice, RequestError } from '../components/Ui';
import { authApi } from '../services/api';
import { useMutation } from '../services/useRequest';
import { useSession } from './SessionProvider';
import heroImage from '../assets/gatherbuy-box.webp';

export function AuthPage({ register = false }) {
  const location = useLocation();
  const navigate = useNavigate();
  const session = useSession();
  const mutation = useMutation();
  const [visible, setVisible] = useState(false);
  const [validationError, setValidationError] = useState('');
  const from = location.state?.from;
  const next = typeof from === 'string' && /^\/(?![\/\\])/.test(from) ? from : '/catalog';

  if (session.status === 'active') return <Navigate to={next} replace />;

  function submit(event) {
    event.preventDefault();
    const values = new FormData(event.currentTarget);
    const email = values.get('email').trim();
    const password = values.get('password');
    const username = values.get('username')?.trim();
    if ((register && !username) || !password.trim()) {
      setValidationError('Заполните все поля.');
      return;
    }

    setValidationError('');
    mutation.run(async () => {
      if (register) {
        await authApi.register({ username, email, password });
        navigate('/login', {
          replace: true,
          state: { from: next, email, message: 'Аккаунт создан. Войдите, чтобы продолжить.' },
        });
      } else {
        await session.signIn({ email, password });
      }
    });
  }

  return (
    <div className="container page auth-layout">
      <div className="auth-art"><img src={heroImage} alt="" /></div>
      <section className="auth-content">
        <BackLink to="/" icon={ArrowLeft}>На главную</BackLink>
        <h1>{register ? 'Создать аккаунт' : 'Войти в GatherBuy'}</h1>
        <p>{register ? 'Присоединяйтесь к покупкам и собирайте свои заказы.' : 'Войдите, чтобы продолжить покупки.'}</p>
        {session.status === 'checking' ? <Loading label="Проверяем сессию…" /> : (
          <form onSubmit={submit}>
            {session.error && <RequestError error={session.error} retry={session.retry} />}
            <Notice>{location.state?.message}</Notice>
            <Notice error={validationError || mutation.error} />
            {register && (
              <Field label="Имя пользователя">
                <input name="username" autoComplete="username" maxLength={50} required />
              </Field>
            )}
            <Field label="Электронная почта">
              <input name="email" type="email" autoComplete="email" maxLength={255}
                defaultValue={location.state?.email} required />
            </Field>
            <Field label="Пароль" hint={register ? 'Не меньше 6 символов.' : undefined}>
              {(control) => (
                <span className="password-input">
                  <input {...control} name="password" type={visible ? 'text' : 'password'}
                    autoComplete={register ? 'new-password' : 'current-password'} minLength={register ? 6 : undefined} required />
                  <button className="icon-button" type="button" aria-label={visible ? 'Скрыть пароль' : 'Показать пароль'}
                    onClick={() => setVisible(!visible)}>
                    {visible ? <EyeOff size={19} aria-hidden="true" /> : <Eye size={19} aria-hidden="true" />}
                  </button>
                </span>
              )}
            </Field>
            <button className="button button-primary" disabled={mutation.busy}>
              {mutation.busy ? 'Подождите…' : register ? 'Зарегистрироваться' : 'Войти'} <ArrowRight size={18} aria-hidden="true" />
            </button>
          </form>
        )}
        <div className="auth-switch">
          {register ? 'Уже есть аккаунт?' : 'Ещё нет аккаунта?'}{' '}
          <Link className="text-link" to={register ? '/login' : '/register'} state={{ from: next }}>
            {register ? 'Войти' : 'Зарегистрироваться'}
          </Link>
        </div>
      </section>
    </div>
  );
}
