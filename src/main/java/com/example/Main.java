package com.example;

import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

public class Main {

    private static final String BASE_URL = "http://94.198.50.185:7081/api/users";

    public static void main(String[] args) {
        RestTemplate restTemplate = new RestTemplate();

        ResponseEntity<String> responseGet = restTemplate.exchange(
                BASE_URL,
                HttpMethod.GET,
                null,
                String.class
        );

        List<String> cookies = responseGet.getHeaders().get(HttpHeaders.SET_COOKIE);
        if (cookies == null || cookies.isEmpty()) {
            throw new RuntimeException("Не удалось получить сессию!");
        }
        String sessionId = extractSessionId(cookies.get(0));
        System.out.println("Получен JSESSIONID: " + sessionId);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Cookie", "JSESSIONID=" + sessionId);
        headers.setContentType(MediaType.APPLICATION_JSON);

        StringBuilder code = new StringBuilder();

        User newUser = new User(3L, "James", "Brown", (byte) 25);
        HttpEntity<User> postRequest = new HttpEntity<>(newUser, headers);
        ResponseEntity<String> postResponse = restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                postRequest,
                String.class
        );
        code.append(postResponse.getBody());
        System.out.println("POST ответ: " + postResponse.getBody());

        User updatedUser = new User(3L, "Thomas", "Shelby", (byte) 25);
        HttpEntity<User> putRequest = new HttpEntity<>(updatedUser, headers);
        ResponseEntity<String> putResponse = restTemplate.exchange(
                BASE_URL,
                HttpMethod.PUT,
                putRequest,
                String.class
        );
        code.append(putResponse.getBody());
        System.out.println("PUT ответ: " + putResponse.getBody());

        HttpEntity<Void> deleteRequest = new HttpEntity<>(headers);
        ResponseEntity<String> deleteResponse = restTemplate.exchange(
                BASE_URL + "/3",
                HttpMethod.DELETE,
                deleteRequest,
                String.class
        );
        code.append(deleteResponse.getBody());
        System.out.println("DELETE ответ: " + deleteResponse.getBody());

        String finalCode = code.toString();
        System.out.println("Итоговый код: " + finalCode);
        System.out.println("Длина кода: " + finalCode.length());
    }

    private static String extractSessionId(String setCookieHeader) {
        String[] parts = setCookieHeader.split(";");
        for (String part : parts) {
            if (part.trim().startsWith("JSESSIONID=")) {
                return part.trim().substring("JSESSIONID=".length());
            }
        }
        throw new RuntimeException("JSESSIONID не найден в Set-Cookie: " + setCookieHeader);
    }
}