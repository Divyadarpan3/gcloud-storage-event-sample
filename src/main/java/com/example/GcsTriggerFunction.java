package com.example;

import com.google.cloud.functions.CloudEventsFunction;
import io.cloudevents.CloudEvent;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class GcsTriggerFunction implements CloudEventsFunction {
  private static final Logger logger = Logger.getLogger(GcsTriggerFunction.class.getName());
  private static final HttpClient httpClient = HttpClient.newHttpClient();
  private static final String HTTPBIN_URL = "https://httpbin.org/post";
  private static final Gson gson = new Gson();

  @Override
  public void accept(CloudEvent event) {
    // The Eventarc trigger sends a CloudEvent
    logger.info("Event ID: " + event.getId());
    logger.info("Event Type: " + event.getType());

    // For a GCS "Finalized" (upload) event, the data is the file metadata
    if (event.getData() != null) {
      String fileData = new String(event.getData().toBytes(), StandardCharsets.UTF_8);
      logger.info("New file uploaded! Metadata: " + fileData);
      
      try {
        // Parse the GCS event data JSON
        JsonObject eventData = JsonParser.parseString(fileData).getAsJsonObject();
        
        // Extract file details
        JsonObject fileDetails = new JsonObject();
        if (eventData.has("bucket")) {
          fileDetails.addProperty("bucket", eventData.get("bucket").getAsString());
        }
        if (eventData.has("name")) {
          fileDetails.addProperty("name", eventData.get("name").getAsString());
        }
        if (eventData.has("contentType")) {
          fileDetails.addProperty("contentType", eventData.get("contentType").getAsString());
        }
        if (eventData.has("size")) {
          fileDetails.addProperty("size", eventData.get("size").getAsString());
        }
        if (eventData.has("timeCreated")) {
          fileDetails.addProperty("timeCreated", eventData.get("timeCreated").getAsString());
        }
        if (eventData.has("updated")) {
          fileDetails.addProperty("updated", eventData.get("updated").getAsString());
        }
        
        // Add event metadata
        fileDetails.addProperty("eventId", event.getId());
        fileDetails.addProperty("eventType", event.getType());
        
        // Convert to JSON string
        String jsonPayload = gson.toJson(fileDetails);
        logger.info("Sending file details to httpbin: " + jsonPayload);
        
        // Send POST request to httpbin.org/post
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(HTTPBIN_URL))
            .header("Content-Type", "application/json")
            .header("accept", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
            .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        logger.info("Response status: " + response.statusCode());
        logger.info("Response body: " + response.body());
        
      } catch (Exception e) {
        logger.severe("Error sending file details: " + e.getMessage());
        e.printStackTrace();
      }
    }
  }
}