import { useCallback, useEffect, useRef, useState } from 'react';
import { timestampDate } from '@bufbuild/protobuf/wkt';
import { ArrowLeft, ArrowUpRight, CalendarDays, Check, PackageCheck, Pencil, UserRound, UsersRound } from 'lucide-react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { PurchaseStatus, UserRole } from '@proto/common/v1/common_pb';
import { BackLink, Empty, Loading, Notice, RequestError } from '../../components/Ui';
import { purchasesApi } from '../../services/api';
import { useMutation, useQuery } from '../../services/useRequest';
import { useSession } from '../SessionProvider';
import { Progress, PurchaseImage, Status } from './PurchaseCard';
import { activeStatuses, formatDate, formatPrice, formatRemaining, purchasePath, webUrl } from './purchase';

const actions = {
  join: { method: purchasesApi.joinPurchase, success: 'Вы присоединились к покупке.' },
  leave: { method: purchasesApi.leavePurchase, success: 'Вы вышли из покупки.' },
  complete: {
    method: purchasesApi.completePurchase,
    title: 'Завершить покупку?',
    description: 'Покупка перейдёт в историю участников.',
    label: 'Завершить покупку',
    success: 'Покупка завершена.',
  },
  cancel: {
    method: purchasesApi.cancelPurchase,
    title: 'Отменить покупку?',
    description: 'Участники получат уведомление об отмене.',
    label: 'Отменить покупку',
    success: 'Покупка отменена.',
  },
};

function ConfirmPurchaseAction({ action, confirm, close }) {
  const dialog = useRef(null);

  useEffect(() => {
    const element = dialog.current;
    element.showModal();
    return () => element.close();
  }, []);

  return (
    <dialog ref={dialog} className="confirm-dialog" aria-labelledby="confirm-title"
      aria-describedby="confirm-description" onCancel={close}>
      <h2 id="confirm-title">{actions[action].title}</h2>
      <p id="confirm-description">{actions[action].description}</p>
      <div className="form-actions">
        <button className="button button-secondary" autoFocus onClick={close}>Назад</button>
        <button className={`button ${action === 'cancel' ? 'button-danger' : 'button-primary'}`} onClick={confirm}>
          {actions[action].label}
        </button>
      </div>
    </dialog>
  );
}

function Detail({ id }) {
  const { user } = useSession();
  const location = useLocation();
  const [message, setMessage] = useState('');
  const [confirmation, setConfirmation] = useState(null);
  const [now, setNow] = useState(Date.now);
  const mutation = useMutation();
  const load = useCallback(async (signal) => {
    const options = { signal };
    const [details, members] = await Promise.all([
      purchasesApi.getPurchase({ purchaseId: id }, options),
      purchasesApi.getParticipants({ purchaseId: id }, options),
    ]);
    return { purchase: details.purchase, participants: members.participants };
  }, [id]);
  const query = useQuery(load);
  const purchase = query.data?.purchase;
  const deadline = purchase?.deadline ? timestampDate(purchase.deadline).getTime() : null;

  useEffect(() => {
    const currentTime = Date.now();
    if (deadline === null || deadline <= currentTime) return;
    const delay = Math.min(deadline - currentTime + 1, 60_000);
    const timer = setTimeout(() => setNow(Date.now()), delay);
    return () => clearTimeout(timer);
  }, [deadline, now]);

  function perform(action) {
    setConfirmation(null);
    setMessage('');
    mutation.run(async () => {
      try {
        const response = await actions[action].method({ purchaseId: id });
        if (!response.success) throw new Error('Action was not applied');
        setMessage(actions[action].success);
      } finally {
        query.retry();
      }
    });
  }

  function requestAction(action) {
    if (actions[action].title) setConfirmation(action);
    else perform(action);
  }

  const participants = query.data?.participants ?? [];
  const owner = purchase?.creatorId === user.id;
  const member = participants.some(({ userId }) => userId === user.id);
  const creator = participants.find(({ userId }) => userId === purchase?.creatorId);
  const active = activeStatuses.includes(purchase?.status);
  const complete = [PurchaseStatus.READY, PurchaseStatus.FULL].includes(purchase?.status);
  const remaining = deadline === null ? null : deadline - Math.max(now, Date.now());
  const deadlinePassed = remaining !== null && remaining <= 0;
  const join = !member && !owner && !deadlinePassed &&
    [PurchaseStatus.OPEN, PurchaseStatus.READY].includes(purchase?.status);
  const productUrl = webUrl(purchase?.productUrl);

  return (
    <div className="container page detail">
      <BackLink to="/catalog" icon={ArrowLeft}>Каталог покупок</BackLink>
      <Notice>{message || (!mutation.busy && !mutation.error && location.state?.message)}</Notice>
      <Notice error={mutation.error} />
      {query.loading && <Loading label="Загружаем покупку…" />}
      {query.error && <RequestError error={query.error} retry={query.retry} />}
      {purchase && (
        <>
          <div className="detail-grid">
            <section className="detail-panel" aria-labelledby="purchase-title">
              <Status status={purchase.status} />
              <h1 id="purchase-title">{purchase.title}</h1>
              <p className="detail-product">{purchase.productName}</p>
              <div className="detail-price">{formatPrice(purchase.pricePerParticipant)} <span>за участника</span></div>
              <Progress purchase={purchase} />
              <dl className="detail-facts">
                <div>
                  <dt><CalendarDays size={18} aria-hidden="true" /> Набор до</dt>
                  <dd>
                    {formatDate(purchase.deadline)}
                    {active && remaining > 0 && <small>Закроется {formatRemaining(remaining)}</small>}
                  </dd>
                </div>
                <div><dt><UserRound size={18} aria-hidden="true" /> Организатор</dt><dd>{creator?.username || (owner ? user.username : purchase.creatorId) || '—'}</dd></div>
              </dl>
              {member && <p className="participation"><Check size={17} aria-hidden="true" /> {owner ? 'Вы организатор' : 'Вы участвуете'}</p>}
              {active && deadlinePassed && !member && <p className="status-note">Срок набора закончился.</p>}
              <div className="purchase-actions">
                {join && (
                  <button className="button button-primary" disabled={mutation.busy} onClick={() => requestAction('join')}>
                    <UsersRound size={18} aria-hidden="true" /> Присоединиться
                  </button>
                )}
                {active && member && !owner && (
                  <button className="button button-secondary" disabled={mutation.busy} onClick={() => requestAction('leave')}>Выйти из покупки</button>
                )}
                {owner && complete && (
                  <button className="button button-primary" disabled={mutation.busy} onClick={() => requestAction('complete')}>
                    <PackageCheck size={18} aria-hidden="true" /> Завершить покупку
                  </button>
                )}
                {active && owner && (
                  <Link className="button button-secondary" to={`${purchasePath(id)}/edit`}>
                    <Pencil size={17} aria-hidden="true" /> Редактировать
                  </Link>
                )}
                {active && (owner || user.role === UserRole.ADMIN) && (
                  <button className="button button-danger-quiet" disabled={mutation.busy} onClick={() => requestAction('cancel')}>Отменить покупку</button>
                )}
              </div>
              {mutation.busy && <p className="subtle" role="status">Сохраняем изменения…</p>}
            </section>
            <div className="detail-description">
              <PurchaseImage purchase={purchase} eager />
              <section className="content-block">
                <h2>О покупке</h2>
                <p className="description-text">{purchase.description}</p>
                {productUrl && (
                  <a className="text-link" href={productUrl} target="_blank" rel="noreferrer">
                    Страница товара <ArrowUpRight size={17} aria-hidden="true" />
                  </a>
                )}
              </section>
            </div>
          </div>
          <section className="content-block participants">
            <h2>Участники <span className="count-pill">{participants.length}</span></h2>
            {participants.length === 0 ? <Empty title="Список участников пуст" /> : (
              <ul className="member-list">
                {participants.map((participant) => (
                  <li key={participant.userId}>
                    <span className="avatar" aria-hidden="true">{participant.username.slice(0, 1).toLocaleUpperCase('ru-RU') || '?'}</span>
                    <div>
                      <strong>{participant.username || 'Участник'}</strong>
                      <small>{participant.userId === purchase.creatorId ? 'Организатор' : 'Участник'}</small>
                    </div>
                    {participant.joinedAt && (
                      <time dateTime={timestampDate(participant.joinedAt).toISOString()}>{formatDate(participant.joinedAt)}</time>
                    )}
                  </li>
                ))}
              </ul>
            )}
          </section>
        </>
      )}
      {confirmation && (
        <ConfirmPurchaseAction action={confirmation} close={() => setConfirmation(null)}
          confirm={() => perform(confirmation)} />
      )}
    </div>
  );
}

export function PurchaseDetail() {
  const { id } = useParams();
  return <Detail key={id} id={id} />;
}
