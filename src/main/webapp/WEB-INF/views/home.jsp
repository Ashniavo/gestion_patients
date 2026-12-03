<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<html>
<head>
    <title>Accueil</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${ctx}/css/app.css">
</head>
<body>
    <main>
        <header class="page-header">
            <h1>Mon espace</h1>
            <a class="button button-secondary" href="${ctx}/api/logout">Se déconnecter</a>
        </header>

        <section class="card">
            <h2>Mes informations</h2>
            <dl class="detail-grid">
                <div class="detail-item">
                    <dt>Nom</dt>
                    <dd><c:out value="${utilisateur.nom}" /></dd>
                </div>
                <div class="detail-item">
                    <dt>Email</dt>
                    <dd><c:out value="${utilisateur.email}" /></dd>
                </div>
            </dl>

            <c:if test="${utilisateur.role == 'MEDECIN'}">
                <a class="button" href="${ctx}/api/patients">Gérer les patients</a>
            </c:if>
        </section>
    </main>
</body>
</html>
