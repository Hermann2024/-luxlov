export const environment = {
  production: true,

  authServiceUrl: '/api/auth',
  matchingServiceUrl: '/api/matching',
  messagingServiceUrl: '/api/messaging',
  subscriptionServiceUrl: '/api/subscription',

  websocketUrl: '/ws',

  appName: 'Veloura',
  appVersion: '1.0.0',

  paymentMethods: {
    MOOV_MONEY: 'Moov Money',
    MTN_MOBILE_MONEY: 'MTN Mobile Money',
    ORANGE_MONEY: 'Orange Money',
    WAVE: 'Wave',
    CARD: 'Carte bancaire'
  },

  subscriptionPlans: {
    PREMIUM_MONTHLY: {
      name: 'Élan',
      price: 24,
      currency: 'EUR',
      duration: '1 mois'
    },
    PREMIUM_QUARTERLY: {
      name: 'Passion',
      price: 58,
      currency: 'EUR',
      duration: '3 mois'
    },
    PREMIUM_YEARLY: {
      name: 'Absolu',
      price: 149,
      currency: 'EUR',
      duration: '12 mois'
    }
  }
};
