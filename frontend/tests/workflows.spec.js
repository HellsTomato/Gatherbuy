import { expect, test } from '@playwright/test';
import { randomUUID } from 'node:crypto';

const password = 'test-password-123';
const identity = () => {
  const suffix = randomUUID().slice(0, 12);
  return { name: `Покупатель-${suffix}`, email: `gatherbuy-${suffix}@example.com` };
};

async function register(page, user) {
  await page.getByLabel('Имя пользователя').fill(user.name);
  await page.getByLabel('Электронная почта').fill(user.email);
  await page.getByLabel('Пароль', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Зарегистрироваться' }).click();
  await expect(page.getByText('Аккаунт создан. Войдите, чтобы продолжить.')).toBeVisible();
  await expect(page.getByLabel('Электронная почта')).toHaveValue(user.email);
}

async function login(page, secret = password) {
  await page.getByLabel('Пароль', { exact: true }).fill(secret);
  await page.getByRole('button', { name: 'Войти', exact: true }).click();
}

async function fillPurchase(page, title) {
  await page.getByLabel('Название покупки').fill(title);
  await page.getByLabel('Название товара').fill('Листовой чай, 500 г');
  await page.getByLabel('Описание').fill('Разделим коробку чая на равные части.');
  await page.getByLabel('Цена за участника').fill('375,50');
  await page.getByLabel('Максимум участников').fill('3');
  const localDeadline = await page.evaluate(() => {
    const date = new Date();
    date.setDate(date.getDate() + 3);
    return new Date(date.getTime() - date.getTimezoneOffset() * 60_000).toISOString().slice(0, 16);
  });
  await page.getByLabel('Окончание набора').fill(localDeadline);
}

async function expectNoHorizontalScroll(page) {
  await expect.poll(() => page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)).toBe(0);
}

test('главная, вход и 404 работают при узком и широком окнах', async ({ page }) => {
  for (const width of [320, 768, 1440]) {
    await page.setViewportSize({ width, height: 900 });
    await page.goto('/');
    await expect(page.getByRole('heading', { name: 'Покупайте вместе' })).toBeVisible();
    await expectNoHorizontalScroll(page);
    await page.getByRole('link', { name: 'Смотреть покупки' }).click();
    await expect(page.getByRole('heading', { name: 'Войти в GatherBuy' })).toBeVisible();
    await expectNoHorizontalScroll(page);
  }

  await page.goto('/does-not-exist');
  await expect(page.getByRole('heading', { name: 'Страница не найдена' })).toBeVisible();
  await page.getByRole('link', { name: 'На главную', exact: true }).click();
  await expect(page.getByRole('heading', { name: 'Покупайте вместе' })).toBeVisible();
});

test('два покупателя проходят весь сценарий через Go Gateway', async ({ page: owner, browser, baseURL }) => {
  const creator = identity();
  const member = identity();
  const title = `Чай для группы ${randomUUID().slice(0, 8)}`;
  const participant = await browser.newPage({ baseURL, viewport: { width: 390, height: 844 } });
  try {
    await owner.setViewportSize({ width: 390, height: 844 });
    await owner.goto('/purchases/new');
    await owner.getByRole('main').getByRole('link', { name: 'Зарегистрироваться' }).click();
    await register(owner, creator);
    await login(owner, 'wrong-password');
    await expect(owner.getByRole('alert')).toContainText('Проверьте электронную почту и пароль.');
    await login(owner);
    await expect(owner).toHaveURL('/purchases/new');
    await expectNoHorizontalScroll(owner);

    await fillPurchase(owner, title);
    await owner.getByLabel('Минимум участников').fill('4');
    await owner.getByRole('button', { name: 'Опубликовать покупку' }).click();
    await expect(owner.getByRole('alert')).toContainText('Максимум должен быть не меньше минимума.');
    await owner.getByLabel('Минимум участников').fill('2');
    await owner.getByRole('button', { name: 'Опубликовать покупку' }).click();
    await expect(owner.getByRole('heading', { name: title })).toBeVisible();
    await owner.setViewportSize({ width: 1280, height: 900 });
    await expect(owner.getByText('Вы организатор')).toBeVisible();
    await expect(owner.getByRole('progressbar')).toHaveAttribute('value', '1');
    const detailsUrl = owner.url();

    await owner.getByRole('navigation', { name: 'Основная навигация' }).getByRole('link', { name: 'Главная' }).click();
    await owner.getByRole('region', { name: 'Актуальные покупки' }).getByRole('link', { name: title }).click();
    await owner.getByRole('link', { name: 'Редактировать' }).click();
    await expect(owner.getByLabel('Название товара')).toHaveAttribute('readonly', '');
    await expect(owner.getByLabel('Цена за участника')).toHaveAttribute('readonly', '');
    await owner.getByLabel('Описание').fill('Разделим коробку чая на равные части. Самовывоз.');
    await owner.getByRole('button', { name: 'Сохранить изменения' }).click();
    await expect(owner.getByText('Изменения сохранены.')).toBeVisible();
    await expect(owner.getByText('Разделим коробку чая на равные части. Самовывоз.')).toBeVisible();

    await participant.goto('/register');
    await register(participant, member);
    await login(participant);
    await expect(participant.getByRole('heading', { name: 'Каталог покупок' })).toBeVisible();
    await expectNoHorizontalScroll(participant);
    await participant.getByRole('searchbox').fill('Запрос без совпадений');
    await expect(participant.getByRole('heading', { name: 'Ничего не найдено' })).toBeVisible();
    await participant.getByRole('button', { name: 'Сбросить фильтры' }).click();
    await participant.getByRole('searchbox').fill(title);
    await participant.getByRole('link', { name: title, exact: true }).click();
    await expect(participant).toHaveURL(detailsUrl);
    await expectNoHorizontalScroll(participant);
    await expect(participant.getByRole('button', { name: 'Отменить покупку' })).toHaveCount(0);
    await participant.getByRole('button', { name: 'Присоединиться' }).click();
    await expect(participant.getByRole('progressbar')).toHaveAttribute('value', '2');
    await expect(participant.getByText('Минимум набран', { exact: true })).toBeVisible();
    await expect(participant.getByText('Вы участвуете')).toBeVisible();
    await participant.getByRole('button', { name: 'Выйти из покупки' }).click();
    await expect(participant.getByRole('progressbar')).toHaveAttribute('value', '1');
    await participant.getByRole('button', { name: 'Присоединиться' }).click();
    await expect(participant.getByRole('progressbar')).toHaveAttribute('value', '2');

    await participant.getByRole('link', { name: 'Личный кабинет' }).click();
    await participant.getByLabel('Имя пользователя').fill(`${member.name}-новое`);
    await participant.getByRole('button', { name: 'Сохранить профиль' }).click();
    await expect(participant.getByText('Профиль обновлён.')).toBeVisible();
    await participant.getByRole('link', { name: 'Мои участия' }).click();
    await expect(participant.getByRole('link', { name: new RegExp(title) })).toBeVisible();

    await owner.reload();
    await owner.getByRole('button', { name: 'Завершить покупку' }).click();
    await owner.getByRole('dialog').getByRole('button', { name: 'Назад' }).click();
    await expect(owner.getByRole('dialog')).toHaveCount(0);
    await owner.getByRole('button', { name: 'Завершить покупку' }).click();
    await owner.getByRole('dialog').getByRole('button', { name: 'Завершить покупку' }).click();
    await expect(owner.getByText('Покупка завершена.', { exact: true })).toBeVisible();
    await expect(owner.getByText('Завершена', { exact: true })).toBeVisible();

    await owner.getByRole('link', { name: 'Личный кабинет' }).click();
    await owner.getByRole('link', { name: 'Мои покупки' }).click();
    await expect(owner.getByRole('link', { name: new RegExp(title) })).toBeVisible();
    await owner.getByRole('link', { name: 'История' }).click();
    await expect(owner.getByRole('link', { name: new RegExp(title) })).toHaveCount(1);

    await participant.goto('/account/notifications');
    await expect(participant.getByText('Покупка завершена', { exact: true })).toBeVisible();
    const unread = participant.getByRole('button', { name: 'Отметить как прочитанное' });
    await expect(unread).toHaveCount(3);
    await unread.first().click();
    await expect(unread).toHaveCount(2);
    await participant.getByRole('button', { name: 'Прочитать все' }).click();
    await participant.getByRole('button', { name: 'Непрочитанные' }).click();
    await expect(participant.getByText('Нет непрочитанных уведомлений')).toBeVisible();

    const secondTitle = `${title}, второй заказ`;
    await owner.goto('/purchases/new');
    await fillPurchase(owner, secondTitle);
    await owner.getByRole('button', { name: 'Опубликовать покупку' }).click();
    await owner.getByRole('button', { name: 'Отменить покупку' }).click();
    await owner.getByRole('dialog').getByRole('button', { name: 'Отменить покупку' }).click();
    await expect(owner.getByText('Отменена', { exact: true })).toBeVisible();

    await owner.route('**/ListPurchases', (route) => route.abort());
    await owner.getByRole('link', { name: 'Каталог покупок', exact: true }).click();
    await expect(owner.getByRole('alert')).toBeVisible();
    await owner.unroute('**/ListPurchases');
    await owner.getByRole('button', { name: 'Повторить запрос' }).click();
    await expect(owner.getByText(/Найдено покупок/)).toBeVisible();
    await owner.getByRole('button', { name: 'Выйти', exact: true }).click();
    await expect(owner.getByRole('heading', { name: 'Войти в GatherBuy' })).toBeVisible();
  } finally {
    await participant.close();
  }
});
