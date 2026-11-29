import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import { timestampFromDate } from '@bufbuild/protobuf/wkt';
import { PurchaseStatus } from '@proto/common/v1/common_pb';
import { PurchaseCard } from './PurchaseCard';
import { filterPurchases, webUrl } from './purchase';

const purchase = {
  id: 'demo',
  title: 'Кофе на всех',
  description: 'Свежая арабика',
  productName: 'Зерновой кофе',
  productImageUrl: 'https://example.test/coffee.webp',
  status: PurchaseStatus.READY,
  minParticipants: 2,
  maxParticipants: 4,
  currentParticipants: 3,
  pricePerParticipant: { amount: '1250.50', currencyCode: 'RUB' },
  deadline: timestampFromDate(new Date('2031-01-10T12:00:00Z')),
};

describe('каталог покупок', () => {
  it('использует данные из контракта для карточки и прогресса', () => {
    render(<MemoryRouter><PurchaseCard purchase={purchase} /></MemoryRouter>);

    expect(screen.getByRole('link', { name: purchase.title })).toHaveAttribute('href', '/purchases/demo');
    expect(screen.getByRole('img', { name: purchase.productName })).toBeInTheDocument();
    expect(screen.getByText('Минимум набран')).toBeInTheDocument();
    expect(screen.getByRole('progressbar', { name: 'Участники' })).toHaveAttribute('value', '3');
    expect(screen.getByRole('progressbar', { name: 'Участники' })).toHaveAttribute('max', '4');
    expect(screen.getByText(/1\s250,5\s₽/u)).toBeInTheDocument();
  });

  it('ищет по тексту без учёта регистра и фильтрует по статусу сервера', () => {
    expect(filterPurchases([purchase], '  АРАБИКА ', null)).toEqual([purchase]);
    expect(filterPurchases([purchase], 'кофе', PurchaseStatus.OPEN)).toEqual([]);
    expect(filterPurchases([purchase], 'чай', null)).toEqual([]);
  });

  it('принимает ссылки HTTP(S) и отбрасывает остальные схемы', () => {
    expect(webUrl('https://example.test/product')).toBe('https://example.test/product');
    expect(webUrl('javascript:void(0)')).toBe('');
    expect(webUrl('/local')).toBe('');
  });
});
