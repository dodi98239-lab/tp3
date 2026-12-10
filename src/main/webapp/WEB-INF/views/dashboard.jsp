<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Tableau de bord</title>
</head>
<body>
    <c:set var="ctx" value="${pageContext.request.contextPath}"/>

    <h1>Tableau de bord</h1>
    <p>Bienvenue <c:out value="${user}"/></p>

    <ul>
        <li><a href="${ctx}/produits">Gestion des produits</a></li>
        <li><a href="${ctx}/panier">Mon panier</a></li>
        <li><a href="${ctx}/logout">Déconnexion</a></li>
    </ul>
</body>
</html>