import { useState } from 'react';
import { Plus, Search, X } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Empty, Loading, PageHeading, RequestError } from '../../components/Ui';
import { purchasesApi } from '../../services/api';
import { useQuery } from '../../services/useRequest';
import { PurchaseCard } from './PurchaseCard';
import { activeStatuses, filterPurchases, statuses } from './purchase';

export const loadPurchases = (signal) => purchasesApi.listPurchases({}, { signal });

export function Catalog() {
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState(null);
  const query = useQuery(loadPurchases);
  const purchases = query.data?.purchases ?? [];
  const visible = filterPurchases(purchases, search, status);

  function clear() {
    setSearch('');
    setStatus(null);
  }

  return (
    <div className="container page catalog">
      <PageHeading title="Каталог покупок" action={
        <Link className="button button-primary" to="/purchases/new"><Plus size={18} aria-hidden="true" /> Создать покупку</Link>
      }>
        Найдите товар и присоединитесь к совместному заказу.
      </PageHeading>
      <div className="catalog-controls">
        <div className="search-field">
          <Search size={20} aria-hidden="true" />
          <input type="search" aria-label="Поиск покупок" placeholder="Поиск по названию или товару" value={search}
            onChange={(event) => setSearch(event.target.value)} />
          {search && (
            <button type="button" className="icon-button" aria-label="Очистить поиск" onClick={() => setSearch('')}>
              <X size={17} aria-hidden="true" />
            </button>
          )}
        </div>
        <div className="filters" role="group" aria-label="Статус покупки">
          {[null, ...activeStatuses].map((value) => (
            <button className="filter" type="button" key={value ?? 'all'} aria-pressed={status === value}
              onClick={() => setStatus(value)}>
              {value === null ? 'Все покупки' : statuses[value].label}
            </button>
          ))}
        </div>
      </div>
      {query.loading && <Loading label="Загружаем покупки…" />}
      {query.error && <RequestError error={query.error} retry={query.retry} />}
      {query.data && (
        <>
          <p className="result-count" role="status">Найдено покупок: {visible.length}</p>
          {visible.length > 0 ? (
            <div className="purchase-grid">{visible.map((purchase) => <PurchaseCard key={purchase.id} purchase={purchase} />)}</div>
          ) : purchases.length > 0 || search || status !== null ? (
            <Empty icon={Search} title="Ничего не найдено" action={
              <button className="button button-secondary" onClick={clear}>Сбросить фильтры</button>
            }>Попробуйте другой запрос или выберите другой статус.</Empty>
          ) : (
            <Empty title="Активных покупок пока нет" action={
              <Link className="button button-primary" to="/purchases/new">Создать покупку</Link>
            }>Откройте набор для своего первого заказа.</Empty>
          )}
        </>
      )}
    </div>
  );
}
