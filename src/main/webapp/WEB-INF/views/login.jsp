<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<html>
<head>
    <title>Connexion</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${ctx}/css/app.css">
</head>
<body>
    <main class="card card-narrow">
        <div class="stack">
            <div>
                <h1>Connexion</h1>
                <p class="muted">Connectez-vous à votre espace de gestion.</p>
            </div>

            <c:if test="${not empty error}">
                <p class="error-list"><c:out value="${error}" /></p>
            </c:if>

            <form class="stack" action="${ctx}/api/login" method="post">
                <label class="field">Adresse e-mail
                    <input type="email" name="login.email" placeholder="nom@exemple.com" autocomplete="username" required>
                </label>
                <label class="field">Mot de passe
                    <input type="password" name="login.motDePasse" placeholder="Votre mot de passe" autocomplete="current-password" required>
                </label>
                <button type="submit">Se connecter</button>
            </form>
        </div>
    </main>
</body>
</html>
