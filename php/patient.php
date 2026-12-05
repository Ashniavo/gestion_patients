<?php
declare(strict_types=1);

$patientId = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT, [
    'options' => ['min_range' => 1],
]);

if ($patientId === false || $patientId === null) {
    http_response_code(400);
    $errorMessage = 'Identifiant de patient invalide.';
    $patient = null;
} else {
    $apiKey = getenv('GESTION_PATIENTS_API_KEY');
    $apiBaseUrl = getenv('GESTION_PATIENTS_API_URL')
        ?: 'http://127.0.0.1:8090/gestion_patients/api/rest/patients/find';

    if ($apiKey === false || trim($apiKey) === '') {
        http_response_code(500);
        $errorMessage = 'La cle API du service patient n’est pas configuree.';
        $patient = null;
    } else {
        $apiUrl = $apiBaseUrl . '?' . http_build_query([
            'id' => $patientId,
            'key' => $apiKey,
        ]);
        $context = stream_context_create([
            'http' => [
                'method' => 'GET',
                'header' => "Accept: application/json\r\n",
                'timeout' => 5,
                'ignore_errors' => true,
            ],
        ]);

        $json = @file_get_contents($apiUrl, false, $context);
        $statusCode = 0;
        foreach ($http_response_header ?? [] as $header) {
            if (preg_match('/^HTTP\/\S+\s+(\d{3})/', $header, $matches)) {
                $statusCode = (int) $matches[1];
                break;
            }
        }

        $patient = is_string($json) ? json_decode($json, true) : null;
        if ($json === false || $statusCode >= 500 || $statusCode === 0) {
            http_response_code(502);
            $errorMessage = 'Le service des patients est temporairement indisponible.';
            $patient = null;
        } elseif ($statusCode === 401 || $statusCode === 403) {
            http_response_code(502);
            $errorMessage = 'Le service des patients refuse la cle API configuree.';
            $patient = null;
        } elseif ($statusCode === 404) {
            http_response_code(404);
            $errorMessage = 'Patient introuvable.';
            $patient = null;
        } elseif ($statusCode >= 400) {
            http_response_code(502);
            $errorMessage = 'Le service des patients a retourne une erreur.';
            $patient = null;
        } elseif (!is_array($patient) || !isset($patient['id'])) {
            http_response_code(502);
            $errorMessage = 'Le service des patients a retourne une reponse invalide.';
            $patient = null;
        } else {
            http_response_code(200);
            $errorMessage = null;
        }
    }
}

$escape = static fn ($value): string => htmlspecialchars(
    (string) $value,
    ENT_QUOTES | ENT_SUBSTITUTE,
    'UTF-8'
);
?>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Fiche patient</title>
    <style>
        body { font-family: system-ui, sans-serif; margin: 2rem auto; max-width: 36rem; padding: 0 1rem; color: #1f2937; }
        main { border: 1px solid #d1d5db; border-radius: .75rem; padding: 1.5rem; }
        h1 { margin-top: 0; }
        dt { color: #4b5563; font-weight: 600; margin-top: 1rem; }
        dd { margin: .25rem 0 0; overflow-wrap: anywhere; }
        .error { color: #b91c1c; }
    </style>
</head>
<body>
<main>
    <h1>Fiche patient</h1>
    <?php if ($patient !== null): ?>
        <dl>
            <dt>Identifiant</dt>
            <dd><?= $escape($patient['id']) ?></dd>
            <dt>Nom</dt>
            <dd><?= $escape($patient['nom'] ?? '') ?></dd>
            <dt>Email</dt>
            <dd><?= $escape($patient['email'] ?? '') ?></dd>
        </dl>
    <?php else: ?>
        <p class="error"><?= $escape($errorMessage) ?></p>
    <?php endif; ?>
</main>
</body>
</html>
