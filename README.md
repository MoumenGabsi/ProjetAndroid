# CoVoit Étudiant — Covoiturage étudiant (Android / Java)

Mini-projet de Programmation Mobile. Application de covoiturage entre étudiants,
architecture **MVC + DAO**, base de données **SQLite** locale.

## Comptes de démonstration (créés au premier lancement)
| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | admin@covoit.tn | admin123 |
| Conducteur | ali@etudiant.tn | ali123 |
| Conducteur | karim@etudiant.tn | karim123 |
| Étudiante (passagère) | sara@etudiant.tn | sara123 |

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
| ≥ 2 utilisateurs | 3 rôles : Administrateur, Conducteur (publie), Étudiant (réserve) |
| Vues XML | Login, Inscription, Trajets, Détail, Publication, Réservations, Admin, Aide |
| Vues Java | `StatsActivity`, `ProfileActivity` |
| Écouteurs explicites | `LoginClickListener`, `RideItemClickListener`, `PublishRideActivity implements OnClickListener` |
| Écouteurs implicites | Classes anonymes / lambdas (inscription, recherche `TextWatcher`, boutons) |
| Intents explicites | Navigation entre activités + `putExtra(ride_id)` |
| Intents implicites | `ACTION_CALL`/`ACTION_DIAL`, `ACTION_SENDTO smsto:`, `ACTION_SEND` + chooser, `geo:`, PDF `ACTION_VIEW`, `PendingIntent` |
| Ressources à qualificateurs | `values-en`, `values-ar` (langue), `values-night` (mode sombre), `layout-land` (orientation), `values-sw600dp` (tablette), `mipmap-*dpi` (densité), `plurals` |
| Médias | Icônes vectorielles, image bitmap `banner.png` en `drawable-mdpi/hdpi/xhdpi/xxhdpi`, son et vidéo tutoriel dans `res/raw`, manuel PDF dans `assets/` |
| Notifications | Nouvelle réservation, réservation acceptée, rappel |
| Service | `RideReminderService` (rappel 15 s après réservation, pour la démo) |
| Base de données | SQLite locale (`users`, `rides`, `bookings`) + synchronisation Firebase Realtime Database (`FirebaseSync`) |
| Carte | OpenStreetMap (osmdroid) + itinéraire routier OSRM dans le détail du trajet |

## Rapport
`docs/rapport/Rapport_CoVoit_Etudiant.pdf` — régénérer avec `python docs/rapport/build_report.py` puis imprimer `rapport.html` en PDF.
