# TP 3 : Du Servlet au MVC, réponses

## Question 1 : forward quand le login échoue, sendRedirect quand il réussit

**Échec : forward.** Le forward reste dans la même requête. Les attributs
`erreur` et `login` sont donc encore disponibles dans `login.jsp`, ce qui permet
d'afficher le message et de conserver le login saisi. Avec un redirect, le
navigateur ferait une nouvelle requête et ces attributs seraient perdus.

**Succès : redirect.** L'utilisateur est mémorisé en session, il n'y a rien à
transmettre dans la requête. Le redirect envoie le navigateur sur `/dashboard` :
l'URL affichée est la bonne, et un F5 ne renvoie pas le formulaire POST avec le
mot de passe.

## Question 2 : F5 juste après l'ajout d'un produit

**(a) Avec un forward.** La dernière requête du navigateur reste le POST. F5 la
rejoue (après un avertissement du navigateur) et le produit est ajouté une
deuxième fois : doublon.

**(b) Avec un redirect.** Le navigateur reçoit un 302 puis fait un GET
`/produits`. F5 ne fait que recharger la liste : pas de doublon.

Ce pattern s'appelle **PRG** (Post / Redirect / Get). Le message flash en
session sert à afficher une confirmation malgré le changement de requête.

## Question 3 : nom de produit `<script>alert('XSS')</script>`

Avec `${produit.nom}`, le texte est écrit tel quel dans la page. Le navigateur
l'interprète comme une vraie balise `<script>` et exécute le code : c'est une
faille XSS.

Avec `<c:out value="${produit.nom}"/>`, les caractères spéciaux sont échappés
(`<` devient `&lt;`, etc.). Le texte s'affiche tel quel, sans rien exécuter.

**Conclusion :** toute donnée saisie par un utilisateur doit être échappée à
l'affichage, avec `<c:out>` ou `${fn:escapeXml(...)}`.

## Question 4 : avantage du filtre

Le contrôle d'accès est écrit une seule fois, au lieu d'être recopié dans chaque
servlet. On ne peut pas l'oublier dans une nouvelle servlet : il suffit que son
URL soit couverte par `urlPatterns`. Les servlets se concentrent sur leur rôle
de contrôleur, et la règle se modifie à un seul endroit.

**Deux autres usages classiques :**
1. fixer l'encodage (`setCharacterEncoding("UTF-8")`) pour toutes les requêtes ;
2. journaliser (logs) chaque requête : URL, utilisateur, durée.

---

# TP 4 : Persistance JDBC, réponses

## Question 1 : classes modifiées et classes inchangées depuis le TP 3

**Modifiées :**
- `AppInitListener` : crée `ProduitDaoJdbc` (au lieu de l'ancien `ProduitDAO`) et `VenteDaoJdbc` ;
- `ProduitServlet` : dépend de l'interface `ProduitDao` (recherche + tri, `creer`/`modifier`, message si le produit est déjà vendu) ;
- `list.jsp` : formulaire de recherche/tri, formulaire *Vendre*, message d'erreur flash ;
- `AuthFilter` : une URL ajoutée (`/ventes`) ;
- `web.xml` (déplacé dans `WEB-INF/` + `<error-page>`), `pom.xml` (pilote MySQL), `.gitignore`.

**Ajoutées :** le package `dao` (`ProduitDao`, `ProduitDaoMemoire`, `ProduitDaoJdbc`,
`FabriqueConnexion`, `VenteDao`, `VenteDaoJdbc`, les exceptions), `VenteServlet`, `erreur-bd.jsp`.

**Inchangées :** `Produit`, `form.jsp`, `login.jsp`, `dashboard.jsp`, `LoginServlet`,
`LogoutServlet`, `DashboardServlet`.

**Ce que cela montre :** le passage de la Map à MySQL n'a touché que le **modèle**.
Le contrôleur ne connaît que l'interface `ProduitDao` : pour changer d'implémentation,
une seule ligne a été modifiée dans `AppInitListener`. Les vues et le filtre n'ont pas
bougé. C'est l'intérêt du découpage MVC et de l'interface DAO : chaque couche peut
évoluer sans casser les autres.

## Question 2 : `ORDER BY ?` et injection SQL

**Pourquoi pas `ORDER BY ?` :** un `?` remplace uniquement une **valeur**, jamais un nom
de colonne ou un mot-clé SQL. `ORDER BY ?` avec `"prix"` donnerait `ORDER BY 'prix'` :
un tri sur une chaîne constante, qui ne trie rien.

**Protection du paramètre `tri` :** une **liste blanche** (`Map ORDRES` dans
`ProduitDaoJdbc`). Seules 4 valeurs écrites dans le code peuvent entrer dans la requête
(`nom`, `prix`, `prix DESC`, `stock`). Toute autre valeur, par exemple
`nom;DROP TABLE produit`, est remplacée par le tri par défaut `nom`.

**Test `' OR '1'='1` :** aucun produit n'est affiché. Avec `PreparedStatement`, la saisie
est envoyée séparément de la requête : MySQL la traite comme une simple **valeur** et
cherche un nom contenant littéralement `' OR '1'='1`. Si on avait concaténé la saisie
dans le SQL, on aurait obtenu `WHERE nom LIKE '%' OR '1'='1%'`, une condition toujours
vraie qui afficherait tous les produits.

## Question 3 : faute dans le nom de la table (`ventes` au lieu de `vente`)

**(a) Avec la transaction :** l'`UPDATE` du stock s'exécute, puis l'`INSERT` échoue
(table inexistante). Le `catch` appelle `rollback()` : la baisse du stock est annulée.
**Le stock ne change pas** et la page `erreur-bd.jsp` s'affiche.

**(b) Sans `setAutoCommit(false)` :** chaque requête est validée immédiatement
(auto-commit). L'`UPDATE` est déjà enregistré quand l'`INSERT` échoue : `rollback()`
n'a plus rien à annuler. **Le stock a diminué alors qu'aucune vente n'est enregistrée** :
la base est incohérente.

**Conclusion :** quand plusieurs écritures forment une seule opération métier, il faut
une transaction (une seule connexion, `setAutoCommit(false)`, `commit()` si tout réussit,
`rollback()` sinon). C'est le « tout ou rien » (atomicité).

## Question 4 : pourquoi recopier le prix unitaire dans `vente`

Le prix d'un produit peut changer après la vente (promotion, hausse…). Si on relisait
le prix dans `produit` au moment d'afficher l'historique, une ancienne vente
s'afficherait avec le **nouveau** prix, ce qui fausserait les montants et le chiffre
d'affaires. Recopier `prix_unitaire` fige le prix **réellement payé** au moment de la
vente : une vente est un fait historique qui ne doit pas changer.


---

# TP 5 : Couche métier avec EJB, réponses

## Question 1 : `new CatalogueService()` au lieu de `@EJB`

L'objet serait un simple objet Java, **pas géré par le conteneur** :
- aucune injection : les champs `@Inject ProduitDao` et `VenteDao` resteraient à `null`,
  d'où une `NullPointerException` au premier appel ;
- aucune transaction gérée par le conteneur (pas de commit/rollback automatiques) ;
- pas de pool d'instances, pas d'intercepteurs, pas de sécurité.

Avec `@EJB`, la servlet reçoit un **proxy** fourni par le conteneur : à chaque appel,
il démarre la transaction, choisit une instance du pool (déjà injectée), puis valide
ou annule la transaction.

## Question 2 : où sont passés `commit` et `rollback` ?

Dans `VenteDaoJdbc.vendre` (TP 4), la transaction était **programmée à la main** :
`setAutoCommit(false)`, `commit()`, `rollback()`, avec une seule connexion à faire
circuler. Dans `VenteService.vendre`, il n'y a plus aucune de ces instructions :
la transaction est **déclarative**. Le conteneur la démarre à l'entrée de la méthode
(attribut `REQUIRED` par défaut), la **valide** si la méthode se termine normalement
et l'**annule** si elle lève une exception système ou une `@ApplicationException(rollback = true)`.

Les deux DAO ouvrent chacun leur connexion, mais elles viennent de la **DataSource
du serveur** déclarée avec `JtaManaged = true`. Le serveur **inscrit** automatiquement
chaque connexion obtenue pendant une transaction JTA dans **cette** transaction.
Les deux DAO travaillent donc dans la même transaction. C'est pour cela qu'on ne peut
plus utiliser `DriverManager` : une connexion ouverte ainsi échappe au conteneur.

## Question 3 : `@ApplicationException` retirée

Sans l'annotation, `RegleMetierException` (une `RuntimeException`) devient une
**exception système** pour le conteneur : il annule la transaction, détruit l'instance
de l'EJB et **l'enveloppe dans une `EJBException`**. La servlet ne reçoit donc plus
`StockInsuffisantException` mais une **`jakarta.ejb.EJBException`** : son
`catch (RegleMetierException e)` ne l'attrape plus, et l'utilisateur voit la page
d'erreur au lieu du message « stock insuffisant ».

Si `StockInsuffisantException` était une **exception vérifiée** (`extends Exception`)
non annotée, ce serait une exception d'application **sans rollback** (valeur par
défaut). Dans un panier de plusieurs produits, les lignes déjà vendues avant
l'erreur (stock diminué, ventes insérées) seraient **validées** : la commande serait
enregistrée à moitié, ce qui rend la base incohérente. Il faudrait alors appeler
`setRollbackOnly()` à la main, ou annoter l'exception avec `rollback = true`.

## Question 4 : pourquoi ne pas injecter `PanierService` avec `@EJB` dans un champ

Le conteneur ne crée **qu'une seule instance** de `PanierServlet`, partagée par
**tous les utilisateurs** (un thread par requête). Un champ `@EJB PanierService`
serait injecté une seule fois : **tous les utilisateurs partageraient le même
panier** (et y accéderaient en même temps).

On obtient donc le panier par une **recherche JNDI** (`java:module/PanierService`),
qui crée une nouvelle instance `@Stateful` à chaque recherche, **une fois par
utilisateur**, puis on la range dans **sa** session HTTP.

**Vérification :** connecté avec Chrome et Firefox en même temps, chaque navigateur
a sa propre session HTTP, donc son propre panier : ajouter un produit dans l'un
ne change pas le panier de l'autre.
