# Bridge Institute Online Learning Platform - Backend

Backend API pour la plateforme d'apprentissage en ligne "The Bridge Institute".

## Stack Technique
- **Java 17** / **Spring Boot 3.2**
- **MySQL 8** (base de données)
- **Spring Security** + **JWT** + **OTP**
- **Spring Data JPA**
- **iText** (génération PDF certificats)
- **Spring Mail** (emails, notifications)

## Configuration

### application.properties
- Base de données: `bridge_institute_learning` (créée automatiquement si absente)
- Port: `1010`
- JWT, OTP, Email configurés

### Compte Admin par défaut
- Email: `admin@bridgeinstitute.com`
- Mot de passe: `Admin@123`

## Fonctionnalités

### Authentification
- Inscription (email, mot de passe)
- Vérification OTP à l'inscription
- Login JWT
- Reset mot de passe via OTP
- Emails de bienvenue EN/FR

### Gestion des cours
- Créer/Modifier/Supprimer cours (Admin/Instructor)
- Modules et unités
- Ressources (texte, PDF, vidéo, images)
- Publier/Dépublier

### Apprentissage
- Inscription aux cours
- Suivi de progression
- Progression sauvegardée

### Quiz & Examens
- Quiz par module
- Examen final par cours
- Types: choix multiple, vrai/faux, réponse courte
- Correction automatique

### Certificats
- Génération automatique au passage de l'examen final (≥70%)
- PDF téléchargeable
- Code certificat unique
- Notifications email

### Rapports
- Admin: inscriptions, complétions, certificats, meilleurs scores
- Utilisateur: mes cours, progression, scores, certificats

### Notifications
- Emails (bienvenue, OTP, reset mot de passe, résultats quiz, certificats)
- Bilingue FR/EN

## API Endpoints

### Public
- `GET /api/public/courses` - Liste cours publiés (keyword, category)
- `GET /api/public/courses/{id}` - Détails cours

### Auth
- `POST /api/auth/register`
- `POST /api/auth/verify-otp`
- `POST /api/auth/login`
- `POST /api/auth/password-reset/request`
- `POST /api/auth/password-reset/confirm`

### Utilisateurs authentifiés
- `GET /api/users/me`
- `PUT /api/users/me`
- `POST /api/enrollments/courses/{courseId}`
- `GET /api/enrollments/me`
- `POST /api/enrollments/{id}/progress?unitId=&timeSpentSeconds=`
- `GET /api/quizzes/{id}`
- `POST /api/quizzes/{id}/submit`
- `GET /api/certificates/me`
- `GET /api/reports/me`
- `GET /api/notifications/me`

### Instructor/Admin
- `POST /api/instructor/courses`
- `PUT /api/instructor/courses/{id}`
- `POST /api/instructor/courses/{courseId}/modules`
- `POST /api/instructor/modules/{moduleId}/units`
- `POST /api/instructor/modules/{moduleId}/quizzes`
- `POST /api/instructor/courses/{courseId}/final-exam`
- `POST /api/upload/content`
- `POST /api/upload/course-image`

### Admin uniquement
- `GET /api/reports/admin`

## Lancement

```bash
cd backend
mvn spring-boot:run
```

L'API est disponible sur `http://localhost:1010`.
