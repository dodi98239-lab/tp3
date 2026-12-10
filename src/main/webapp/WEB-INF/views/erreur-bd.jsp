<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Erreur base de données</title>
</head>
<body>
    <c:set var="ctx" value="${pageContext.request.contextPath}"/>

    <h1>Service momentanément indisponible</h1>
    <p>Un problème est survenu lors de l'accès à la base de données.
       Veuillez réessayer dans quelques instants.</p>

    <%-- Message de la DonneesException (écrit par nous, sans détail technique SQL) --%>
    <c:if test="${not empty pageContext.exception}">
        <p style="color:red"><c:out value="${pageContext.exception.message}"/></p>
    </c:if>

    <p><a href="${ctx}/produits">Retour à la liste des produits</a></p>
</body>
</html>
