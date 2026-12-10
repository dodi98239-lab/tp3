<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Erreur base de données</title>
</head>
<body>
    <h1>Service momentanément indisponible</h1>
    <p>Un problème est survenu lors de l'accès à la base de données.
       Veuillez réessayer dans quelques instants.</p>
    <%-- Pas de détail technique affiché à l'utilisateur --%>
    <p><a href="${pageContext.request.contextPath}/produits">Retour à la liste des produits</a></p>
</body>
</html>
