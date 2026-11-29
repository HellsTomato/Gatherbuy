import { ArrowRight, Box, LayoutGrid, Plus, UsersRound } from 'lucide-react';
import { Link } from 'react-router-dom';
import heroImage from '../assets/gatherbuy-box.webp';
import { Empty, Loading, RequestError } from '../components/Ui';
import { useQuery } from '../services/useRequest';
import { useSession } from './SessionProvider';
import { loadPurchases } from './purchases/Catalog';
import { PurchaseCard } from './purchases/PurchaseCard';

const steps = [
  { icon: LayoutGrid, name: 'Выберите покупку', text: 'В каталоге видны цена, срок набора и свободные места.' },
  { icon: UsersRound, name: 'Вступите в группу', text: 'Следите за набором и получайте уведомления об изменениях.' },
  { icon: Box, name: 'Закажите вместе', text: 'Когда группа собрана, организатор подтверждает покупку.' },
];

function ActivePurchases() {
  const session = useSession();
  const query = useQuery(loadPurchases, session.status === 'active');
  const purchases = query.data?.purchases ?? [];

  return (
    <section className="home-purchases" aria-labelledby="active-title">
      <div className="section-heading">
        <h2 id="active-title">Актуальные покупки</h2>
        <Link className="text-link section-link" to="/catalog">Весь каталог <ArrowRight size={19} aria-hidden="true" /></Link>
      </div>
      {(query.loading || session.status === 'checking') && <Loading label="Загружаем покупки…" />}
      {query.error && <RequestError error={query.error} retry={query.retry} />}
      {session.status === 'error' && <RequestError error={session.error} retry={session.retry} />}
      {session.status === 'guest' && (
        <div className="catalog-invite">
          <span className="state-icon"><LayoutGrid size={24} aria-hidden="true" /></span>
          <div><h3>Покупки открываются после входа</h3><p>Войдите, чтобы увидеть товары и свободные места.</p></div>
          <Link className="button button-secondary" to="/catalog">Войти и посмотреть <ArrowRight size={17} aria-hidden="true" /></Link>
        </div>
      )}
      {query.data && (purchases.length > 0 ? (
        <div className="purchase-grid">{purchases.slice(0, 3).map((purchase) => <PurchaseCard key={purchase.id} purchase={purchase} />)}</div>
      ) : (
        <Empty title="Активных покупок пока нет" action={<Link className="button button-primary" to="/purchases/new">Создать покупку</Link>}>
          Вы можете начать первый совместный заказ.
        </Empty>
      ))}
    </section>
  );
}

export function Home() {
  return (
    <div className="container home">
      <section className="hero" aria-labelledby="home-title">
        <div className="hero-content">
          <h1 id="home-title">Покупайте<br />вместе</h1>
          <p>Найдите людей для общего заказа или соберите свою группу. Товар, цена и условия видны заранее.</p>
          <div className="hero-actions">
            <Link className="button button-primary" to="/catalog">Смотреть покупки <ArrowRight size={19} aria-hidden="true" /></Link>
            <Link className="button button-secondary" to="/purchases/new"><Plus size={19} aria-hidden="true" /> Создать покупку</Link>
          </div>
        </div>
        <img className="hero-image" src={heroImage} alt="Коробка с продуктами для совместного заказа"
          width="1200" height="900" fetchPriority="high" />
      </section>
      <section id="how-it-works" className="how-section" aria-labelledby="how-title">
        <h2 id="how-title" className="visually-hidden">Как это работает</h2>
        <ol className="steps">
          {steps.map(({ icon: Icon, name, text }) => (
            <li key={name}>
              <span className="step-icon"><Icon size={22} aria-hidden="true" /></span>
              <div><h3>{name}</h3><p>{text}</p></div>
            </li>
          ))}
        </ol>
      </section>
      <ActivePurchases />
    </div>
  );
}
