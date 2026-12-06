# Déployer Veloura sur Render

## Prérequis

- Compte [Render](https://dashboard.render.com) (plan **Starter** recommandé : MariaDB privée + 4 API)
- Repo GitHub à jour : `Hermann2024/-luxlov`

## 1. Pousser le code

```bash
git add -A
git commit -m "Deploy Veloura on Render"
git push origin main
```

## 2. Blueprint

1. Ouvre : https://dashboard.render.com/select-repo?type=blueprint  
2. Sélectionne le repo `-luxlov`  
3. Render lit `render.yaml` et propose les services  
4. Renseigne les secrets `sync: false` :
   - `STRIPE_SECRET_KEY`
   - `STRIPE_PUBLISHABLE_KEY`
   - `STRIPE_PRICE_MONTHLY` / `QUARTERLY` / `YEARLY`
   - `STRIPE_WEBHOOK_SECRET` (optionnel)
   - `OPENAI_API_KEY` (optionnel)

## 3. Après le premier deploy

- URL publique : `https://veloura-web.onrender.com`
- Dans Stripe Dashboard → Webhooks (optionnel) :  
  `https://veloura-web.onrender.com/api/subscription/public/stripe/webhook`
- Vérifie `STRIPE_SUCCESS_URL` / `STRIPE_CANCEL_URL` si le nom de service diffère

## Services

| Service | Type | Rôle |
|---------|------|------|
| veloura-web | web | Nginx + Angular |
| veloura-auth | private | Auth JWT |
| veloura-matching | private | Swipe / profils |
| veloura-messaging | private | Chat |
| veloura-subscription | private | Stripe |
| veloura-mariadb | private + disk | MariaDB |

## Notes

- Premier build Maven/Docker : 10–20 min  
- Cold start possible sur free ; Starter = plus stable  
- Ne jamais committer le fichier `.env`
