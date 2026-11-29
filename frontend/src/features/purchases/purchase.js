import { timestampDate } from '@bufbuild/protobuf/wkt';
import { PurchaseStatus } from '@proto/common/v1/common_pb';

export const statuses = {
  [PurchaseStatus.OPEN]: { label: 'Идёт набор', tone: 'open' },
  [PurchaseStatus.READY]: { label: 'Минимум набран', tone: 'ready' },
  [PurchaseStatus.FULL]: { label: 'Мест нет', tone: 'full' },
  [PurchaseStatus.COMPLETED]: { label: 'Завершена', tone: 'completed' },
  [PurchaseStatus.CANCELLED]: { label: 'Отменена', tone: 'cancelled' },
  [PurchaseStatus.EXPIRED]: { label: 'Срок истёк', tone: 'expired' },
};

export const activeStatuses = [PurchaseStatus.OPEN, PurchaseStatus.READY, PurchaseStatus.FULL];
export const historyStatuses = [PurchaseStatus.COMPLETED, PurchaseStatus.CANCELLED, PurchaseStatus.EXPIRED];
export const purchasePath = (id) => `/purchases/${encodeURIComponent(id)}`;

const shortDate = new Intl.DateTimeFormat('ru-RU', { day: 'numeric', month: 'short', year: 'numeric' });
const dateTime = new Intl.DateTimeFormat('ru-RU', { dateStyle: 'medium', timeStyle: 'short' });
const remainingTime = new Intl.RelativeTimeFormat('ru-RU', { numeric: 'always' });

export function formatPrice(money) {
  if (!money?.amount || !money.currencyCode) return '—';
  try {
    return new Intl.NumberFormat('ru-RU', {
      style: 'currency',
      currency: money.currencyCode,
      minimumFractionDigits: 0,
      maximumFractionDigits: 2,
    }).format(money.amount);
  } catch {
    return `${money.amount} ${money.currencyCode}`;
  }
}

export function formatDate(timestamp) {
  return timestamp ? dateTime.format(timestampDate(timestamp)) : '—';
}

export function formatShortDate(timestamp) {
  return timestamp ? shortDate.format(timestampDate(timestamp)) : '—';
}

export function formatRemaining(milliseconds) {
  const minutes = Math.floor(milliseconds / 60_000);
  if (minutes >= 2880) return remainingTime.format(Math.floor(minutes / 1440), 'day');
  if (minutes >= 60) return remainingTime.format(Math.floor(minutes / 60), 'hour');
  return minutes > 0 ? remainingTime.format(minutes, 'minute') : 'менее чем через минуту';
}

export function webUrl(value) {
  try {
    const url = new URL(value);
    return ['http:', 'https:'].includes(url.protocol) ? url.href : '';
  } catch {
    return '';
  }
}

export function filterPurchases(purchases, search, status) {
  const term = search.trim().toLocaleLowerCase('ru-RU');
  return purchases.filter((purchase) =>
    (status === null || purchase.status === status) &&
    [purchase.title, purchase.productName, purchase.description].some((text) =>
      text?.toLocaleLowerCase('ru-RU').includes(term),
    ),
  );
}
