import { Bell, CalendarDays, ChevronRight, CircleUserRound, History, ListPlus, UsersRound } from 'lucide-react';
import { useState } from 'react';
import { Link, NavLink, Outlet } from 'react-router-dom';
import { UserRole } from '@proto/common/v1/common_pb';
import { Empty, Field, Loading, Notice, PageHeading, RequestError } from '../../components/Ui';
import { usersApi } from '../../services/api';
import { useMutation, useQuery } from '../../services/useRequest';
import { useSession } from '../SessionProvider';
import { formatPrice, formatShortDate, historyStatuses, purchasePath } from '../purchases/purchase';
import { Status } from '../purchases/PurchaseCard';

const sections = [
  { url: '/account', name: 'Профиль', icon: CircleUserRound },
  { url: '/account/created', name: 'Мои покупки', icon: ListPlus },
  { url: '/account/joined', name: 'Мои участия', icon: UsersRound },
  { url: '/account/history', name: 'История', icon: History },
  { url: '/account/notifications', name: 'Уведомления', icon: Bell },
];

export function Account() {
  return (
    <div className="container page">
      <PageHeading title="Личный кабинет" />
      <div className="account-layout">
        <nav className="account-nav" aria-label="Разделы личного кабинета">
          {sections.map(({ url, name, icon: Icon }) => (
            <NavLink key={url} to={url} end><Icon size={19} aria-hidden="true" /> {name}</NavLink>
          ))}
        </nav>
        <div className="account-content"><Outlet /></div>
      </div>
    </div>
  );
}

const loadProfile = (signal) => usersApi.getCurrentUser({}, { signal });

function ProfileForm({ user, onUpdate }) {
  const [formError, setFormError] = useState('');
  const [message, setMessage] = useState('');
  const mutation = useMutation();
  const [username, setUsername] = useState(user.username);

  function submit(event) {
    event.preventDefault();
    if (!username.trim()) {
      setFormError('Укажите имя пользователя.');
      return;
    }
    setFormError('');
    setMessage('');
    mutation.run(async () => {
      const { user: updated } = await usersApi.updateProfile({ username: username.trim() });
      if (!updated) throw new Error('Missing profile response');
      setUsername(updated.username);
      onUpdate(updated);
      setMessage('Профиль обновлён.');
    });
  }

  return (
    <form className="form-panel profile-form" onSubmit={submit}>
      <div className="profile-identity">
        <span className="avatar" aria-hidden="true">{user.username.slice(0, 1).toLocaleUpperCase('ru-RU') || '?'}</span>
        <div>
          <strong>{user.username}</strong>
          <span>{user.role === UserRole.ADMIN ? 'Администратор' : 'Участник GatherBuy'}</span>
        </div>
      </div>
      <Field label="Имя пользователя">
        <input name="username" autoComplete="username" maxLength={50} value={username}
          onChange={(event) => setUsername(event.target.value)} required />
      </Field>
      <Field label="Электронная почта">
        <input type="email" value={user.email} readOnly />
      </Field>
      <Notice error={formError || mutation.error} />
      <Notice>{message}</Notice>
      <button className="button button-primary" disabled={mutation.busy || username.trim() === user.username}>
        {mutation.busy ? 'Сохраняем…' : 'Сохранить профиль'}
      </button>
    </form>
  );
}

export function Profile() {
  const query = useQuery(loadProfile);
  const { setUser } = useSession();
  const [updatedProfile, setUpdatedProfile] = useState(null);
  const user = updatedProfile ?? query.data?.user;

  return (
    <>
      <h2 className="account-title">Профиль</h2>
      {query.loading && <Loading label="Загружаем профиль…" />}
      {query.error && <RequestError error={query.error} retry={query.retry} />}
      {user && <ProfileForm user={user} onUpdate={(updated) => {
        setUpdatedProfile(updated);
        setUser(updated);
      }} />}
    </>
  );
}

const loadCreated = (signal) => usersApi.getCreatedPurchases({}, { signal });
const loadJoined = (signal) => usersApi.getJoinedPurchases({}, { signal });
const loadHistory = async (signal) => {
  const [created, joined] = await Promise.all([loadCreated(signal), loadJoined(signal)]);
  const history = new Map();
  for (const purchase of [...created.purchases, ...joined.purchases]) {
    if (historyStatuses.includes(purchase.status)) history.set(purchase.id, purchase);
  }
  return {
    purchases: [...history.values()].sort((a, b) => Number(b.createdAt?.seconds ?? 0) - Number(a.createdAt?.seconds ?? 0)),
  };
};

const lists = {
  created: {
    load: loadCreated,
    title: 'Мои созданные покупки',
    empty: 'У вас пока нет созданных покупок',
    action: 'Создать покупку',
    href: '/purchases/new',
  },
  joined: {
    load: loadJoined,
    title: 'Покупки, в которых я участвую',
    empty: 'У вас пока нет участий',
    action: 'Открыть каталог',
    href: '/catalog',
  },
  history: {
    load: loadHistory,
    title: 'История покупок',
    empty: 'История пока пуста',
  },
};

export function AccountPurchases({ type }) {
  const { load, title, empty, action, href } = lists[type];
  const query = useQuery(load);
  const purchases = query.data?.purchases ?? [];

  return (
    <>
      <h2 className="account-title">{title}</h2>
      {query.loading && <Loading label="Загружаем покупки…" />}
      {query.error && <RequestError error={query.error} retry={query.retry} />}
      {query.data && (purchases.length > 0 ? (
        <ul className="account-purchases">
          {purchases.map((purchase) => (
            <li key={purchase.id}>
              <Link to={purchasePath(purchase.id)}>
                <div className="account-purchase-name">
                  <strong>{purchase.title}</strong>
                  <small><CalendarDays size={15} aria-hidden="true" /> до {formatShortDate(purchase.deadline)}</small>
                </div>
                <div className="account-purchase-data"><Status status={purchase.status} /><b>{formatPrice(purchase.pricePerParticipant)}</b></div>
                <ChevronRight size={20} aria-hidden="true" />
              </Link>
            </li>
          ))}
        </ul>
      ) : (
        <Empty title={empty} action={action && <Link className="button button-primary" to={href}>{action}</Link>}>
          {type === 'history' && 'Здесь появятся завершённые, отменённые и истёкшие покупки.'}
        </Empty>
      ))}
    </>
  );
}
