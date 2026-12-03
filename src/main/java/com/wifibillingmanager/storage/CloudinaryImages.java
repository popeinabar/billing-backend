package com.wifibillingmanager.storage;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonProperty;

public final class CloudinaryImages {

    private static final Pattern DELIVERY_URL = Pattern.compile(
            "https://res\\.cloudinary\\.com/[a-zA-Z0-9_-]+/image/upload/v[0-9]+/[a-zA-Z0-9_/-]+\\.(png|jpe?g)");
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();
    private static final int MAX_BYTES = 10 * 1024 * 1024;

    private CloudinaryImages() {
    }

    public static boolean isDeliveryUrl(String value) {
        return DELIVERY_URL.matcher(value).matches();
    }

    public static String upload(String config, MultipartFile file, String folder, String name) {
        URI credentials;
        try {
            credentials = URI.create(config);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("Invalid Cloudinary configuration");
        }

        String userInfo = credentials.getUserInfo();
        String cloud = credentials.getHost();
        if (!"cloudinary".equals(credentials.getScheme()) || cloud == null
                || !cloud.matches("[a-zA-Z0-9_-]+") || userInfo == null) {
            throw new IllegalStateException("Invalid Cloudinary configuration");
        }
        String[] keys = userInfo.split(":", 2);
        if (keys.length != 2 || keys[0].isBlank() || keys[1].isBlank()) {
            throw new IllegalStateException("Invalid Cloudinary configuration");
        }

        var factory = new JdkClientHttpRequestFactory(HTTP);
        factory.setReadTimeout(Duration.ofSeconds(30));
        var parts = new LinkedMultiValueMap<String, Object>();
        parts.add("file", file.getResource());
        parts.add("public_id", "wifi-billing/" + folder + "/" + name + "-" + java.util.UUID.randomUUID());
        parts.add("overwrite", "false");

        try {
            UploadResult result = RestClient.builder().requestFactory(factory).build().post()
                    .uri("https://api.cloudinary.com/v1_1/{cloud}/image/upload", cloud)
                    .headers(headers -> headers.setBasicAuth(keys[0], keys[1]))
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(parts)
                    .retrieve()
                    .body(UploadResult.class);
            if (result != null && result.url() != null
                    && result.url().startsWith("https://res.cloudinary.com/" + cloud + "/")
                    && isDeliveryUrl(result.url())) {
                return result.url();
            }
        } catch (RestClientException ex) {
            throw new IllegalStateException("Cloudinary image upload failed");
        }
        throw new IllegalStateException("Cloudinary returned an invalid image URL");
    }

    public static Image load(String url) throws IOException {
        Matcher matcher = DELIVERY_URL.matcher(url);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid Cloudinary image URL");
        }
        try {
            var request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).build();
            var response = HTTP.send(request, HttpResponse.BodyHandlers.ofInputStream());
            try (var body = response.body()) {
                if (response.statusCode() == 404) {
                    return null;
                }
                if (response.statusCode() != 200) {
                    throw new IOException("Cloudinary image request failed");
                }
                byte[] bytes = body.readNBytes(MAX_BYTES + 1);
                if (bytes.length > MAX_BYTES) {
                    throw new IOException("Cloudinary image exceeds the size limit");
                }
                return new Image(matcher.group(1).equals("png") ? "image/png" : "image/jpeg", bytes);
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException("Cloudinary image request interrupted");
        }
    }

    public record Image(String contentType, byte[] bytes) {
    }

    private record UploadResult(@JsonProperty("secure_url") String url) {
    }
}
