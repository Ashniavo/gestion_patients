<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<html>
<head>
    <title>Patients</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${ctx}/css/app.css">
</head>
<body>
    <main>
        <header class="page-header">
            <div>
                <h1>Patients</h1>
                <p class="muted">Consultez et gérez les dossiers patients.</p>
            </div>
            <div class="actions">
                <a class="button button-secondary" href="${ctx}/api/home">Accueil</a>
                <a class="button" href="${ctx}/api/patients/new">Ajouter un patient</a>
            </div>
        </header>

        <c:if test="${not empty message}">
            <p class="notice"><c:out value="${message}" /></p>
        </c:if>

        <section class="card table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>Nom</th>
                        <th>Email</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${patients}" var="p">
                        <tr>
                            <td><a href="${ctx}/api/patients/detail?id=${p.id}"><c:out value="${p.nom}" /></a></td>
                            <td><c:out value="${p.email}" /></td>
                            <td>
                                <div class="actions">
                                    <a class="button button-secondary" href="${ctx}/api/patients/edit?id=${p.id}">Modifier</a>
                                    <form class="inline-form" action="${ctx}/api/patients/delete" method="post">
                                        <input type="hidden" name="id" value="${p.id}">
                                        <button class="button-danger" type="submit">Supprimer</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty patients}">
                        <tr><td class="muted" colspan="3">Aucun patient enregistré.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </section>
    </main>
</body>
</html>
