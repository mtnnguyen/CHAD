package data_access;

import entity.GameSummary;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;


public class ImportLiChess {
    public static List<GameSummary> importGames(String username)
            throws IOException, InterruptedException {
        HttpRequest request = requestFor(username);
        HttpResponse<String> response;
        try {
            response = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        }
        catch (IOException ex) {
            throw new IOException("Could not reach Lichess. Check your connection and try again.", ex);
        }
        return parseResponse(response.statusCode(), response.body());
    }

    static HttpRequest requestFor(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Enter a Lichess username.");
        }
        String encodedUsername = URLEncoder.encode(username.strip(), StandardCharsets.UTF_8)
                .replace("+", "%20");
        return HttpRequest.newBuilder()
                .uri(URI.create("https://lichess.org/api/games/user/" + encodedUsername + "?max=100&opening=true"))
                .header("Accept", "application/x-chess-pgn")
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
    }

    static List<GameSummary> parseResponse(int status, String body) throws IOException {
        if (status == 400 || status == 404) {
            throw new IOException("Lichess could not find that username. Check the spelling and try again.");
        }
        if (status == 429) {
            throw new IOException("Lichess is rate limiting requests. Try again later.");
        }
        if (status != 200) {
            throw new IOException("Lichess could not complete the import (HTTP " + status + "). Try again later.");
        }
        return PgnParser.parse(body);
    }
}
