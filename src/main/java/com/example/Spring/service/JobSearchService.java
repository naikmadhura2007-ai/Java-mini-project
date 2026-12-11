
package com.example.Spring.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class JobSearchService {

    private static final String API_KEY = "a919794491msh11124a98f8a39eep19d9dbjsn8ea761e13e1c";
    private static final String API_HOST = "jsearch.p.rapidapi.com";

    public static String searchJobs(String query) {
        try {
            String url = "https://jsearch.p.rapidapi.com/search-v2?query="
                    + java.net.URLEncoder.encode(
                            query, java.nio.charset.StandardCharsets.UTF_8)
                    + "&page=1&num_pages=1&country=in";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("X-RapidAPI-Key", API_KEY)
                    .header("X-RapidAPI-Host", API_HOST)
                    .GET()
                    .build();

            HttpClient client = HttpClient.newHttpClient();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            return response.body();

        } catch (Exception e) {
            e.printStackTrace();
            return "Error fetching jobs: " + e.getMessage();
        }
    }

    public static void main(String[] args) {
        String result = searchJobs("Java Developer jobs in India");
        System.out.println(result);
    }
}