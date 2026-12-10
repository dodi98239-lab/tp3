<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Mon panier</title>
</head>
<body>
    <c:set var="ctx" value="${pageContext.request.contextPath}"/>

    <h1>Mon panier</h1>

    <%-- Messages flash : affichés une seule fois --%>
    <c:if test="${not empty sessionScope.flash}">
        <p style="color:green"><c:out value="${sessionScope.flash}"/></p>
        <c:remove var="flash" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashErreur}">
        <p style="color:red"><c:out value="${sessionScope.flashErreur}"/></p>
        <c:remove var="flashErreur" scope="session"/>
    </c:if>

    <c:if test="${empty lignes}">
        <p>Votre panier est vide.</p>
    </c:if>

    <c:if test="${not empty lignes}">
        <table border="1" cellpadding="5">
            <tr><th>Produit</th><th>Prix unitaire</th><th>Quantité</th><th>Sous-total</th><th></th></tr>
            <c:forEach var="ligne" items="${lignes}">
                <tr>
                    <td><c:out value="${ligne.produit.nom}"/></td>
                    <td><fmt:formatNumber value="${ligne.produit.prix}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td>${ligne.quantite}</td>
                    <td><fmt:formatNumber value="${ligne.sousTotal}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td>
                        <form method="post" action="${ctx}/panier" style="display:inline">
                            <input type="hidden" name="action" value="retirer">
                            <input type="hidden" name="produitId" value="${ligne.produit.id}">
                            <button type="submit">Retirer</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <tr>
                <th colspan="3" style="text-align:right">Total</th>
                <th><fmt:formatNumber value="${total}" minFractionDigits="2" maxFractionDigits="2"/></th>
                <th></th>
            </tr>
        </table>

        <form method="post" action="${ctx}/panier">
            <input type="hidden" name="action" value="commander">
            <p><button type="submit">Commander</button></p>
        </form>
    </c:if>

    <p><a href="${ctx}/produits">Continuer mes achats</a></p>
</body>
</html>
