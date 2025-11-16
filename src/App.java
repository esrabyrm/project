// App.java — Odev 1: Wikipedia search (Java 17 + Gson)

import com.google.gson.*;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        new ConsoleUI(new WikipediaClient()).run();
    }
}

class ConsoleUI {
    private final WikipediaClient client;
    private final Scanner in = new Scanner(System.in, StandardCharsets.UTF_8);

    public ConsoleUI(WikipediaClient client) {
        this.client = client;
    }

    public void run() {
        while (true) {
            System.out.print("Search (press q to quit): ");
            String q = in.nextLine().trim();
            if (q.equalsIgnoreCase("q")) break;
            if (q.isEmpty()) {
                System.out.println("Empty search term.");
                continue;
            }
            try {
                List<SearchResult> list = client.search(q);
                if (list.isEmpty()) {
                    System.out.println("No results.");
                    continue;
                }
                for (int i = 0; i < list.size(); i++) {
                    SearchResult r = list.get(i);
                    System.out.printf("%d. %s (id=%d)%n", i + 1, r.title, r.pageid);
                }
                System.out.print("Enter the number to open: ");
                String s = in.nextLine().trim();
                try {
                    int idx = Integer.parseInt(s) - 1;
                    if (idx < 0 || idx >= list.size()) {
                        System.out.println("Invalid number.");
                        continue;
                    }
                    client.openInBrowser(list.get(idx).pageid);
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a number.");
                }
            } catch (Exception e) {
                System.out.println("Network/JSON error: " + e.getMessage());
            }
        }
    }
}

class WikipediaClient {
    // You can switch 'ru' to 'tr' or 'en' if preferred
    private static final String API =
        "https://ru.wikipedia.org/w/api.php?format=json&formatversion=2&action=query&list=search&srsearch=";
    private static final String PAGE = "https://ru.wikipedia.org/w/index.php?curid=";

    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public List<SearchResult> search(String term) throws IOException, InterruptedException {
        String url = API + URLEncoder.encode(term, StandardCharsets.UTF_8) + "&utf8=1&origin=*";
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", "EsraOOP/1.0 (+local)")
                .GET()
                .build();

        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) {
            System.out.println("HTTP error code: " + res.statusCode());
            return List.of();
        }

        JsonElement rootEl;
        try {
            rootEl = JsonParser.parseString(res.body());
        } catch (Exception e) {
            System.out.println("JSON parse error: " + e.getMessage());
            return List.of();
        }
        if (!rootEl.isJsonObject()) {
            System.out.println("Unexpected response.");
            return List.of();
        }

        JsonObject root = rootEl.getAsJsonObject();
        if (!root.has("query")) return List.of();
        JsonObject query = root.getAsJsonObject("query");
        JsonArray arr = query.getAsJsonArray("search");
        if (arr == null) return List.of();

        List<SearchResult> out = new ArrayList<>();
        for (JsonElement e : arr) {
            JsonObject o = e.getAsJsonObject();
            String title = o.has("title") ? o.get("title").getAsString() : "(no title)";
            long id = o.has("pageid") ? o.get("pageid").getAsLong() : -1L;
            String snip = o.has("snippet") ? o.get("snippet").getAsString() : "";
            out.add(new SearchResult(title, id, snip));
        }
        return out;
    }

    public void openInBrowser(long pageId) {
        String url = PAGE + pageId;
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(url));
            } else {
                System.out.println("Browser could not be opened. URL: " + url);
            }
        } catch (Exception e) {
            System.out.println("Browser error: " + e.getMessage());
            System.out.println("URL: " + url);
        }
    }
}

class SearchResult {
    public final String title;
    public final long pageid;
    public final String snippet;

    public SearchResult(String title, long pageid, String snippet) {
        this.title = title;
        this.pageid = pageid;
        this.snippet = snippet;
    }
}



// KOD ÇALISTIRMA:

// chcp 65001
// java -Dfile.encoding=UTF-8 -cp "out;libs\gson-2.11.0.jar" App
