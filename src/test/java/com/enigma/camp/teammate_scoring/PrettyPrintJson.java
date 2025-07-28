package com.enigma.camp.teammate_scoring;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.MvcResult;

public class PrettyPrintJson {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void printResponse(MvcResult result, String endpoint, int expectedStatus) throws Exception {
        String response = result.getResponse().getContentAsString();
        Object json = objectMapper.readValue(response, Object.class);
        String prettyJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);

        System.out.println("\n=== API Response ===");
        System.out.println("Endpoint: " + endpoint);
        System.out.println("Expected Status: " + expectedStatus);
        System.out.println(prettyJson);
        System.out.println("====================\n");
    }
}
