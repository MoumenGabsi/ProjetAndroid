# Quiz de préparation — « Où est-ce dans le code ? »

Chemins Java relatifs à `app/src/main/java/com/example/projetandroid/`, ressources à `app/src/main/res/`.
Astuce Android Studio : **Ctrl+Shift+F** (recherche dans le projet), **Ctrl+clic** sur un nom pour aller à sa définition.

Comptes : admin@covoit.tn / admin123 · ali@etudiant.tn / ali123 (conducteur) · karim@etudiant.tn / karim123 (conducteur) · sara@etudiant.tn / sara123 (étudiante)

---

## 1. Connexion et session

**Q1. Le message « Bienvenue Sara ! » à la connexion : c'est quoi et où est-il créé ?**
Un **Toast** (message court qui disparaît seul). Créé dans `listener/LoginClickListener.java:28` :
`Toast.makeText(activity, activity.getString(R.string.welcome, r.user.getName()), Toast.LENGTH_SHORT).show();`
Le texte vient de `res/values/strings.xml` : `<string name="welcome">Bienvenue %1$s !</string>` — `%1$s` est remplacé par le nom. Versions traduites dans `values-en` (« Welcome %1$s! ») et `values-ar`. Même Toast après une inscription : `view/RegisterActivity.java:39`.

**Q2. Où est relié le bouton « Se connecter » ?**
Le bouton est déclaré dans `res/layout/part_login_form.xml` (`android:id="@+id/btn_login"`), inclus dans `activity_main.xml` avec `<include>`. Il est relié dans `MainActivity.java:38` : `setOnClickListener(new LoginClickListener(this))` → **écouteur explicite** (classe nommée).

**Q3. Et si le mot de passe est faux ?**
`AuthController.login()` (`controller/AuthController.java:33`) compare le hash SHA-256 et renvoie l'erreur `R.string.err_credentials`. Le Toast d'erreur est affiché dans `LoginClickListener.java:31`.

**Q4. Comment l'application sait-elle quel écran ouvrir après la connexion ?**
`MainActivity.openHome()` (`MainActivity.java:54`) : si `user.isAdmin()` → `AdminActivity`, sinon → `RideListActivity`. Intent **explicite**, puis `finish()` pour que « retour » ne revienne pas à la connexion.

**Q5. Pourquoi je reste connecté quand je rouvre l'application ?**
`util/SessionManager.java` enregistre l'id de l'utilisateur dans les **SharedPreferences** (ligne 13 et 16). Au démarrage, `MainActivity.onCreate` appelle `currentUser()` et saute l'écran de connexion si une session existe.

**Q6. Comment les mots de passe sont-ils stockés ?**
Jamais en clair : hachés en SHA-256 par `util/PasswordUtil.java`, utilisé dans `AuthController.java:33` (connexion) et à l'inscription.

**Q7. Où un compte bloqué est-il refusé ?**
`AuthController.java:35` : `if (u.isBlocked()) return … err_blocked`.

**Q8. Le lien « Pas de compte ? S'inscrire » ?**
`MainActivity.java:41` : **écouteur implicite** (classe anonyme `new View.OnClickListener(){…}`) + Intent explicite vers `RegisterActivity`.

## 2. Rôles

**Q9. Où sont définis les rôles ?**
`model/User.java` : constantes `ROLE_ADMIN`, `ROLE_STUDENT`, `ROLE_DRIVER` et méthodes `isAdmin()`, `isStudent()`, `isDriver()`. En base : colonne `role` de la table `users` (`dao/DbHelper.java`).

**Q10. Où choisit-on le rôle à l'inscription ?**
`res/layout/activity_register.xml:73` : un `RadioGroup` (`rg_role`) avec deux `RadioButton`. Lu dans `view/RegisterActivity.java:28` puis passé à `AuthController.register(..., role)`, qui n'accepte que STUDENT ou DRIVER (jamais ADMIN).

**Q11. Pourquoi un étudiant ne voit pas « Publier un trajet » ?**
`view/RideListActivity.java:72` : `if (!user.isDriver()) btn_publish.setVisibility(GONE)`. Et pour un conducteur, l'accueil devient « Mes trajets » (`RideListActivity.java:70`).

**Q12. Et si quelqu'un contourne l'interface ?**
Le contrôleur vérifie aussi : `RideController.java:24` refuse si ce n'est pas un conducteur (`err_not_driver`), `BookingController.java:28` refuse si ce n'est pas un étudiant (`err_not_student`). `PublishRideActivity` se ferme aussi si l'utilisateur n'est pas conducteur.

## 3. Trajets (étudiant)

**Q13. Comment la liste des trajets est-elle affichée ?**
`RideListActivity.refresh()` (ligne 93) récupère une `List<Ride>` via `RideController` → `RideDao`, puis `listView.setAdapter(new RideAdapter(...))`. `view/RideAdapter.java:27` (`getView`) remplit chaque cellule à partir de `res/layout/item_ride.xml`.

**Q14. Comment marche la recherche ?**
`RideListActivity.java:57` : `addTextChangedListener(new TextWatcher(){…})` (écouteur implicite). À chaque frappe → `refresh()` → `RideDao.search()` avec une requête SQL `LIKE`.

**Q15. Que se passe-t-il quand je touche un trajet ?**
`listener/RideItemClickListener.java` (écouteur **explicite**). Ligne 26 : `intent.putExtra(EXTRA_RIDE_ID, ride.getId())`, puis `startActivity`. L'id est relu dans `view/RideDetailActivity.java:160` avec `getIntent().getLongExtra(...)`.

**Q16. Où est le bouton « Appeler » et comment l'appel est-il lancé ?**
Bouton `btn_call` dans `res/layout/activity_ride_detail.xml`, relié dans `RideDetailActivity.java:84`. Méthode `call()` ligne 254 : si la permission `CALL_PHONE` est accordée → `Intent.ACTION_CALL` (ligne 258), sinon on la demande ; si refusée → `ACTION_DIAL` (ligne 269). Permission déclarée dans `AndroidManifest.xml`. **Intent implicite.**

**Q17. Et le SMS ?**
`RideDetailActivity.java:85` → méthode `sms()` ligne 275 : `new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phone))` + `putExtra("sms_body", ...)`. Android ouvre l'application de messagerie. **Intent implicite.**

**Q18. Le bouton « Partager » ?**
`share()` ligne 282 : `ACTION_SEND` en `text/plain`, ouvert avec `Intent.createChooser(...)` (ligne 287) → l'utilisateur choisit l'application à chaque fois.

**Q19. Comment s'affiche la carte ?**
`RideDetailActivity.showMap()` (ligne 114) : un thread secondaire obtient les coordonnées et l'itinéraire via `util/GeoService.java` (table de villes + service OSRM), puis `runOnUiThread` ajoute les marqueurs et la `Polyline` à la `MapView` osmdroid. Le bouton « Carte » (`openMap()`, ligne 291) ouvre une appli externe avec un Intent `geo:`.

**Q20. Que fait le bouton « Réserver » ?**
`RideDetailActivity.book()` (ligne 190) : appelle `BookingController.book()` (vérifie rôle, places, doublon), puis Toast « Demande envoyée » (ligne 199), notification, et démarre le service de rappel (ligne 208).

## 4. Conducteur

**Q21. Où est le bouton « Publier » et pourquoi l'activité a `implements View.OnClickListener` ?**
`view/PublishRideActivity.java` : l'activité **est** l'écouteur (lignes 43-45 : `setOnClickListener(this)` pour la date, l'heure et le bouton). Une seule méthode `onClick(View v)` qui aiguille selon `v.getId()`.

**Q22. Le calendrier pour la date ?**
`PublishRideActivity.java:53` : `new DatePickerDialog(...)` ; pareil avec `TimePickerDialog` pour l'heure.

**Q23. Où sont validées les données du trajet ?**
`RideController.publish()` (`controller/RideController.java:21`) : champs vides, places entre 1 et 8, prix valide, rôle conducteur. Renvoie 0 ou l'id d'un message d'erreur affiché en Toast.

**Q24. La fenêtre Accepter / Refuser / Appeler / SMS ?**
Une **AlertDialog** : `RideDetailActivity.manageBooking()` (ligne 212), `new AlertDialog.Builder(this).setItems(...)` (ligne 215). « Accepter » appelle `BookingController.accept()` et envoie une notification.

## 5. Notifications et service

**Q25. Où sont créées les notifications ?**
`util/NotificationHelper.java` : `createChannel()` (ligne 30, obligatoire depuis Android 8) et `show()` (ligne 38) avec `NotificationCompat.Builder`. Le clic ouvre l'appli grâce à un **PendingIntent** (ligne 45).

**Q26. Le rappel 15 secondes après la réservation ?**
`service/RideReminderService.java` (un **Service**). `onStartCommand` programme `handler.postDelayed(...)` (ligne 28) puis appelle `stopSelf()`. Démarré par `startService(...)` dans `RideDetailActivity.java:208`, déclaré dans `AndroidManifest.xml` (`<service>`).

## 6. Menu, barre d'outils, vues Java

**Q27. Le menu ⋮ (Mon profil, Aide, Se déconnecter) ?**
Items dans `res/menu/menu_main.xml`. Chargé dans `view/BaseActivity.java:74` (`onCreateOptionsMenu`), les clics sont gérés ligne 80 (`onOptionsItemSelected`). La déconnexion : `logout()` ligne 95 (vide la session + retour à la connexion en vidant la pile d'activités).

**Q28. Toutes les activités ont la même barre verte : où ?**
`view/BaseActivity.java:41` : `setContentView` est redéfini pour envelopper chaque écran dans une `MaterialToolbar`. Toutes les activités héritent de `BaseActivity`. Couleur du menu déroulant : `setPopupTheme` ligne 50.

**Q29. Montrez une vue créée en Java (sans XML).**
`view/ProfileActivity.java` et `view/StatsActivity.java` : `new LinearLayout(this)`, `new TextView(this)`, `new Button(this)`, `addView(...)`, puis `setContentView(root)`. Les boutons du profil ont leur écouteur ligne 79.

## 7. Administrateur

**Q30. Comment la liste des utilisateurs est-elle affichée ?**
`view/AdminActivity.refresh()` (ligne 76) : **SimpleCursorAdapter** (chapitre 6) avec le `Cursor` de `UserDao.getAllStudentsCursor()` (colonne `_id` obligatoire). Un `ViewBinder` (ligne 84) traduit le code `DRIVER`/`STUDENT` en « Conducteur »/« Étudiant ». Cellule : `res/layout/item_user.xml`.

**Q31. Bloquer un utilisateur, ça passe par où ?**
`AdminActivity.java:111` → `AdminController.toggleBlock()` (`controller/AdminController.java:27`) → `UserDao.setBlocked()` (`dao/UserDao.java:47`, `UPDATE`). Ensuite la connexion est refusée (Q7). Chemin MVC complet : Vue → Contrôleur → DAO.

## 8. Ressources

**Q32. Le changement de langue ?**
`view/HelpActivity.java:57-59` (trois boutons) → `setLang()` ligne 62 : `AppCompatDelegate.setApplicationLocales(...)`. Android recharge les textes depuis `values/` (français), `values-en/` ou `values-ar/`. En arabe, l'écran passe de droite à gauche (`supportsRtl="true"` dans le manifeste).

**Q33. Le qualificateur de résolution ?**
`res/drawable-mdpi`, `drawable-hdpi`, `drawable-xhdpi`, `drawable-xxhdpi` contiennent `banner.png` en 4 tailles (320×120 à 960×360 px). Android choisit selon la densité de l'écran. Affichée en haut de l'inscription et de l'aide.

**Q34. Et l'orientation ?**
`res/layout-land/activity_main.xml` : version paysage de l'écran de connexion (logo à gauche, formulaire à droite). Aussi `values-sw600dp/dimens.xml` (tablettes) et `values-night/` (mode sombre).

**Q35. La vidéo et le son ?**
Fichiers dans `res/raw/` (`tutorial.mp4`, `notification_sound.wav`). Vidéo : `VideoView` dans `HelpActivity.java:38-39` ; son : `MediaPlayer.create(this, R.raw.notification_sound)` ligne 51.

**Q36. Le manuel PDF ?**
Fichier `app/src/main/assets/manuel_utilisateur.pdf`. `HelpActivity.openManual()` (ligne 67) le copie dans le cache, crée une URI sécurisée avec `FileProvider` (déclaré dans le manifeste + `res/xml/file_paths.xml`) et l'ouvre avec `ACTION_VIEW` + chooser (ligne 80).

**Q37. C'est quoi la classe R ?**
Classe générée automatiquement : chaque ressource a un identifiant (`R.layout.activity_main`, `R.id.btn_login`, `R.string.welcome`, `R.drawable.banner`, `R.raw.tutorial`…).

## 9. Base de données

**Q38. Où est créée la base ?**
`dao/DbHelper.java` (`extends SQLiteOpenHelper`) : `onCreate()` ligne 96 exécute les `CREATE TABLE` et `seed()` (ligne 112) insère les comptes et trajets de démo. `BASE_VERSION = 4` (ligne 15) : si on l'augmente, `onUpgrade()` (ligne 104) recrée les tables.

**Q39. Quelle est la différence entre DbHelper et les DAO ?**
`DbHelper` crée/met à jour le **schéma**. Les DAO (`UserDao`, `RideDao`, `BookingDao`) contiennent les **requêtes** (insert, update, delete, select) et transforment les `Cursor` en objets `User`, `Ride`, `Booking`.

**Q40. Où est Firebase ?**
`dao/FirebaseSync.java` (DAO distant). URL ligne 34. `pushRide()`/`pushBooking()` envoient, `pull()` (ligne 78) récupère et fusionne dans SQLite ; appelé dans `onResume()` des écrans de liste.

**Q41. Pourquoi la liste se met à jour quand je reviens en arrière ?**
Cycle de vie : le rechargement est dans `onResume()` (appelé à chaque retour au premier plan), pas dans `onCreate()`.

**Q42. Où sont déclarées les activités et les permissions ?**
`app/src/main/AndroidManifest.xml` : chaque `<activity>`, le `<service>`, le `<provider>` (FileProvider), et les permissions `INTERNET`, `CALL_PHONE`, `POST_NOTIFICATIONS`. `MainActivity` a l'`intent-filter` `MAIN`/`LAUNCHER` (point d'entrée).
