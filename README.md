# CoVoit Étudiant — Covoiturage étudiant (Android / Java)

Mini-projet de Programmation Mobile. Application de covoiturage entre étudiants,
architecture **MVC + DAO**, base de données **SQLite** locale.

## Comptes de démonstration (créés au premier lancement)
| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | admin@covoit.tn | admin123 |
| Étudiant (conducteur) | ali@etudiant.tn | ali123 |
| Étudiante | sara@etudiant.tn | sara123 |

## Architecture
```
model/       User, Ride, Booking
dao/         DbHelper (SQLiteOpenHelper), UserDao, RideDao, BookingDao
controller/  AuthController, RideController, BookingController, AdminController
view/        Activités + adaptateurs (RideAdapter, BookingAdapter, SimpleCursorAdapter)
listener/    Écouteurs explicites (classes nommées)
service/     RideReminderService
util/        SessionManager, NotificationHelper, PasswordUtil
```

## Exigences du cahier des charges
| Exigence | Où |
|---|---|
| ≥ 2 utilisateurs | Administrateur / Étudiant (conducteur et passager) |
| Vues XML | Login, Inscription, Trajets, Détail, Publication, Réservations, Admin, Aide |
| Vues Java | `StatsActivity`, `ProfileActivity` |
| Écouteurs explicites | `LoginClickListener`, `RideItemClickListener`, `PublishRideActivity implements OnClickListener` |
| Écouteurs implicites | Classes anonymes / lambdas (inscription, recherche `TextWatcher`, boutons) |
| Intents explicites | Navigation entre activités + `putExtra(ride_id)` |
| Intents implicites | `ACTION_CALL`/`ACTION_DIAL`, `ACTION_SENDTO smsto:`, `ACTION_SEND` + chooser, `geo:`, PDF `ACTION_VIEW`, `PendingIntent` |
| Ressources à qualificateurs | `values-en`, `values-ar` (langue), `values-night` (mode sombre), `layout-land` (orientation), `values-sw600dp` (tablette), `mipmap-*dpi` (densité), `plurals` |
| Médias | Image vectorielle, son `res/raw`, vidéo `res/raw/tutorial.mp4` (à ajouter), manuel PDF `assets/` |
| Notifications | Nouvelle réservation, réservation acceptée, rappel |
| Service | `RideReminderService` (rappel 15 s après réservation, pour la démo) |
| Base de données | SQLite : `users`, `rides`, `bookings` |
