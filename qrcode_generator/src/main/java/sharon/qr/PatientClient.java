package sharon.qr;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

public final class PatientClient {

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final Gson gson = new Gson();
    private final URI uri;

    public PatientClient(String apiUrl, String apiKey) {
        String separator = apiUrl.contains("?") ? "&" : "?";
        String encodedKey = URLEncoder.encode(apiKey, StandardCharsets.UTF_8);
        this.uri = URI.create(apiUrl + separator + "key=" + encodedKey);
    }

    public List<PatientData> getAll() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = http.send(
                request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() != 200) {
            throw new IOException("L'API patients a retourne HTTP " + response.statusCode());
        }

        try {
            JsonElement json = JsonParser.parseString(response.body());
            if (!json.isJsonArray()) {
                throw new IOException("La reponse de l'API patients doit etre un tableau JSON");
            }
            PatientData[] patients = gson.fromJson(json, PatientData[].class);
            return Arrays.asList(patients);
        } catch (JsonSyntaxException e) {
            throw new IOException("La reponse de l'API patients est invalide", e);
        }
    }
}
