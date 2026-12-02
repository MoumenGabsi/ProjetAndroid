# Démo — CoVoit Étudiant (10 minutes)

## Avant d'entrer en salle (checklist)
- [ ] Émulateur (ou téléphone) démarré, **internet OK** (carte + Firebase).
- [ ] Base Firebase vidée (console Firebase → Realtime Database → supprimer `rides` et `bookings`) pour repartir des données de démonstration.
- [ ] Application installée, **langue de l'émulateur en français** (sinon : Aide → Français).
- [ ] App réinitialisée : `adb shell pm clear com.example.projetandroid` puis
      `adb shell pm grant com.example.projetandroid android.permission.POST_NOTIFICATIONS`.
- [ ] Android Studio ouvert sur le projet (pour montrer le code), le rapport PDF ouvert.
- [ ] Vidéos de secours `docs/demo/*.mp4` prêtes si l'émulateur ou internet tombe.

Comptes : **admin@covoit.tn / admin123** (admin) · **ali@etudiant.tn / ali123** et **karim@etudiant.tn / karim123** (conducteurs) · **sara@etudiant.tn / sara123** (étudiante / passagère)

---

## Déroulé minute par minute

| Temps | Action | À dire |
|---|---|---|
| 0:00 – 1:00 | Montrer le rapport (page 1–2) | « CoVoit Étudiant est une application de covoiturage entre étudiants. Trois rôles : l'administrateur, le conducteur qui publie des trajets, et l'étudiant qui les réserve. Architecture MVC avec une couche DAO, base SQLite synchronisée avec Firebase. » |
| 1:00 – 1:45 | Écran de connexion. **Tourner l'émulateur** en paysage puis revenir | « Vue XML. En paysage Android charge `layout-land/activity_main.xml` : c'est un qualificateur d'orientation. » |
| 1:45 – 2:15 | Se connecter **sara@etudiant.tn / sara123** | « Le bouton utilise un **écouteur explicite** : la classe nommée `LoginClickListener`. Le lien « S'inscrire » utilise un **écouteur implicite** (classe anonyme). La navigation se fait par **Intent explicite**. » |
| 2:15 – 2:45 | Montrer : pas de bouton « Publier » pour un étudiant. Taper « Tunis » dans la recherche | « Recherche en direct grâce à un `TextWatcher` (écouteur implicite). Les trajets viennent de SQLite via `RideDao`, affichés avec un adaptateur personnalisé. » |
| 2:45 – 3:45 | Ouvrir **Bizerte → Tunis** | « L'id du trajet est passé par `putExtra`. La carte est OpenStreetMap (osmdroid) avec l'itinéraire réel : distance et durée. » |
| 3:45 – 4:30 | **Appeler** → revenir. **SMS** → revenir | « **Intents implicites** : `ACTION_CALL` pour l'appel (permission demandée, sinon `ACTION_DIAL`) et `ACTION_SENDTO smsto:` pour le SMS : Android choisit l'application. » |
| 4:15 – 4:30 | Retour → ouvrir **Tunis → Sousse** (trajet d'Ali) | |
| 4:30 – 5:15 | **Réserver** 1 place → ouvrir le volet de notifications | « La réservation est enregistrée, les places diminuent, une **notification** est envoyée et un **service** (`RideReminderService`) envoie un rappel 15 secondes après. » |
| 5:15 – 5:45 | Attendre / montrer la notification « Rappel de trajet » | « Le clic sur la notification ouvre l'application via un `PendingIntent`. » |
| 5:45 – 6:30 | Menu ⋮ → **Mon profil** | « Cette vue est construite **entièrement en Java**, sans XML. » Puis menu → **Aide** : « image déclinée par densité (`drawable-mdpi` à `xxhdpi`), vidéo et son dans `res/raw`, **manuel PDF** dans `assets` ouvert par une application externe. » |
| 6:30 – 7:00 | Aide → **العربية** puis **Français** | « Qualificateur de langue : `values`, `values-en`, `values-ar`. L'arabe passe automatiquement de droite à gauche. » |
| 7:00 – 8:00 | Déconnexion → **ali@etudiant.tn** → l'accueil du conducteur est « Mes trajets » → **Tunis → Sousse** → toucher la réservation de Sara → **Accepter**. Puis montrer « Publier un trajet » | « Le conducteur n'a pas de bouton « Réserver » : chaque rôle ne voit que ses actions, et les contrôleurs vérifient aussi le rôle. Publication avec `DatePickerDialog`/`TimePickerDialog` ; l'activité implémente elle-même `OnClickListener`. Accepter/refuser une réservation notifie le passager. » |
| 8:00 – 9:15 | Déconnexion → **admin@covoit.tn** → Utilisateurs (rôle affiché) → bloquer Sara → **Stats** | « L'administrateur : liste via `SimpleCursorAdapter` (chapitre 6), bloquer / supprimer / appeler. Les statistiques sont une deuxième **vue Java**. Un compte bloqué ne peut plus se connecter. » |
| 9:15 – 10:00 | Android Studio : montrer les packages `model / view / controller / dao` | « Les activités appellent les contrôleurs, qui appellent les DAO. `DbHelper` hérite de `SQLiteOpenHelper`, et `FirebaseSync` est un DAO distant qui synchronise les trajets et réservations entre téléphones. » |


---

## Questions probables du professeur

**Q : Où sont les types d'utilisateurs ?**
Table `users`, colonne `role` = `ADMIN`, `STUDENT` (passager) ou `DRIVER` (conducteur) — `model/User.java` (`isAdmin()`, `isStudent()`, `isDriver()`). Le rôle est choisi à l'inscription (RadioGroup). Après connexion, `MainActivity.openHome()` ouvre `AdminActivity` ou `RideListActivity`, qui affiche « Mes trajets + Publier » pour un conducteur et « Recherche + Mes réservations » pour un étudiant.

**Q : Qu'est-ce qui empêche un étudiant de publier, ou un conducteur de réserver ?**
Deux niveaux : la vue masque les boutons, et les contrôleurs vérifient le rôle — `RideController.publish()` renvoie `err_not_driver`, `BookingController.book()` renvoie `err_not_student`. `PublishRideActivity` se ferme aussi si l'utilisateur n'est pas conducteur.

**Q : Différence entre écouteur explicite et implicite dans votre code ?**
- Explicite = **classe nommée** qui implémente l'interface : `listener/LoginClickListener.java:14`, utilisée dans `MainActivity.java:38` ; aussi `RideItemClickListener` (`RideListActivity.java:54`).
- Implicite = **classe anonyme** : `MainActivity.java:41`, `RegisterActivity.java:28`, `TextWatcher` dans `RideListActivity.java:57`.
- Variante : l'activité implémente l'interface : `PublishRideActivity.java:23`.

**Q : Montrez un Intent implicite.**
Appel : `RideDetailActivity.java:258` (`ACTION_CALL`) et `:269` (repli `ACTION_DIAL`). SMS : `:276` (`ACTION_SENDTO`, `smsto:`). Partage avec chooser : `:287`. Carte : `:294` (`geo:`).

**Q : Et un Intent explicite avec données ?**
`RideItemClickListener.java:26` → `putExtra(EXTRA_RIDE_ID, …)`, lu dans `RideDetailActivity.java:160` avec `getLongExtra`.

**Q : Où est la vue créée en Java ?**
`StatsActivity` et `ProfileActivity` : `new LinearLayout`, `new TextView`… puis `setContentView(scroll)` (`StatsActivity.java:53`) / `setContentView(root)` (`ProfileActivity.java:71`).

**Q : Montrez les ressources avec qualificateurs.**
`res/values` (fr), `values-en`, `values-ar` → langue · `drawable-mdpi/hdpi/xhdpi/xxhdpi/banner.png` → résolution · `values-sw600dp/dimens.xml` → tablette · `layout-land/activity_main.xml` → orientation · `values-night` → mode sombre.

**Q : Où est le patron MVC / le DAO ?**
Modèle : `model/` · Vue : `view/` + `res/layout` · Contrôleur : `controller/` · DAO : `dao/UserDao`, `RideDao`, `BookingDao`, `FirebaseSync`. `DbHelper extends SQLiteOpenHelper` (`dao/DbHelper.java:13`) crée les tables et insère les données de démonstration.

**Q : Pourquoi SQLite et Firebase ?**
SQLite est la base locale du cours (fonctionne hors-ligne). Firebase Realtime Database permet à plusieurs téléphones de partager trajets et réservations : `RideController.java:36` envoie, `FirebaseSync.pull()` récupère (appelé dans `RideListActivity.java:85`).

**Q : Comment sont stockés les mots de passe ?**
Hachés en SHA-256 (`util/PasswordUtil.java`), comparés dans `AuthController.java:33`.

**Q : Où sont les notifications et le service ?**
`util/NotificationHelper.java` (canal + `PendingIntent`). Service démarré dans `RideDetailActivity.java:208`, il envoie le rappel (`service/RideReminderService.java:29`).

**Q : Comment s'ouvre le PDF ?**
Copie de `assets/manuel_utilisateur.pdf` dans le cache, puis `FileProvider` (`HelpActivity.java:76`) et Intent implicite `ACTION_VIEW` avec chooser (`:80`).

**Q : Comment changez-vous la langue ?**
`AppCompatDelegate.setApplicationLocales(...)` (`HelpActivity.java:63`) ; Android recharge les chaînes depuis `values-xx`.

**Q : Que se passe-t-il si un admin supprime un étudiant ?**
Les clés étrangères ont `ON DELETE CASCADE` : ses trajets et réservations sont supprimés aussi.

**Q : Quelles sont les limites ?**
Les comptes ne sont pas synchronisés entre téléphones (seulement trajets et réservations) ; la base Firebase est en mode test ; pas de paiement en ligne. Perspectives : Firebase Authentication, paiement, notation des conducteurs.

---

## Plan B
Si l'émulateur ou internet ne marche pas : lancer les vidéos `docs/demo/1_passager.mp4`, `2_conducteur.mp4`, `3_admin.mp4` et commenter avec le même déroulé.
