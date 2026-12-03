<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<html>
<head>
    <title><c:out value="${titre}" /></title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${ctx}/css/app.css">
</head>
<body>
    <main>
        <header class="page-header">
            <h1><c:out value="${titre}" /></h1>
            <a class="button button-secondary" href="${ctx}/api/patients">Retour à la liste</a>
        </header>

        <section class="card">
            <c:if test="${not empty erreurs}">
                <ul class="error-list">
                    <c:forEach items="${erreurs}" var="e">
                        <li><c:out value="${e}" /></li>
                    </c:forEach>
                </ul>
            </c:if>

            <form class="stack" action="${ctx}/api/patients/${action}" method="post">
                <c:if test="${action == 'update'}">
                    <input type="hidden" name="patient.id" value="${patient.id}">
                </c:if>

                <label class="field">Nom
                    <input type="text" name="patient.nom" value="<c:out value='${patient.nom}' />" autocomplete="name" required>
                </label>

                <label class="field">Adresse e-mail
                    <input type="email" name="patient.email" value="<c:out value='${patient.email}' />" autocomplete="email" required>
                </label>

                <label class="field">Mot de passe
                    <c:if test="${action == 'save'}">
                        <input type="password" name="patient.motDePasse" autocomplete="new-password" required>
                    </c:if>
                    <c:if test="${action == 'update'}">
                        <input type="password" name="patient.motDePasse" autocomplete="new-password">
                        <small class="muted">Laissez vide pour ne pas le modifier.</small>
                    </c:if>
                </label>

                <div class="actions form-actions">
                    <button type="submit">Enregistrer</button>
                    <a class="button button-secondary" href="${ctx}/api/patients">Annuler</a>
                </div>
            </form>
        </section>
    </main>
</body>
</html>
