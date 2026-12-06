# Build stage
FROM node:20-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build -- --configuration production

# Production stage
FROM nginx:1.25-alpine
RUN apk add --no-cache bash gettext wget

COPY nginx.conf /etc/nginx/nginx.conf
COPY nginx.render.conf.template /etc/nginx/nginx.render.conf.template
COPY docker-entrypoint.sh /docker-entrypoint.sh
RUN chmod +x /docker-entrypoint.sh

COPY --from=build /app/dist/luxlov-frontend /usr/share/nginx/html

ENV PORT=80 \
    AUTH_HOST=auth-service:8081 \
    MATCHING_HOST=matching-service:8082 \
    MESSAGING_HOST=messaging-service:8083 \
    SUBSCRIPTION_HOST=subscription-service:8084

EXPOSE 80
HEALTHCHECK --interval=30s --timeout=3s --start-period=15s --retries=3 \
  CMD wget -qO- "http://127.0.0.1:${PORT:-80}/health" || exit 1

ENTRYPOINT ["/docker-entrypoint.sh"]
