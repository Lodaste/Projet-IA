# Projet-IA
Moteur de fait chainage avant arrière

## Moteur de niveau 0 (Déprécié)

### Mise au propre des variables de l'algorithme

**Syntaxe**
- mot : chaine de caractères
- élément mot | NON mot
- fait : élément
- prémisse/antécédent : *élément | élément ET prémisse
- conséquent : prémisse
- règle : nom, prémisse -> conséquent

**Variables globales**
- BR : base de règles, ensemble de règles
- Demandables : ensemble des faits dont la valeur peut être demandée à l'utilisateur (≠ des fait déductibles par inférences)
- BF : base de fait, les fait initiaux
- VF(fait) : valeur d'un fait (booléen)dans BF
- VA (mot, règle) : valeur (*affirmation (V) ou négation (F)*) du mot dans l'**antécédent** de la règle
- VC(mot, règle)  : valeur (*affirmation (V) ou négation (F)*) du mot dans le **conséquent** de la règle
- bool inf : effectuer une inférence (ou pas)
- int nbrInf : nombre d'inférences 

## Moteur de niveau 0+

### Mise au propre des variables de l'algorithme

**Syntaxe**
- mot : chaine de caractères
- opératiion : = | != | > | >= | < | <=
- valeur : entier, réel, booléen, texte
- fait : booléen, mot, opération, valeur
- prémisse/antécédent : fait | fait ET fait
- conséquent : prémisse
- règle : nom, prémisse -> conséquent

**Variables globales**
- BR : base de règles, ensemble de règles
- Demandables : ensemble des faits dont la valeur peut être demandée à l'utilisateur (≠ des fait déductibles par inférences)
- BF : base de fait : les fait initiaux | finaux 
- implique(fait, fait) : (*affirmation (V) ou négation (F)*) cherche à savoir un si fait en implique un autre
- implique(fait, fait) : (*affirmation (V) ou négation (F)*) cherche à savoir si un fait en implique un autre
- demo(fait) : booléen. Démontre le fait par chaînage arrière. Retourne V si le fait est établi, F sinon. Chaque règle appliquée incrémente nbrInf et ajoute son conséquent à BF
- verif(fait) : booléen. Vérifie si le fait est établi par la BF seule, sans inférence ni question à l'utilisateur. Retourne V s'il existe un fait b de BF tel que implique(b, fait) = V, sinon F
- bool inf : effectuer une inférence (ou pas)
- int nbrInf : nombre d'inférences 

### Fonctionnement des règles et conditions

#### A. Valeur exacte connue
| Prémisse | Conclusion | Résultat |
|---|---|---|
| `pluie = 40` | `pluie > 30` | true |
| `pluie = 20` | `pluie > 30` | false |
| `pluie = 30` | `pluie >= 30` | true |
| `pluie = 30` | `pluie > 30` | false |
| `pluie = 30` | `pluie = 30` | true |
| `pluie = 30` | `pluie != 25` | true |
| `pluie = 40` | `pluie > 30.5` | true |
| `pluie = 20.0` | `pluie = 20` | true |
#### B. Contrainte numérique vers contrainte numérique
| Prémisse | Conclusion | Résultat |
|---|---|---|
| `x > 50` | `x > 30` | true |
| `x > 30` | `x > 50` | false |
| `x > 20` | `x >= 20` | true |
| `x >= 20` | `x > 20` | false |
| `x >= 30` | `x > 29` | true |
| `x > 20` | `x != 20` | true |
| `x > 20` | `x != 10` | true |
| `x > 20` | `x != 30` | false |
| `x >= 20` | `x != 20` | false |
| `x < 10` | `x <= 10` | true |
| `x <= 10` | `x < 10` | false |
| `x < 10` | `x != 15` | true |
| `x > 20` | `x < 30` | false |
| `x != 20` | `x != 20` | true |
| `x != 20` | `x > 10` | false |
#### C. Avec NON
| Prémisse | Conclusion | Résultat |
|---|---|---|
| `NON pluie > 30` | `pluie <= 30` | true |
| `NON pluie > 30` | `pluie < 40` | true |
| `NON pluie = 40` | `pluie != 40` | true |
| `NON pluie = 40` | `pluie > 30` | false |
| `pluie = 20` | `NON pluie > 30` | true |
#### D. Texte
| Prémisse | Conclusion | Résultat |
|---|---|---|
| `ciel = Clair` | `ciel = Clair` | true |
| `ciel = Clair` | `ciel != Gris` | true |
| `ciel = Clair` | `ciel = Gris` | false |
| `ciel != Clair` | `ciel != Clair` | true |
| `NON ciel = Clair` | `ciel != Clair` | true |
| `ciel != Clair` | `ciel = Gris` | false |
| `ciel = Clair` | `ciel = clair` | false |
| `ciel = Clair` | `ciel > A` | false |
| `pluie > beaucoup` | `pluie > beaucoup` | true |
| `pluie > beaucoup` | `pluie >= beaucoup` | false |
| `pluie = beaucoup` | `pluie > beaucoup` | false |
#### E. Booléens
| Prémisse | Conclusion | Résultat |
|---|---|---|
| `vent = true` | `vent = true` | true |
| `vent = true` | `vent = false` | false |
| `NON neige = true` | `neige = false` | true |
| `neige = false` | `NON neige = true` | true |
| `vent = true` | `NON vent = true` | false |
#### F. Mots et familles de valeurs
| Prémisse | Conclusion | Résultat |
|---|---|---|
| `pluie = 40` | `vent > 30` | false |
| `PLUIE = 40` | `pluie > 30` | true |
| `vent = true` | `vent = oui` | false |
| `pluie = 40` | `pluie = 40` | false |
#### Limites connues (false = incertain, pas forcément faux)
| Prémisse | Conclusion | Résultat |
|---|---|---|
| `x >= 30` | `x = 30` | false |
| `x <= 30` | `x = 30` | false |
| `x > 30` | `x >= 31` | false |
| `x > 20` | `x != 30` | false |

##### Exemple
| Premisse | Conclusion | Raisonnement | Transposition (code) | Résultat |
|---|---|---|---|---|
x > 20 | x != 20 | 20 est exclu, donc x ne peut pas valoir 20 | 20 >= 20 | Vrai
x > 20 | x != 10 | 10 est exclu, donc x ne peut pas valoir 10 | 20 >= 10 | Vrai
x > 20 | x != 30 | 30 est permis, donc x peut valoir 30 ou non | 20 >= 30 | Incertain/Faux

	    
