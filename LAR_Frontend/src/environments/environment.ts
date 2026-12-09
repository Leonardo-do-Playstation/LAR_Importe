// Produção: o Caddy repassa /api/* para o backend (mesma origem, sem CORS).
export const environment = {
  production: true,
  apiUrl: '/api',
};
