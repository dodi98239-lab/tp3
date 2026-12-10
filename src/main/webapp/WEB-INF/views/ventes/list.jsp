<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Historique des ventes</title>
</head>
<body>
    <c:set var="ctx" value="${pageContext.request.contextPath}"/>

    <h1>Historique des ventes</h1>

    <c:if test="${empty ventes}">
        <p>Aucune vente</p>
    </c:if>

    <c:if test="${not empty ventes}">
        <table border="1" cellpadding="5">
            <tr><th>Date</th><th>Produit</th><th>Quantité</th><th>Prix unitaire</th><th>Total</th></tr>
            <c:forEach var="v" items="${ventes}">
                <tr>
                    <td><fmt:formatDate value="${v.dateVente}" pattern="dd/MM/yyyy HH:mm"/></td>
                    <td><c:out value="${v.nomProduit}"/></td>
                    <td>${v.quantite}</td>
                    <td><fmt:formatNumber value="${v.prixUnitaire}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td><fmt:formatNumber value="${v.total}" minFractionDigits="2" maxFractionDigits="2"/></td>
                </tr>
            </c:forEach>
        </table>
    </c:if>

    <p><a href="${ctx}/produits">Retour aux produits</a></p>
</body>
</html>
