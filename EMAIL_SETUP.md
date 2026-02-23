# Configuration Email & OTP - Bridge Institute

## Prérequis Gmail

Pour utiliser Gmail comme SMTP :

1. **Activer la validation en 2 étapes** sur le compte Google
2. **Créer un mot de passe d'application** :
   - Google Account → Sécurité → Validation en 2 étapes
   - Mots de passe des applications → Générer
   - Copier le mot de passe (16 caractères, ex: `xxxx xxxx xxxx xxxx`)

3. **Mettre à jour `application.properties`** :
```properties
spring.mail.username=votre-email@gmail.com
spring.mail.password=votre-mot-de-passe-application
```

## Test des emails

En tant qu'Admin connecté :

```bash
# Test email simple
curl -X POST "http://localhost:1010/api/admin/test-email?to=votre@email.com" \
  -H "Authorization: Bearer <token>"

# Test OTP (envoie un code à l'email)
curl -X POST "http://localhost:1010/api/admin/test-otp?email=votre@email.com" \
  -H "Authorization: Bearer <token>"
```

## Vérification

- OTP valide 10 minutes (`otp.expiration-minutes=10`)
- OTP 6 chiffres (`otp.length=6`)
- Les anciens OTP sont invalidés à chaque nouveau envoi
- Logs : `logging.level.com.bridgeinstitute=DEBUG` pour voir les erreurs

## Problèmes courants

| Erreur | Solution |
|--------|----------|
| `Authentication failed` | Utiliser un mot de passe d'application, pas le mot de passe Gmail |
| `Connection timed out` | Vérifier firewall, port 587 ouvert |
| `Invalid Addresses` | Vérifier le format de l'email |
