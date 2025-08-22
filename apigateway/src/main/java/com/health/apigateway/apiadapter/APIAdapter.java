package com.health.apigateway.apiadapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Adapter for forwarding HTTP requests.
 */
@Component
public class APIAdapter {

    private final HttpClient httpClient;
    private static final String WEB_KIT_BOUNDARY = "----WebKitFormBoundary";

    /**
     * Constructor to initialize the HttpClient with HTTP/2 support.
     */
    public APIAdapter() {
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .build();
    }

    /**
     * Forwards an HTTP request with the specified parameters.
     *
     * @param url     the URL to which the request is sent.
     * @param method  the HTTP method (GET, POST, PUT, DELETE).
     * @param body    the body of the request (for POST/PUT).
     * @param headers the headers to include in the request.
     * @return the response body as a String.
     * @throws IOException          if an I/O error occurs.
     * @throws InterruptedException if the operation is interrupted.
     */
    public HttpResponse<String> forwardRequest(String url, String method, String body, Map<String, String> headers)
            throws IOException, InterruptedException {
        HttpRequest request = createRequest(url, method, body, headers);
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Creates an HTTP request with the specified parameters.
     *
     * @param url     the URL for the request.
     * @param method  the HTTP method (GET, POST, PUT, DELETE).
     * @param body    the body of the request (for POST/PUT).
     * @param headers the headers to include in the request.
     * @return the built HttpRequest object.
     */
    private HttpRequest createRequest(String url, String method, String body, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url));

        // Add headers if provided
        if (headers != null && !headers.isEmpty()) {
            headers.forEach(builder::header);
        }

        // Set the HTTP method and body if applicable
        switch (method.toUpperCase()) {
            case "GET" -> builder.GET();
            case "POST" -> builder.POST(HttpRequest.BodyPublishers.ofString(body != null ? body : ""));
            case "PUT" -> builder.PUT(HttpRequest.BodyPublishers.ofString(body != null ? body : ""));
            case "DELETE" -> builder.DELETE();
            default -> throw new UnsupportedOperationException("HTTP method " + method + " is not supported.");
        }

        return builder.build();
    }
    
	public HttpResponse<String> forwardMultipartRequest(String url, String method, MultiValueMap<String, Object> body,
			HttpHeaders headers) throws IOException, InterruptedException {

		String boundary = WEB_KIT_BOUNDARY + UUID.randomUUID().toString();

		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

		for (Map.Entry<String, List<Object>> entry : body.entrySet()) {
			for (Object value : entry.getValue()) {
				outputStream.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));

				if (value instanceof ByteArrayResource) {
					ByteArrayResource resource = (ByteArrayResource) value;
					String filename = resource.getFilename();
					outputStream.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"; filename=\""
							+ filename + "\"\r\n").getBytes(StandardCharsets.UTF_8));
					outputStream
							.write(("Content-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8));
					outputStream.write(resource.getByteArray());
					outputStream.write("\r\n".getBytes(StandardCharsets.UTF_8));
				}
			}
		}
		outputStream.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
		byte[] finalBody = outputStream.toByteArray();
		HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(url)).header("Content-Type",
				"multipart/form-data; boundary=" + boundary);
		headers.forEach((key, values) -> values.forEach(value -> builder.header(key, value)));
		HttpRequest request = builder.method(method, HttpRequest.BodyPublishers.ofByteArray(finalBody)).build();
		return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
	}

	public HttpResponse<String> forwardRequest(String url, String method, Object body, Map<String, String> headers)
			throws IOException, InterruptedException {

		ObjectMapper objectMapper = new ObjectMapper();
		String requestBody = (body != null) ? objectMapper.writeValueAsString(body) : null;
		HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.header("Content-Type", "application/json")  // Explicitly set content-type
				.header("Accept", "application/json");
		if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)) {
			requestBuilder.method(method, HttpRequest.BodyPublishers.ofString(requestBody));
		} else {
			requestBuilder.method(method, HttpRequest.BodyPublishers.noBody());
		}

		HttpRequest request = requestBuilder.build();
		return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
	}
}
