import { useState } from 'react';
import { ArrowUpRight, CalendarDays, PackageOpen } from 'lucide-react';
import { Link } from 'react-router-dom';
import { formatPrice, formatShortDate, purchasePath, statuses, webUrl } from './purchase';

export function PurchaseImage({ purchase, eager = false }) {
  const url = webUrl(purchase.productImageUrl);
  const [failedUrl, setFailedUrl] = useState('');
  return (
    <div className="purchase-image">
      {url && url !== failedUrl
        ? <img src={url} alt={purchase.productName || purchase.title} loading={eager ? 'eager' : 'lazy'}
            referrerPolicy="no-referrer" onError={() => setFailedUrl(url)} />
        : <PackageOpen size={44} strokeWidth={1.35} aria-hidden="true" />}
    </div>
  );
}

export function Status({ status }) {
  const entry = statuses[status] ?? { label: 'Статус неизвестен', tone: 'unknown' };
  return <span className={`status status-${entry.tone}`}>{entry.label}</span>;
}

export function Progress({ purchase }) {
  const { currentParticipants: current, minParticipants: minimum, maxParticipants: maximum } = purchase;
  const max = Math.max(1, maximum);
  return (
    <div className="progress">
      <div className="progress-label"><span>Участники</span><b>{current} из {maximum}</b></div>
      <div className="progress-track">
        <progress aria-label="Участники" max={max} value={current}>{current} из {maximum}</progress>
        {minimum < maximum && (
          <span className="progress-mark" style={{ insetInlineStart: `${minimum / max * 100}%` }} />
        )}
      </div>
      <small>Минимум для заказа: {minimum}</small>
    </div>
  );
}

export function PurchaseCard({ purchase }) {
  return (
    <article className="purchase-card">
      <div className="card-visual">
        <PurchaseImage purchase={purchase} />
        <Status status={purchase.status} />
      </div>
      <div className="card-body">
        <h3><Link to={purchasePath(purchase.id)}>{purchase.title}</Link></h3>
        <p className="card-subtitle">{purchase.productName}</p>
        <div className="card-price">{formatPrice(purchase.pricePerParticipant)} <span>за участника</span></div>
        <Progress purchase={purchase} />
        <div className="card-footer">
          <span><CalendarDays size={16} aria-hidden="true" /> до {formatShortDate(purchase.deadline)}</span>
          <ArrowUpRight size={20} aria-hidden="true" />
        </div>
      </div>
    </article>
  );
}
