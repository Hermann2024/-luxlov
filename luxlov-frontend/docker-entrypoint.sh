#!/bin/sh
set -eu

export PORT="${PORT:-80}"

export AUTH_ORIGIN="${AUTH_ORIGIN:-https://vlr-auth-j6nk.onrender.com}"
export MATCHING_ORIGIN="${MATCHING_ORIGIN:-https://vlr-matching-j6nk.onrender.com}"
export MESSAGING_ORIGIN="${MESSAGING_ORIGIN:-https://vlr-messaging-j6nk.onrender.com}"
export SUBSCRIPTION_ORIGIN="${SUBSCRIPTION_ORIGIN:-https://vlr-subscription-j6nk.onrender.com}"

strip_host() {
  printf '%s' "$1" | sed -e 's|^https://||' -e 's|^http://||' -e 's|/.*||'
}

export AUTH_HOST_HEADER="$(strip_host "$AUTH_ORIGIN")"
export MATCHING_HOST_HEADER="$(strip_host "$MATCHING_ORIGIN")"
export MESSAGING_HOST_HEADER="$(strip_host "$MESSAGING_ORIGIN")"
export SUBSCRIPTION_HOST_HEADER="$(strip_host "$SUBSCRIPTION_ORIGIN")"

if [ -f /etc/nginx/nginx.render.conf.template ]; then
  envsubst '${PORT} ${AUTH_ORIGIN} ${MATCHING_ORIGIN} ${MESSAGING_ORIGIN} ${SUBSCRIPTION_ORIGIN} ${AUTH_HOST_HEADER} ${MATCHING_HOST_HEADER} ${MESSAGING_HOST_HEADER} ${SUBSCRIPTION_HOST_HEADER}' \
    < /etc/nginx/nginx.render.conf.template > /etc/nginx/nginx.conf
fi

exec nginx -g 'daemon off;'
