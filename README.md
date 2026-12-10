# Budget Familial — Projet Développement Mobile (EMSI)

Application Android (Java + XML) de **gestion des dépenses et du budget familial**.
Les données sont enregistrées dans une **base SQLite** (elles restent après la fermeture de l'application).

**Groupe 1 / G3** : Haddouch Charaf Eddine, Karroum Ayoub, Majdane Badr, Faik El Mehdi

## Lancer le projet
1. Android Studio (Hedgehog ou plus récent, JDK 17) → **File > Open** → dossier `BudgetFamilial`.
2. Attendre la synchronisation Gradle, puis **Run ▶** (émulateur ou téléphone, Android 7.0 / API 24 minimum).
3. Compte de test : `demo@famille.ma` / `123456` (créé automatiquement au premier lancement), ou « Créer un compte ».

## Correspondance avec la fiche de conception
| Fonctionnalité | Activité(s) | Layout(s) |
|---|---|---|
| F1 Authentification | LoginActivity, RegisterActivity | activity_login, activity_register |
| F2 Tableau de bord | DashboardActivity | activity_dashboard |
| F3 Ajout d'une dépense | AddExpenseActivity | activity_add_expense |
| F4 Ajout d'un revenu | AddIncomeActivity | activity_add_income |
| F5 Historique | HistoryActivity | activity_history |
| F6 Budget | BudgetActivity | activity_budget |
| F7 Membres | FamilyMembersActivity | activity_family_members |
| F8 Statistiques | StatisticsActivity | activity_statistics |
| F9 Paramètres et profil | SettingsActivity | activity_settings |

Total : **10 activités**. La navigation et les données transmises (`putExtra`) suivent le tableau de la partie 2 de la fiche
(clés dans `Constantes.java`).

## Cahier des charges → où le trouver dans le code
| Exigence | Réalisation |
|---|---|
| Widgets et layouts | TextView, EditText, Button, ImageView, RadioButton, CheckBox, Spinner, ProgressBar ; ConstraintLayout, LinearLayout, TableLayout, FrameLayout, ScrollView |
| Listes et adaptateurs | `adapter/TransactionAdapter` et `adapter/BudgetAdapter` (ArrayAdapter personnalisés), `SimpleCursorAdapter` dans `FamilyMembersActivity` |
| Navigation | 10 activités, Intent explicites ; `BaseActivity.creerIntent()` transmet toujours `EXTRA_USER_ID` et `EXTRA_FAMILLE_ID` (clés dans `Constantes.java`) |
| Menus et dialogues | Options Menu (`menu_dashboard`, `menu_history`), PopupMenu, AlertDialog de confirmation (suppression, déconnexion), DatePicker / TimePicker |
| Persistance + CRUD | `data/DatabaseHelper.java` (SQLiteOpenHelper, ContentValues, Cursor, rawQuery) : tables famille, utilisateur, membre, transactions, budget |
| Multithreading | `SettingsActivity.chargerTauxDeChange()` : appel réseau dans un `Thread`, `ProgressBar` pendant le chargement, résultat avec `runOnUiThread()` |
| Réseau (API REST + JSON) | `network/ApiTauxDeChange.java` : `HttpURLConnection` GET sur `https://open.er-api.com/v6/latest/MAD`, lecture avec `JSONObject`, erreurs réseau / JSON gérées |
| API Android native | Notifications : `util/NotificationHelper.java` (alerte quand un budget est dépassé après l'ajout d'une dépense) |
| Intent implicite | `StatisticsActivity.partagerRapport()` : `Intent.ACTION_SEND` (partage du rapport par SMS, e-mail, WhatsApp…) |
| BroadcastReceiver | `receiver/ConnexionReceiver.java` : détecte la perte / le retour d'Internet (écran Paramètres) |
| Sécurité | Validation de toutes les saisies, mot de passe stocké haché (SHA-256), requêtes SQL avec `?`, permissions `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS` (demandée à l'exécution) |

## Voir la base de données
Android Studio → **View > Tool Windows > App Inspection > Database Inspector** → `budget_familial.db`.

## Tester le cycle de vie et la rotation
1. Ouvrir **Logcat**, filtrer sur le tag `CycleDeVie`.
2. Se connecter : on voit `onCreate → onStart → onResume`.
3. Ouvrir une autre activité puis revenir : `onPause → onStop` puis `onStart → onResume`.
4. Faire pivoter l'écran : `onPause → onStop → onDestroy` (isChangingConfigurations = true) puis un nouveau `onCreate`.
   Les données restent affichées car elles sont enregistrées dans la base SQLite.

## Livrables
- **Fiche de conception** : exporter le .docx en `fiche_de_conception_G3_Grp_1.pdf`.
- **GitHub** : `git add .`, `git commit -m "..."`, `git push`.
- **APK** : Android Studio → **Build > Build Bundle(s) / APK(s) > Build APK(s)** → `app/build/outputs/apk/debug/app-debug.apk`.

## En-têtes de fichiers
Chaque fichier Java/XML contient l'en-tête demandé (projet, fichier, description, responsables).
Par défaut les 4 membres y figurent ; adaptez la liste selon qui a réellement développé chaque fichier.
