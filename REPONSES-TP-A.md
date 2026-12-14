# TP A : protéger les tarifs — réponses

## Étape 1

### 1. Prendre ses marques
- `mvn -B test` → `Tests run: 1`, `BUILD SUCCESS`.

### 2. Premier test
- Test ajouté : `un_adulte_de_30_ans_en_zone_3_paie_600_francs`.
- Sabotage : `case 3 -> 600` remplacé par `case 3 -> 650`.
- Maven : `expected: 600 but was: 650` → on rétablit.
- Résultat : `Tests run: 2`.

### 3. Failure ou Error ?
- Pronostic : **Error**.
- Pourquoi : le code lance `IllegalArgumentException("Zone inconnue : 9")` avant même que `assertThat` s'exécute.
  - Failure = l'assertion est fausse.
  - Error = une exception imprévue arrête le test.
- Qui a tort : **le test**. Le tableau dit que la zone inconnue est refusée.
- Le test est ensuite supprimé.

### 4. Le voyageur réclame
- Il a raison : étudiant 20 ans zone 2 = 400 × 75 % = **300 FCFA**. Le code oubliait la réduction étudiante.
- Tests de protection : 70 ans zone 2 = 200 ; étudiant 60 ans zone 2 = 200.
- Test de la réclamation : rouge (`expected: 300 but was: 400`).
- Correction placée **après** le bloc senior :
  - l'étudiant de 60 ans obtient 25 % au lieu de 50 % ;
  - `un_etudiant_de_60_ans_en_zone_2_paie_200_francs` devient rouge (`expected: 200 but was: 300`).
- Correction finale : bloc étudiant **avant** le bloc senior (le senior écrase avec 50 %).
- Résultat : `Tests run: 5, Failures: 0`.
- **Le test qui a évité un nouveau défaut :** `un_etudiant_de_60_ans_en_zone_2_paie_200_francs`.

## Étape 2

### 5. Le test illisible
- Avec `age <= 5`, Maven reste **vert**.
- Pourquoi c'est grave : `y` vaut 0, donc le `if` est sauté et aucune assertion ne s'exécute. Le test passe sans rien vérifier.
- Trois défauts :
  1. Le nom `test2` ne dit pas ce qui est testé.
  2. Le `if` rend les assertions facultatives : le test peut passer sans rien vérifier.
  3. Il teste deux choses à la fois, avec des noms vagues (`x`, `y`), un calcul `600 / 2` et `isPositive()` au lieu de la valeur exacte.
- Remplacé par :
  - `une_personne_de_70_ans_en_zone_3_paie_300_francs`
  - `un_enfant_de_5_ans_en_zone_1_paie_plein_tarif` (rouge avec `age <= 5`)
- Résultat : `Tests run: 7`.

### 6. Les cas oubliés
- Adulte zone 2 = 400.
- Enfant de 4 ans = gratuit.
- Âge négatif = refus.
- Zone inconnue = refus.
- Résultat : `Tests run: 11`.

### 7. Les euros
- `isEqualTo(1.5245)` échoue : le vrai résultat est `1.5244901723741038`.
- Un `double` se compare avec une tolérance : `isCloseTo(1.5245, within(0.0001))`.
- Résultat : `Tests run: 15`.

## Étape 3

### 8. Le test paramétré (8 lignes)

| Ligne | Cas | Défaut attrapé |
|---|---|---|
| 1 | zone 3, 30 ans → 600 | prix zone 3 |
| 2 | zone 1, 5 ans → 200 | prix zone 1 (sab. 1), `age <= 5` (sab. 3) |
| 3 | zone 1, 4 ans → 0 | `age < 4` (sab. 4) |
| 4 | zone 2, 59 ans → 400 | prix zone 2 (sab. 2), `age >= 59` (sab. 6) |
| 5 | zone 2, 60 ans → 200 | `age > 60` (sab. 5) |
| 6 | zone 2, 20 ans étudiant → 300 | réduction 20 % (sab. 7) |
| 7 | zone 2, 60 ans étudiant → 200 | blocs échangés (sab. 8) |
| 8 | zone 3, 0 an → 0 | `age <= 0` (sab. 9) |

### 9. Les refus
- `une_zone_inconnue_est_refusee` : zones 0, 4, -1 avec `@ValueSource`.
- `un_age_negatif_est_refuse` : message exact `Age negatif : -1`.

## La chasse aux sabotages

| N° | Sabotage | Test (et ligne) devenu rouge |
|---|---|---|
| 1 | zone 1 : 200 → 250 | `le_prix_suit_le_tableau_des_tarifs` ligne 2 |
| 2 | zone 2 : 400 → 450 | `le_prix_suit_le_tableau_des_tarifs` lignes 4, 5, 6, 7 |
| 3 | `age < 5` → `age <= 5` | `le_prix_suit_le_tableau_des_tarifs` ligne 2 |
| 4 | `age < 5` → `age < 4` | `le_prix_suit_le_tableau_des_tarifs` ligne 3 |
| 5 | `age >= 60` → `age > 60` | `le_prix_suit_le_tableau_des_tarifs` lignes 5, 7 |
| 6 | `age >= 60` → `age >= 59` | `le_prix_suit_le_tableau_des_tarifs` ligne 4 |
| 7 | étudiant 25 → 20 | `le_prix_suit_le_tableau_des_tarifs` ligne 6 |
| 8 | blocs étudiant/senior échangés | `le_prix_suit_le_tableau_des_tarifs` ligne 7 |
| 9 | `age < 0` → `age <= 0` | `le_prix_suit_le_tableau_des_tarifs` ligne 8 (Error) |
| 10 | contrôle âge négatif supprimé | `un_age_negatif_est_refuse` |
| 11 | ajout `case 4 -> 800;` | `une_zone_inconnue_est_refusee` [zone 4] |
| 12 | Conversion : 655.957 → 655.0 | `ConversionTest` : mille euros + 1,5245 euro |

Code rétabli : tout est vert (16 tests : 12 dans `CalculTarifTest`, 4 dans `ConversionTest`).

## Bonus

### Le voisin gênant
- Deux tests ajoutent un prix dans une même liste `static`, puis attendent une taille de 1.
- Le second test exécuté trouve 2 éléments → rouge.
- Pourquoi : un champ `static` est partagé par tous les tests. JUnit ne recrée pas la liste.
- Correction : enlever `static` (JUnit crée une nouvelle instance par test) ou vider la liste dans un `@BeforeEach`.

### Le treizième sabotage
- Changement non vu : `prixPlein * (100 - reduction) / 100` → `prixPlein - prixPlein * reduction / 100`.
  - Ce n'est pas un défaut : le résultat est identique pour toutes les entrées valides.
- Vrai défaut non vu : `if (age >= 60 && age < 120)`. Une personne de 120 ans paierait plein tarif. Aucun test ne le voit.
