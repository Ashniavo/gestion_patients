<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<html>
<head>
    <title>Détail patient</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="${ctx}/css/app.css">
</head>
<body>
    <main>
        <header class="page-header">
            <h1>Détail du patient</h1>
            <a class="button button-secondary" href="${ctx}/api/patients">Retour à la liste</a>
        </header>

        <section class="card">
            <dl class="detail-grid">
                <div class="detail-item">
                    <dt>Identifiant</dt>
                    <dd><c:out value="${patient.id}" /></dd>
                </div>
                <div class="detail-item">
                    <dt>Nom</dt>
                    <dd><c:out value="${patient.nom}" /></dd>
                </div>
                <div class="detail-item">
                    <dt>Email</dt>
                    <dd><c:out value="${patient.email}" /></dd>
                </div>
            </dl>

            <h2>QR code</h2>
            <img class="qr-code" src="<c:out value='${qrCodeUrl}' />" alt="QR code du patient">

            <div class="actions">
                <a class="button" href="${ctx}/api/patients/edit?id=${patient.id}">Modifier</a>
            </div>
        </section>
    </main>
</body>
</html>
