export const API_BASE_URL = 'http://10.0.2.2:8080';

export const ApiEndpoints = {
  AUTH: {
    REGISTER: '/api/v1/auth/register',
    LOGIN: '/api/v1/auth/login',
    LOGOUT: '/api/v1/auth/logout',
    USER_INFO: '/api/v1/auth/user/info',
  },
  QUIZ: {
    BASE: '/api/v1/quiz',
    START: '/api/v1/quiz/start',
    ANSWER: '/api/v1/quiz/answer',
    COMPLETE: '/api/v1/quiz/complete',
    RESULT: (id: string) => `/api/v1/quiz/result/${id}`,
    HISTORY: '/api/v1/quiz/history',
    PROGRESS: '/api/v1/quiz/progress',
  },
  AI: {
    BASE: '/api/v1/ai',
    ANALYZE: '/api/v1/ai/analyze',
    RESULT: (id: string) => `/api/v1/ai/result/${id}`,
    HISTORY: '/api/v1/ai/history',
    RECOMMEND: '/api/v1/ai/recommend',
    CHAT: '/api/v1/ai/chat',
  },
  SUBSCRIPTION: {
    BASE: '/api/v1/subscription',
    PLANS: '/api/v1/subscription/plans',
    CURRENT: '/api/v1/subscription/current',
    CREATE: '/api/v1/subscription/create',
    CANCEL: '/api/v1/subscription/cancel',
    RESUME: '/api/v1/subscription/resume',
    CHANGE_PLAN: '/api/v1/subscription/change-plan',
    PAYMENT_HISTORY: '/api/v1/subscription/payment-history',
  },
  USER: {
    PROFILE: '/api/v1/auth/user/info',
    POINTS: '/api/v1/auth/user/points',
    UPDATE: '/api/v1/auth/user/info',
  },
  NOTIFICATION: {
    BASE: '/api/v1/notifications',
    LIST: '/api/v1/notifications/list',
    MARK_READ: '/api/v1/notifications/mark-read',
    COUNT: '/api/v1/notifications/unread-count',
  },
} as const;