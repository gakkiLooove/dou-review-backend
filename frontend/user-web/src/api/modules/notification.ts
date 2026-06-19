import http from '@/api/http';
import type { NotificationVO, Result } from '@/api/types';

export const queryNotificationsApi = () => http.get<Result<NotificationVO[]>>('/user/notifications');
export const queryUnreadCountApi = () => http.get<Result<number>>('/user/notifications/unread-count');
export const markNotificationReadApi = (id: number) => http.put<Result<null>>(`/user/notifications/${id}/read`);
export const deleteReadNotificationApi = (id: number) => http.delete<Result<null>>(`/user/notifications/${id}`);
export const clearReadNotificationsApi = () => http.delete<Result<number>>('/user/notifications/read');
