**TP Aide à la décision et intelligence artificielle (YSINL5D2)
 Fil rouge : « Le monde des blocs »

1. GROUPE  CC 10 :

Nom       : HADDAD
Prénom    : Chaima
N° étudiant : 22510751

Nom       : LAHDAR
Prénom    : Assia
N° étudiant : 22405061


2. Arborescence des classes:
.
├── bin
│
├── lib
│   ├── blocksworld.jar    //Bibliothèque fournie (affichage graphique)
│   └── bwgenerator.jar    //Bibliothèque fournie (génération d'états au hasard)
└── src
    ├── modelling          //Package du TP1
    │   ├── BooleanVariable.java
    │   ├── Constraint.java
    │   ├── Demo.java
    │   ├── DifferenceConstraint.java
    │   ├── Implication.java
    │   ├── UnaryConstraint.java
    │   └── Variable.java
    ├── planning           //Package du TP2
    │   ├── Action.java
    │   ├── AStarPlanner.java
    │   ├── BasicAction.java
    │   ├── BasicGoal.java
    │   ├── BFSPlanner.java
    │   ├── Demo.java
    │   ├── DFSPlanner.java
    │   ├── DijkstraPlanner.java
    │   ├── Goal.java
    │   ├── Heuristic.java
    │   └── Planner.java
    ├── cp                 //Package du TP Programmation par contraintes
    │   ├── AbstractSolver.java
    │   ├── ArcConsistency.java
    │   ├── BacktrackSolver.java
    │   ├── DomainSizeVariableHeuristic.java
    │   ├── HeuristicMACSolver.java
    │   ├── MACSolver.java
    │   ├── NbConstraintsVariableHeuristic.java
    │   ├── RandomValueHeuristic.java
    │   ├── Solver.java
    │   ├── ValueHeuristic.java
    │   └── VariableHeuristic.java
    ├── datamining         //Package du TP Extraction de connaissances
    │   ├── AbstractAssociationRuleMiner.java
    │   ├── AbstractItemsetMiner.java
    │   ├── Apriori.java
    │   ├── AssociationRule.java
    │   ├── AssociationRuleMiner.java
    │   ├── BooleanDatabase.java
    │   ├── BruteForceAssociationRuleMiner.java
    │   ├── Itemset.java
    │   └── ItemsetMiner.java
    └── blocksworld        //Nouvelles classes du fil rouge
        ├── ActionsMondeBlocs.java
        ├── AffichageBlocs.java
        ├── AlternatingPilesConstraints.java
        ├── BlocksWorld.java
        ├── BlocksWorldConstraints.java
        ├── ConstraintsDemo.java
        ├── CSPDemo.java
        ├── DemoExtraction.java
        ├── DemoPlanification.java
        ├── DeplacementBloc.java
        ├── HeuristiqueBlocsADeplacer.java
        ├── HeuristiqueBlocsMalPlaces.java
        ├── IncreasingConstraints.java
        ├── RegularConstraints.java
        ├── SinglePileConstraints.java
        └── VariablesBooleennesBlocs.java

3. Mode d'emploi :
 
**Package modelling
+----------------------+---------------------------------------------+
| Classe               | Rôle                                        |
+----------------------+---------------------------------------------+
| Variable             | Une variable : un nom et un domaine         |
| BooleanVariable      | Variable qui vaut true ou false             |
| Constraint           | Interface des contraintes                   |
| DifferenceConstraint | Contrainte v1 != v2                         |
| Implication          | Contrainte : si v1 dans S1 alors v2 dans S2 |
| UnaryConstraint      | Contrainte : v dans S                       |
| Demo                 | Démonstration du TP1                        |
+----------------------+---------------------------------------------+
 
**Package planning
+-----------------+------------------------------------------------+
| Classe          | Rôle                                           |
+-----------------+------------------------------------------------+
| Action          | Interface des actions                          |
| BasicAction     | Action avec préconditions, effets et coût      |
| Goal            | Interface des buts                             |
| BasicGoal       | But donné par des valeurs de variables         |
| Planner         | Interface des planificateurs                   |
| DFSPlanner      | Recherche en profondeur                        |
| BFSPlanner      | Recherche en largeur (plan le plus court)      |
| DijkstraPlanner | Plan de plus petit coût                        |
| Heuristic       | Interface des heuristiques                     |
| AStarPlanner    | A* : comme Dijkstra, guidé par une heuristique |
| Demo            | Démonstration du TP2                           |
+-----------------+------------------------------------------------+
 
**Package cp
+--------------------------------+-------------------------------------------------+
| Classe                         | Rôle                                            |
+--------------------------------+-------------------------------------------------+
| Solver                         | Interface des solveurs                          |
| AbstractSolver                 | Base commune des solveurs (isConsistent)        |
| BacktrackSolver                | Recherche avec retour arrière                   |
| ArcConsistency                 | Retire les valeurs impossibles des domaines     |
| MACSolver                      | Backtrack + cohérence d'arc à chaque étape      |
| VariableHeuristic              | Interface : choix de la prochaine variable      |
| ValueHeuristic                 | Interface : ordre des valeurs à essayer         |
| NbConstraintsVariableHeuristic | Variable dans le plus (ou moins) de contraintes |
| DomainSizeVariableHeuristic    | Variable au plus grand (ou plus petit) domaine  |
| RandomValueHeuristic           | Valeurs dans un ordre aléatoire                 |
| HeuristicMACSolver             | MAC qui utilise les deux heuristiques           |
+--------------------------------+-------------------------------------------------+
 
**Package datamining
+--------------------------------+--------------------------------------------+
| Classe                         | Rôle                                       |
+--------------------------------+--------------------------------------------+
| BooleanDatabase                | Base de données (items + transactions)     |
| Itemset                        | Ensemble d'items avec sa fréquence         |
| ItemsetMiner                   | Interface des extracteurs de motifs        |
| AbstractItemsetMiner           | Base commune : calcul de la fréquence      |
| Apriori                        | Motifs fréquents avec l'algorithme Apriori |
| AssociationRule                | Règle : prémisse -> conclusion             |
| AssociationRuleMiner           | Interface des extracteurs de règles        |
| AbstractAssociationRuleMiner   | Base commune : fréquence et confiance      |
| BruteForceAssociationRuleMiner | Règles d'association par force brute       |
+--------------------------------+--------------------------------------------+
 
**Package blocksworld
+-----------------------------+------------------------------------------------+
| Classe                      | Rôle                                           |
+-----------------------------+------------------------------------------------+
| BlocksWorld                 | Ex. 1 : variables on_b, fixed_b, free_p        |
| BlocksWorldConstraints      | Ex. 2 : contraintes de base                    |
| RegularConstraints          | Ex. 3 : contraintes de régularité              |
| IncreasingConstraints       | Ex. 4 : contraintes de croissance              |
| SinglePileConstraints       | Contraintes optionnelles : une seule pile      |
| AlternatingPilesConstraints | Contraintes optionnelles : piles alternées     |
| ConstraintsDemo             | Ex. 5 : démo des contraintes                   |
| ActionsMondeBlocs           | Ex. 6 : toutes les actions de déplacement      |
| DeplacementBloc             | Une action avec un nom lisible                 |
| HeuristiqueBlocsMalPlaces   | Ex. 7 : h1 = nombre de blocs mal placés        |
| HeuristiqueBlocsADeplacer   | Ex. 7 : h2 = nombre de blocs à déplacer        |
| AffichageBlocs              | Affichage des piles et simulation d'un plan    |
| DemoPlanification           | Ex. 8 : démo de la planification               |
| CSPDemo                     | Ex. 9 et 10 : démo des solveurs de contraintes |
| VariablesBooleennesBlocs    | Ex. 11 : variables booléennes d'un état        |
| DemoExtraction              | Ex. 12 : démo de l'extraction de connaissances |
+-----------------------------+------------------------------------------------+
 
->Le package cp utilise les classes Constraint et Variable (modelling).
->Le package datamining utilise les classes Variable et BooleanVariable (modelling).
->Le package planning utilise la classe Variable (modelling).
->Le package blocksworld utilise les classes des quatre autres packages :
  Variable, BooleanVariable, Implication... (modelling) ; BasicAction, BasicGoal,
  Heuristic, DFSPlanner, BFSPlanner, DijkstraPlanner, AStarPlanner (planning) ;
  les solveurs (cp) ; BooleanDatabase, Apriori, BruteForceAssociationRuleMiner
  (datamining).

4. COMPILATION

Depuis la racine du projet (le dossier qui contient lib et src) :

Sous Linux:
  javac -d bin -cp "lib/*" src/*/*.java

Sous Windows:
  javac -d bin -cp "lib/*" src/modelling/*.java src/planning/*.java src/cp/*.java src/datamining/*.java src/blocksworld/*.java

5. EXECUTION:

Sous Linux:
 **Variables et contraintes (partie 1)
  java -cp "bin:lib/*" blocksworld.ConstraintsDemo
 **Planification (partie 2)
  java -cp "bin:lib/*" blocksworld.DemoPlanification
  java -cp "bin:lib/*" blocksworld.DemoPlanification gui   //avec simulation graphique
 **Satisfaction de contraintes (partie 3)
  java -cp "bin:lib/*" blocksworld.CSPDemo
  java -cp "bin:lib/*" blocksworld.CSPDemo gui             //solutions affichées en fenêtre
 **Extraction de connaissances (partie 4)
  java -cp "bin:lib/*" blocksworld.DemoExtraction

Sous Windows: même commandes en remplaçant "bin:lib/*" par "bin;lib/*".

6. Génération de la javadoc : 
	javadoc -d doc -cp "lib/*" src/*/*.java
	
7. Démonstrations
(le détail des choix et des résultats, avec captures, est dans rapport_fil_rouge.pdf)

7.a) Partie 1 (exercice 5) : ConstraintsDemo teste plusieurs configurations
     (dont celle de l'énoncé) et affiche pour chacune si elle respecte les
     contraintes de base, régulières, croissantes et optionnelles.

7.b) Partie 2 (exercice 8) : DemoPlanification lance DFS, BFS, Dijkstra et A*
     (avec h1 et h2) sur 4 exemples. Elle affiche le temps, le nombre de noeuds
     explorés et le plan trouvé.

7.c) Partie 3 (exercices 9 et 10) : CSPDemo résout 5 problèmes (6 blocs,
     3 piles) avec Backtrack, MAC et MAC avec heuristiques. Elle affiche le
     temps de calcul et la solution trouvée (argument gui : solution en fenêtre).

7.d) Partie 4 (exercice 12) : DemoExtraction crée une base de 10 000 états au
     hasard, puis affiche les motifs fréquents et les règles d'association.


8. INFORMATIONS UTILES

Packages des TP :
- Sondes : DFSPlanner, BFSPlanner, DijkstraPlanner et AStarPlanner ont les
  méthodes activateNodeCount(boolean) et getNodeCount(). La sonde est
  désactivée par défaut et remise à zéro à chaque appel de plan(). Un noeud est
  compté lorsqu'il est exploré (retiré de open, ou visité en DFS).
- plan() retourne null s'il n'y a pas de solution, et une liste vide si l'état
  initial satisfait déjà le but.
- isSatisfiedBy lance une IllegalArgumentException si une variable du scope
  n'est pas affectée.
- Cohérence d'arc : enforceNodeConsistency, revise et ac1 modifient les
  domaines en place ; ac1 commence par la cohérence de noeud (contraintes
  unaires). Le constructeur de ArcConsistency lance une
  IllegalArgumentException si une contrainte n'est ni unaire ni binaire.
- MACSolver et HeuristicMACSolver travaillent sur une copie des domaines à
  chaque appel récursif, pour retrouver les domaines d'origine lors d'un retour
  arrière.
- NbConstraintsVariableHeuristic : true = variable dans le plus de contraintes,
  false = dans le moins. DomainSizeVariableHeuristic : true = plus grand
  domaine, false = plus petit domaine.
- AbstractAssociationRuleMiner.confidence (statique) calcule
  F(prémisse U conclusion) / F(prémisse).
- BruteForceAssociationRuleMiner.extract utilise Apriori pour obtenir les
  itemsets fréquents, puis teste toutes les prémisses candidates de chacun
  (tous les sous-ensembles sauf l'ensemble vide et l'ensemble lui-même).

Package blocksworld :

- Valeurs de on_b : une valeur b' >= 0 signifie « b est sur le bloc b' », une
  valeur -(p+1) signifie « b est sur la table dans la pile p ».
- Nombre d'actions : n(n-1)(n-2) + 2nm(n-1) + nm(m-1) (120 pour 4 blocs et
  3 piles). Les actions sont dans un LinkedHashSet : toujours le même ordre,
  donc les mêmes résultats d'une exécution à l'autre.
- Pour changer l'heuristique de A*, il suffit de passer une autre Heuristic au
  constructeur : new AStarPlanner(init, actions, goal, h1) au lieu de h2.
- Les méthodes de la sonde sont dans chaque planificateur et pas dans
  l'interface Planner : DemoPlanification garde donc le type précis de chaque
  planificateur.
- Dans une transaction, seules les variables vraies sont présentes ; fixed(b)
  est vrai pour tous les blocs sauf ceux en haut d'une pile, free(p) pour les
  piles vides.

9. PARTIES NON TRAITÉES

Aucune : les exercices 1 à 12 sont traités.
