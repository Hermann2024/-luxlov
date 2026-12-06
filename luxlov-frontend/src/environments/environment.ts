export const environment = {
  production: false,
  
  // URLs des microservices
  authServiceUrl: 'http://localhost:8081/api/auth',
  matchingServiceUrl: 'http://localhost:8082/api/matching',
  messagingServiceUrl: 'http://localhost:8083/api/messaging',
  subscriptionServiceUrl: 'http://localhost:8084/api/subscription',
  
  // Configuration WebSocket
  websocketUrl: 'ws://localhost:8083/ws',
  
  // Configuration de l'application
  appName: 'Veloura',
  appVersion: '1.0.0',
  
  // Configuration des paiements
  paymentMethods: {
    MOOV_MONEY: 'Moov Money',
    MTN_MOBILE_MONEY: 'MTN Mobile Money',
    ORANGE_MONEY: 'Orange Money',
    WAVE: 'Wave',
    CARD: 'Carte bancaire'
  },
  
  // Configuration des abonnements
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