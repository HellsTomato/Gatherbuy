import { useCallback, useState } from 'react';
import { timestampDate, timestampFromDate } from '@bufbuild/protobuf/wkt';
import { ArrowLeft } from 'lucide-react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { BackLink, Empty, Field, Loading, Notice, PageHeading, RequestError } from '../../components/Ui';
import { purchasesApi } from '../../services/api';
import { useMutation, useQuery } from '../../services/useRequest';
import { useSession } from '../SessionProvider';
import { activeStatuses, formatPrice, purchasePath, webUrl } from './purchase';

function localDateValue(timestamp) {
  if (!timestamp) return '';
  const date = timestampDate(timestamp);
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60_000);
  return local.toISOString().slice(0, 16);
}

function PurchaseFields({ purchase }) {
  const [formError, setFormError] = useState('');
  const mutation = useMutation();
  const navigate = useNavigate();
  const backTo = purchase ? purchasePath(purchase.id) : '/catalog';

  function submit(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const get = (name) => form.get(name)?.trim() ?? '';
    const title = get('title');
    const description = get('description');
    const productName = get('productName');
    const productImageUrl = get('image');
    const productUrl = get('productUrl');
    const minParticipants = Number(get('minimum'));
    const maxParticipants = Number(get('maximum'));
    const dateValue = get('deadline');
    const deadline = dateValue === localDateValue(purchase?.deadline) && purchase?.deadline
      ? timestampDate(purchase.deadline)
      : new Date(dateValue);
    const amount = get('price').replace(',', '.');
    const currencyCode = get('currency').toUpperCase();

    if (!title || !description || (!purchase && !productName)) {
      setFormError('Укажите название покупки, товар и описание.');
    } else if ([productImageUrl, productUrl].some((url) => url && !webUrl(url))) {
      setFormError('Укажите полную ссылку, начинающуюся с https:// или http://.');
    } else if (!purchase && (!/^\d{1,17}(?:\.\d{1,2})?$/.test(amount) || Number(amount) <= 0 || !/^[A-Z]{3}$/.test(currencyCode))) {
      setFormError('Укажите цену выше нуля с точностью до двух знаков и код валюты из трёх букв.');
    } else if (minParticipants > maxParticipants) {
      setFormError('Максимум должен быть не меньше минимума.');
    } else if (!Number.isFinite(deadline.getTime()) || deadline.getTime() <= Date.now()) {
      setFormError('Выберите дату окончания набора в будущем.');
    } else {
      setFormError('');
      const values = {
        title,
        description,
        productImageUrl,
        productUrl,
        minParticipants,
        maxParticipants,
        deadline: timestampFromDate(deadline),
        pricePerParticipant: purchase?.pricePerParticipant ?? { amount, currencyCode },
      };

      mutation.run(async () => {
        const response = purchase
          ? await purchasesApi.updatePurchase({ ...values, purchaseId: purchase.id })
          : await purchasesApi.createPurchase({ ...values, productName });
        if (!response.purchase?.id) throw new Error('Missing purchase response');
        navigate(purchasePath(response.purchase.id), {
          replace: Boolean(purchase),
          state: { message: purchase ? 'Изменения сохранены.' : 'Покупка опубликована.' },
        });
      });
    }
  }

  return (
    <>
      <BackLink to={backTo} icon={ArrowLeft}>{purchase ? 'К покупке' : 'Каталог покупок'}</BackLink>
      <PageHeading title={purchase ? 'Редактирование покупки' : 'Новая покупка'}>
        {purchase ? 'Обновите условия совместного заказа.' : 'Расскажите о товаре и задайте условия сбора участников.'}
      </PageHeading>
      <form className="form-panel purchase-form" onSubmit={submit}>
        <section className="form-section">
          <h2>О товаре</h2>
          <Field label="Название покупки">
            <input name="title" maxLength={255} defaultValue={purchase?.title} placeholder="Например, зерновой кофе на всех" required />
          </Field>
          <Field label="Название товара">
            <input name="productName" maxLength={255} defaultValue={purchase?.productName}
              readOnly={Boolean(purchase)} placeholder="Например, арабика, 1 кг" required />
          </Field>
          <Field label="Описание">
            <textarea name="description" rows={5} defaultValue={purchase?.description}
              placeholder="Что получит каждый участник и как будет организован заказ?" required />
          </Field>
          <div className="form-columns">
            <Field label="Ссылка на изображение (необязательно)">
              <input name="image" type="url" maxLength={1000} defaultValue={purchase?.productImageUrl} placeholder="https://…" />
            </Field>
            <Field label="Ссылка на товар (необязательно)">
              <input name="productUrl" type="url" maxLength={1000} defaultValue={purchase?.productUrl} placeholder="https://…" />
            </Field>
          </div>
        </section>
        <section className="form-section">
          <h2>Условия сбора</h2>
          {purchase ? (
            <Field label="Цена за участника" hint="Цена и валюта фиксируются при публикации.">
              <input readOnly value={formatPrice(purchase.pricePerParticipant)} />
            </Field>
          ) : (
            <div className="form-columns">
              <Field label="Цена за участника">
                <input name="price" inputMode="decimal" maxLength={20} placeholder="1250,00"
                  pattern="[0-9]{1,17}([.,][0-9]{1,2})?" required />
              </Field>
              <Field label="Валюта" hint="Трёхбуквенный код, например RUB.">
                <input name="currency" maxLength={3} pattern="[A-Za-z]{3}" defaultValue="RUB" required />
              </Field>
            </div>
          )}
          <div className="form-columns">
            <Field label="Минимум участников">
              <input name="minimum" type="number" min={1} max={2147483647} step={1}
                defaultValue={purchase?.minParticipants ?? 2} required />
            </Field>
            <Field label="Максимум участников">
              <input name="maximum" type="number" min={1} max={2147483647} step={1}
                defaultValue={purchase?.maxParticipants} required />
            </Field>
          </div>
          <Field label="Окончание набора" hint="Дата и время в вашем часовом поясе.">
            <input name="deadline" type="datetime-local" defaultValue={localDateValue(purchase?.deadline)} required />
          </Field>
        </section>
        <Notice error={formError || mutation.error} />
        <div className="form-actions">
          <Link className="button button-secondary" to={backTo}>Назад</Link>
          <button className="button button-primary" disabled={mutation.busy}>
            {mutation.busy ? 'Сохраняем…' : purchase ? 'Сохранить изменения' : 'Опубликовать покупку'}
          </button>
        </div>
      </form>
    </>
  );
}

export function CreatePurchase() {
  return <div className="container page form-page"><PurchaseFields /></div>;
}

export function EditPurchase() {
  const { id } = useParams();
  const { user } = useSession();
  const load = useCallback((signal) => purchasesApi.getPurchase({ purchaseId: id }, { signal }), [id]);
  const query = useQuery(load);
  const purchase = query.data?.purchase;

  return (
    <div className="container page form-page">
      {query.loading && <Loading label="Загружаем покупку…" />}
      {query.error && <RequestError error={query.error} retry={query.retry} />}
      {purchase && (purchase.creatorId === user.id && activeStatuses.includes(purchase.status) ? (
        <PurchaseFields key={purchase.id} purchase={purchase} />
      ) : (
        <Empty title="Редактирование недоступно" action={
          <Link className="button button-secondary" to={purchasePath(id)}>К покупке</Link>
        }>Изменить условия может организатор активной покупки.</Empty>
      ))}
    </div>
  );
}
