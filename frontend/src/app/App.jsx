import { useEffect, useRef } from 'react';
import { ArrowLeft, Bell, Box, CircleUserRound, LogOut, Plus } from 'lucide-react';
import { Link, NavLink, Route, Routes, useLocation } from 'react-router-dom';
import { PageHeading } from '../components/Ui';
import { AuthPage } from '../features/AuthPage';
import { Home } from '../features/Home';
import { ProtectedRoute, useSession } from '../features/SessionProvider';
import { Account, AccountPurchases, Profile } from '../features/account/Account';
import { Notifications } from '../features/account/Notifications';
import { Catalog } from '../features/purchases/Catalog';
import { PurchaseDetail } from '../features/purchases/PurchaseDetail';
import { CreatePurchase, EditPurchase } from '../features/purchases/PurchaseForm';

function Brand() {
  return (
    <Link to="/" aria-label="GatherBuy, главная" className="brand">
      <span className="brand-icon"><Box size={22} strokeWidth={2} aria-hidden="true" /></span>
      <span>GatherBuy</span>
    </Link>
  );
}

function Header() {
  const session = useSession();
  const location = useLocation();
  const authenticated = session.status === 'active';

  return (
    <header className="site-header">
      <div className="container header-inner">
        <Brand />
        <nav className="primary-nav" aria-label="Основная навигация">
          <NavLink to="/" end>Главная</NavLink>
          <NavLink to="/catalog">Каталог</NavLink>
          <Link to="/#how-it-works">Как это работает</Link>
        </nav>
        <div className="header-actions">
          {authenticated ? (
            <>
              <Link to="/purchases/new" className="button button-primary header-create" aria-label="Создать покупку">
                <Plus size={19} aria-hidden="true" /><span>Создать</span>
              </Link>
              <NavLink to="/account/notifications" className="icon-button" aria-label="Уведомления" title="Уведомления">
                <Bell size={21} aria-hidden="true" />
              </NavLink>
              <NavLink to="/account" end className="icon-button" aria-label="Личный кабинет" title={session.user.username}>
                <CircleUserRound size={22} aria-hidden="true" />
              </NavLink>
              <button className="icon-button" aria-label="Выйти" title="Выйти" onClick={session.signOut}>
                <LogOut size={20} aria-hidden="true" />
              </button>
            </>
          ) : session.status !== 'checking' && (
            <>
              <Link to="/login" className="button button-quiet"
                state={location.pathname === '/register' ? location.state : undefined}>Войти</Link>
              <Link to="/register" className="button button-primary header-register"
                state={location.pathname === '/login' ? { from: location.state?.from } : undefined}>Регистрация</Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}

function Footer() {
  return (
    <footer className="site-footer">
      <div className="container footer-inner">
        <Brand />
        <p>Сервис совместных покупок</p>
        <nav aria-label="Ссылки в подвале">
          <Link to="/catalog">Каталог</Link>
          <Link to="/#how-it-works">Как это работает</Link>
        </nav>
      </div>
    </footer>
  );
}

function NotFound() {
  return (
    <div className="container page missing-page">
      <span className="missing-code" aria-hidden="true">404</span>
      <PageHeading title="Страница не найдена">Проверьте адрес или вернитесь на главную.</PageHeading>
      <Link className="button button-primary" to="/"><ArrowLeft size={18} aria-hidden="true" /> На главную</Link>
    </div>
  );
}

export function App() {
  const location = useLocation();
  const main = useRef(null);
  const previousPath = useRef(location.pathname);

  useEffect(() => {
    if (location.hash === '#how-it-works') {
      document.getElementById('how-it-works')?.scrollIntoView();
    } else if (previousPath.current !== location.pathname) {
      main.current?.focus({ preventScroll: true });
      window.scrollTo(0, 0);
    }
    previousPath.current = location.pathname;
  }, [location.pathname, location.hash, location.key]);

  return (
    <>
      <a className="skip-link" href="#main-content">Перейти к содержанию</a>
      <Header />
      <main id="main-content" ref={main} tabIndex={-1}>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<AuthPage key="login" />} />
          <Route path="/register" element={<AuthPage key="register" register />} />
          <Route element={<ProtectedRoute />}>
            <Route path="/catalog" element={<Catalog />} />
            <Route path="/purchases/new" element={<CreatePurchase />} />
            <Route path="/purchases/:id" element={<PurchaseDetail />} />
            <Route path="/purchases/:id/edit" element={<EditPurchase />} />
            <Route path="/account" element={<Account />}>
              <Route index element={<Profile />} />
              <Route path="created" element={<AccountPurchases type="created" />} />
              <Route path="joined" element={<AccountPurchases type="joined" />} />
              <Route path="history" element={<AccountPurchases type="history" />} />
              <Route path="notifications" element={<Notifications />} />
              <Route path="*" element={<NotFound />} />
            </Route>
          </Route>
          <Route path="*" element={<NotFound />} />
        </Routes>
      </main>
      <Footer />
    </>
  );
}
