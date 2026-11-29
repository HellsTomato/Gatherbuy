import { useCallback, useState } from 'react';
import { Bell, Check, CheckCheck, ChevronRight } from 'lucide-react';
import { Link } from 'react-router-dom';
import { NotificationType } from '@proto/common/v1/common_pb';
import { Empty, Loading, Notice, RequestError } from '../../components/Ui';
import { notificationsApi } from '../../services/api';
import { useMutation, useQuery } from '../../services/useRequest';
import { formatDate, purchasePath } from '../purchases/purchase';

const titles = {
  [NotificationType.PARTICIPANT_JOINED]: 'К покупке присоединился участник',
  [NotificationType.MIN_PARTICIPANTS_REACHED]: 'Минимум участников набран',
  [NotificationType.MAX_PARTICIPANTS_REACHED]: 'Все места заняты',
  [NotificationType.PURCHASE_CANCELLED]: 'Покупка отменена',
  [NotificationType.PURCHASE_COMPLETED]: 'Покупка завершена',
  [NotificationType.PURCHASE_EXPIRED]: 'Срок набора истёк',
};

export function Notifications() {
  const [unreadOnly, setUnreadOnly] = useState(false);
  const load = useCallback((signal) => notificationsApi.listNotifications({ unreadOnly }, { signal }), [unreadOnly]);
  const query = useQuery(load);
  const mutation = useMutation();

  function markRead(id) {
    mutation.run(async () => {
      if (id) {
        const response = await notificationsApi.markNotificationRead({ notificationId: id });
        if (!response.success) throw new Error('Notification was not marked read');
      } else {
        await notificationsApi.markAllNotificationsRead({});
      }
      query.retry();
    });
  }

  return (
    <>
      <div className="account-toolbar">
        <h2 className="account-title">Уведомления {query.data?.unreadCount > 0 && (
          <span className="count-pill" aria-label={`${query.data.unreadCount} непрочитанных`}>{query.data.unreadCount}</span>
        )}</h2>
        <button className="button button-secondary" disabled={!query.data?.unreadCount || mutation.busy}
          onClick={() => markRead()}>
          <CheckCheck size={18} aria-hidden="true" /> Прочитать все
        </button>
      </div>
      <div className="filters notification-filters" role="group" aria-label="Показывать уведомления">
        <button className="filter" type="button" aria-pressed={!unreadOnly} onClick={() => setUnreadOnly(false)}>Все</button>
        <button className="filter" type="button" aria-pressed={unreadOnly} onClick={() => setUnreadOnly(true)}>Непрочитанные</button>
      </div>
      <Notice error={mutation.error} />
      {query.loading && <Loading label="Загружаем уведомления…" />}
      {query.error && <RequestError error={query.error} retry={query.retry} />}
      {query.data && (query.data.notifications.length === 0 ? (
        <Empty icon={Bell} title={unreadOnly ? 'Нет непрочитанных уведомлений' : 'Уведомлений пока нет'}>
          {unreadOnly ? 'Вы всё прочитали.' : 'Здесь будут новости о покупках, в которых вы участвуете.'}
        </Empty>
      ) : (
        <ul className="notification-list">
          {query.data.notifications.map((item) => (
            <li key={item.id} className={item.isRead ? '' : 'unread'}>
              <span className="state-icon"><Bell size={19} aria-hidden="true" /></span>
              <div className="notification-copy">
                <small>{formatDate(item.createdAt)}{!item.isRead && ' · Новое'}</small>
                <strong>{titles[item.type] ?? (item.title || 'Уведомление')}</strong>
                {item.message && <p>{item.message}</p>}
                {item.relatedPurchaseId && (
                  <Link className="text-link" to={purchasePath(item.relatedPurchaseId)}>
                    Открыть покупку <ChevronRight size={16} aria-hidden="true" />
                  </Link>
                )}
              </div>
              {!item.isRead && (
                <button className="icon-button" aria-label="Отметить как прочитанное" title="Отметить как прочитанное"
                  disabled={mutation.busy} onClick={() => markRead(item.id)}><Check size={19} aria-hidden="true" /></button>
              )}
            </li>
          ))}
        </ul>
      ))}
    </>
  );
}
