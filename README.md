# Budget Familial — TP1 Développement Mobile (EMSI)

Application Android (Java + XML) de **gestion des dépenses et du budget familial**.
Ce TP couvre uniquement les **interfaces graphiques** : les données sont fictives (en mémoire).
La base de données, les traitements asynchrones et les API Android viendront dans les TP suivants.

**Groupe 1 / G3** : Haddouch Charaf Eddine, Karroum Ayoub, Majdane Badr, Faik El Mehdi

## Lancer le projet
1. Compte de test : `demo@famille.ma` / `123456` .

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

## Exigences du TP1 → où les trouver
- **Composants** : TextView, EditText, Button, ImageView, RadioButton, CheckBox, Spinner, ListView, ProgressBar.
- **Conteneurs** : ConstraintLayout (login), LinearLayout, TableLayout (dashboard, historique, statistiques), FrameLayout (historique).
- **Données fictives + adaptateurs** : `data/DataStore.java`, `adapter/TransactionAdapter.java`, `adapter/BudgetAdapter.java`, ArrayAdapter des Spinner/ListView.
  Sélection d'un élément (membres) et actualisation après modification (`notifyDataSetChanged`).
- **Intent + putExtra/getStringExtra** : Login → Dashboard → toutes les autres activités.
- **Ressources** : `strings.xml`, `colors.xml`, `themes.xml`, drawables (shapes : `bg_button`, `bg_card`, `bg_input`…, vecteurs `ic_*`).
- **Toolbar + Options Menu** : `layout_toolbar.xml`, `menu_dashboard.xml` (4 actions), `menu_history.xml` (2 actions).
- **PopupMenu** : bouton « ⋮ » de chaque transaction (Historique) et bouton « Actions » (Membres).
- **AlertDialog** : suppression, déconnexion, à propos, modification d'un budget, changement de mot de passe.
- **DatePickerDialog / TimePickerDialog** : écrans dépense (date + heure) et revenu (date) — `BaseActivity`.
- **Cycle de vie** : `DashboardActivity` redéfinit onStart, onResume, onPause, onStop, onDestroy avec des `Log.d`.

## Tester le cycle de vie et la rotation
1. Ouvrir **Logcat**, filtrer sur le tag `CycleDeVie`.
2. Se connecter : on voit `onCreate → onStart → onResume`.
3. Ouvrir une autre activité puis revenir : `onPause → onStop` puis `onStart → onResume`.
4. Faire pivoter l'écran : `onPause → onStop → onDestroy` (isChangingConfigurations = true) puis un nouveau `onCreate`.
   Les données restent affichées car elles sont conservées dans `DataStore`.


