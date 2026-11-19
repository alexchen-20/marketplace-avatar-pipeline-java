package com.example.avatar;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class InfraiImageClient {
    public static final String base_url = "https://api.infrai.cc/v1";
    private final String key;
    private final HttpClient http;

    public InfraiImageClient(String key, HttpClient http) {
        this.key = key;
        this.http = http;
    }

    public String upload(String file, String filename) throws Exception {
        return post("/image/upload", "{\"file\":\"" + file + "\",\"filename\":\"" + filename + "\"}");
    }

    public String smartCrop(String image, String aspect) throws Exception {
        return post("/image/smart_crop", "{\"image\":\"" + image + "\",\"aspect\":\"" + aspect + "\"}");
    }

    public String resize(String image) throws Exception {
        return post("/image/resize", "{\"image\":\"" + image + "\",\"width\":256,\"height\":256,\"fit\":\"cover\",\"enlarge\":false,\"format\":\"webp\",\"store\":true}");
    }

    public String updateUser(String userId, String image) throws Exception {
        return patch("/auth/user/update/" + userId, "{\"metadata\":{\"avatar\":\"" + image + "\"}}");
    }

    private String post(String path, String body) throws Exception { return request("POST", path, body); }
    private String patch(String path, String body) throws Exception { return request("PATCH", path, body); }

    private String request(String method, String path, String body) throws Exception {
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(base_url + path))
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> response;
            try { response = http.send(request, HttpResponse.BodyHandlers.ofString()); }
            catch (IOException e) { throw e; }
            String envelope = response.body();
            if (!isOk(envelope)) throw new InfraiError(errorCode(envelope), response.statusCode());
            if (response.statusCode() != 429) return data(envelope);
            long delay = retryAfter(response, attempt);
            Thread.sleep(delay);
        }
        throw new IOException("request retry budget exhausted");
    }

    private static boolean isOk(String json) { return json.contains("\"ok\":true"); }
    private static String data(String json) {
        Matcher matcher = Pattern.compile("\\\"data\\\"\\s*:\\s*\\\"([^\\\"]+)").matcher(json);
        return matcher.find() ? matcher.group(1) : json;
    }
    private static String errorCode(String json) {
        Matcher matcher = Pattern.compile("\\\"code\\\"\\s*:\\s*\\\"([^\\\"]+)").matcher(json);
        return matcher.find() ? matcher.group(1) : "request rejected";
    }
    private static long retryAfter(HttpResponse<String> response, int attempt) {
        return response.headers().firstValue("Retry-After").map(v -> Long.parseLong(v) * 1000L).orElse(250L * (1L << attempt));
    }
}
