import { Code, ConnectError, createClient } from '@connectrpc/connect';
import { createConnectTransport } from '@connectrpc/connect-web';
import { AuthService } from '@proto/auth/v1/auth_pb';
import { UserService } from '@proto/users/v1/users_pb';
import { PurchaseService } from '@proto/purchases/v1/purchases_pb';
import { NotificationService } from '@proto/notifications/v1/notifications_pb';
import { expireSession, getAccessToken } from './session';

const transport = createConnectTransport({
  baseUrl: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/gatherbuy/api',
  defaultTimeoutMs: 12_000,
  interceptors: [
    (next) => async (request) => {
      const token = request.service === AuthService ? '' : getAccessToken();
      request.header.set('Accept-Language', 'ru');
      if (token) request.header.set('Authorization', `Bearer ${token}`);
      try {
        return await next(request);
      } catch (error) {
        const connectError = ConnectError.from(error);
        if (connectError.code === Code.Unauthenticated) expireSession(token);
        throw connectError;
      }
    },
  ],
});

export const authApi = createClient(AuthService, transport);
export const usersApi = createClient(UserService, transport);
export const purchasesApi = createClient(PurchaseService, transport);
export const notificationsApi = createClient(NotificationService, transport);

const messages = {
  'Invalid email or password': 'Проверьте электронную почту и пароль.',
  'User account is disabled': 'Доступ к аккаунту ограничен.',
  'User with this email already exists': 'Эта электронная почта уже зарегистрирована.',
  'User with this username already exists': 'Это имя уже занято.',
  'Username already taken': 'Это имя уже занято.',
  'Cannot join purchase after deadline': 'Срок набора участников уже истёк.',
  'Purchase is full': 'Все места в покупке уже заняты.',
  'Purchase has reached maximum participants': 'Все места в покупке уже заняты.',
  'You have already joined this purchase': 'Вы уже участвуете в этой покупке.',
  'You are not a participant of this purchase': 'Вы больше не участвуете в этой покупке.',
  'Cannot set max participants below current participant count': 'Лимит не может быть меньше текущего числа участников.',
  'Deadline must be in the future': 'Выберите дату окончания набора в будущем.',
  'Price must be greater than zero': 'Цена должна быть больше нуля.',
  'Maximum participants must be greater than or equal to minimum participants': 'Максимум должен быть не меньше минимума.',
};

export function errorText(error) {
  const { code, rawMessage } = ConnectError.from(error);
  if (Object.hasOwn(messages, rawMessage)) return messages[rawMessage];

  switch (code) {
    case Code.Unauthenticated:
      return 'Войдите в аккаунт, чтобы продолжить.';
    case Code.PermissionDenied:
      return 'Для этого действия у вас недостаточно прав.';
    case Code.NotFound:
      return 'Запись не найдена. Возможно, она больше недоступна.';
    case Code.InvalidArgument:
    case Code.FailedPrecondition:
      return 'Проверьте введённые данные или обновите страницу, чтобы увидеть текущее состояние.';
    case Code.Unavailable:
    case Code.DeadlineExceeded:
      return 'Сервис не ответил. Попробуйте ещё раз.';
    case Code.ResourceExhausted:
      return 'Слишком много запросов. Попробуйте немного позже.';
    default:
      return 'Не удалось выполнить запрос. Попробуйте ещё раз.';
  }
}
