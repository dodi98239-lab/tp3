<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Produits</title>
</head>
<body>
    <c:set var="ctx" value="${pageContext.request.contextPath}"/>

    <h1>Catalogue de produits</h1>

    <%-- Message flash : affiché une seule fois, puis retiré de la session --%>
    <c:if test="${not empty sessionScope.flash}">
        <p style="color:green"><c:out value="${sessionScope.flash}"/></p>
        <c:remove var="flash" scope="session"/>
    </c:if>

    <%-- Message d'erreur flash (stock insuffisant, produit déjà vendu...) --%>
    <c:if test="${not empty sessionScope.flashErreur}">
        <p style="color:red"><c:out value="${sessionScope.flashErreur}"/></p>
        <c:remove var="flashErreur" scope="session"/>
    </c:if>

    <p><a href="${ctx}/produits?action=new">Ajouter un produit</a>
       | <a href="${ctx}/ventes">Historique des ventes</a>
       | <a href="${ctx}/panier">Mon panier</a></p>

    <%-- Recherche par nom + tri (GET : l'URL peut être rechargée ou partagée) --%>
    <form method="get" action="${ctx}/produits">
        <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Rechercher un nom">
        <select name="tri">
            <option value="nom" ${tri == 'nom' or empty tri ? 'selected' : ''}>Nom</option>
            <option value="prix" ${tri == 'prix' ? 'selected' : ''}>Prix croissant</option>
            <option value="prix_desc" ${tri == 'prix_desc' ? 'selected' : ''}>Prix décroissant</option>
            <option value="stock" ${tri == 'stock' ? 'selected' : ''}>Stock</option>
        </select>
        <button type="submit">Rechercher</button>
        <a href="${ctx}/produits">Réinitialiser</a>
    </form>

    <c:if test="${empty produits}">
        <p>Aucun produit</p>
    </c:if>

    <c:if test="${not empty produits}">
        <table border="1" cellpadding="5">
            <tr><th>Nom</th><th>Description</th><th>Prix</th><th>Stock</th><th>Actions</th><th>Vendre</th><th>Panier</th></tr>
            <c:forEach var="p" items="${produits}">
                <tr>
                    <td><c:out value="${p.nom}"/></td>
                    <td><c:out value="${p.description}"/></td>
                    <td><fmt:formatNumber value="${p.prix}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td style="${p.stock == 0 ? 'color:red' : ''}">${p.stock}</td>
                    <td>
                        <a href="${ctx}/produits?action=edit&amp;id=${p.id}">Éditer</a>
                        <form method="post" action="${ctx}/produits?action=delete" style="display:inline"
                              onsubmit="return confirm('Supprimer ce produit ?');">
                            <input type="hidden" name="id" value="${p.id}">
                            <button type="submit">Supprimer</button>
                        </form>
                    </td>
                    <td>
                        <%-- Partie 4 : vente (POST vers /ventes) --%>
                        <form method="post" action="${ctx}/ventes" style="display:inline">
                            <input type="hidden" name="produitId" value="${p.id}">
                            <input type="number" name="quantite" value="1" min="1" style="width:60px">
                            <button type="submit">Vendre</button>
                        </form>
                    </td>
                    <td>
                        <%-- TP 5 : ajout au panier (POST vers /panier, action=ajouter) --%>
                        <form method="post" action="${ctx}/panier" style="display:inline">
                            <input type="hidden" name="action" value="ajouter">
                            <input type="hidden" name="produitId" value="${p.id}">
                            <input type="number" name="quantite" value="1" min="1" style="width:60px">
                            <button type="submit">Au panier</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:if>

    <p><a href="${ctx}/dashboard">Retour au tableau de bord</a></p>
</body>
</html>