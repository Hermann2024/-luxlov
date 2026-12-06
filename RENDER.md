# Déployer Veloura sur Render

## Prérequis

- Compte [Render](https://dashboard.render.com) (plan **free** OK — pas de carte requise)
- Repo GitHub à jour : `Hermann2024/-luxlov`
- CLI : `render login`

## Déploiement (CLI)

```bash
git push origin main
render ea blueprints plan exs-dcarqo59el5s73agpu6g --confirm -o json
# Éditer ~/.render/state/manual-env-vars/exs-dcarqo59el5s73agpu6g.json avec les clés Stripe
render ea blueprints approve <syncId> --confirm -o json
```

## URL

- App : https://veloura-web.onrender.com
- Les APIs free s’endorment après inactivité (cold start ~30–60s)

## Secrets Stripe (`sync: false`)

- `STRIPE_SECRET_KEY`
- `STRIPE_PUBLISHABLE_KEY`
- `STRIPE_PRICE_MONTHLY` / `QUARTERLY` / `YEARLY`

## Notes

- H2 fichier local au container (données perdues au redémarrage / sleep free)
- Docker local continue d’utiliser MariaDB via `docker-compose`
