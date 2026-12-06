#!/bin/sh
set -eu

export PORT="${PORT:-80}"
export AUTH_HOST="${AUTH_HOST:-auth-service:8081}"
export MATCHING_HOST="${MATCHING_HOST:-matching-service:8082}"
export MESSAGING_HOST="${MESSAGING_HOST:-messaging-service:8083}"
export SUBSCRIPTION_HOST="${SUBSCRIPTION_HOST:-subscription-service:8084}"

if [ -f /etc/nginx/nginx.render.conf.template ]; then
  envsubst '${PORT} ${AUTH_HOST} ${MATCHING_HOST} ${MESSAGING_HOST} ${SUBSCRIPTION_HOST}' \
    < /etc/nginx/nginx.render.conf.template > /etc/nginx/nginx.conf
fi

exec nginx -g 'daemon off;'
