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