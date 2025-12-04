package client;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class RestApiClient {
    private static final String BASE_URL = "http://localhost:8080/JavaLab1/api";
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    public static void main(String[] args) {
        
        try {
            System.out.println("========== EXERCISES API ==========");
            
            System.out.println("\n1. GET /api/exercises - Get all exercises");
            String exercises = sendGetRequest("/exercises");
            System.out.println("Response: " + exercises);
            
            System.out.println("\n2. GET /api/exercises/Push-ups - Get exercise by name");
            String exercise = sendGetRequest("/exercises/Push-ups");
            System.out.println("Response: " + exercise);
            
            System.out.println("\n3. POST /api/exercises - Create new exercise");
            String newExerciseJson = "{\"name\":\"Test Exercise\",\"reps\":15,\"sets\":4}";
            String createdExercise = sendPostRequest("/exercises", newExerciseJson);
            System.out.println("Response: " + createdExercise);
            
            System.out.println("\n4. PUT /api/exercises/Test Exercise - Update exercise");
            String updatedExerciseJson = "{\"name\":\"Test Exercise Updated\",\"reps\":20,\"sets\":5}";
            String updatedExercise = sendPutRequest("/exercises/Test Exercise", updatedExerciseJson);
            System.out.println("Response: " + updatedExercise);
            
            System.out.println("\n5. DELETE /api/exercises/Test Exercise Updated - Delete exercise");
            String deleteResult = sendDeleteRequest("/exercises/Test Exercise Updated");
            System.out.println("Response: " + deleteResult);
            
            System.out.println("\n\n========== USERS API ==========");
            
            System.out.println("\n6. GET /api/users - Get all users");
            String users = sendGetRequest("/users");
            System.out.println("Response: " + users);
            
            System.out.println("\n7. GET /api/users/jane.johnson@university.edu - Get user by email");
            String user = sendGetRequest("/users/jane.johnson@university.edu");
            System.out.println("Response: " + user);
            
            System.out.println("\n8. POST /api/users - Create new user");
            String newUserJson = "{\"firstName\":\"Test\",\"lastName\":\"User\",\"email\":\"test.user@example.com\"}";
            String createdUser = sendPostRequest("/users", newUserJson);
            System.out.println("Response: " + createdUser);
            
            System.out.println("\n\n========== COACHES API ==========");
            
            System.out.println("\n9. GET /api/coaches - Get all coaches");
            String coaches = sendGetRequest("/coaches");
            System.out.println("Response: " + coaches);
            
            if (coaches.contains("@")) {
                System.out.println("\n10. GET /api/coaches/{email} - Get coach by email");
                String coachEmail = extractFirstEmail(coaches);
                if (coachEmail != null) {
                    String coach = sendGetRequest("/coaches/" + coachEmail);
                    System.out.println("Response: " + coach);
                }
            }
            
            System.out.println("\n\n========== CLIENTS API ==========");
            
            System.out.println("\n11. GET /api/clients - Get all clients");
            String clients = sendGetRequest("/clients");
            System.out.println("Response: " + clients);
            
            System.out.println("\n\n========== WORKOUTS API ==========");
            
            System.out.println("\n12. GET /api/workouts - Get all workouts");
            String workouts = sendGetRequest("/workouts");
            System.out.println("Response: " + workouts);
            
            if (workouts.contains("title")) {
                System.out.println("\n13. GET /api/workouts/{title} - Get workout by title");
                String workoutTitle = extractFirstTitle(workouts);
                if (workoutTitle != null) {
                    String workout = sendGetRequest("/workouts/" + workoutTitle);
                    System.out.println("Response: " + workout);
                }
            }
            
            System.out.println("\n14. POST /api/workouts - Create new workout");
            String newWorkoutJson = "{\"title\":\"Test Workout\",\"durationMinutes\":30,\"intensity\":\"MODERATE\",\"exercises\":[]}";
            String createdWorkout = sendPostRequest("/workouts", newWorkoutJson);
            System.out.println("Response: " + createdWorkout);
            
            System.out.println("\n\n========== PLANS API ==========");
            
            System.out.println("\n15. GET /api/plans - Get all plans");
            String plans = sendGetRequest("/plans");
            System.out.println("Response: " + plans);
            
            System.out.println("\n\n========== PROGRESS API ==========");
            
            System.out.println("\n16. GET /api/progress - Get all progress entries");
            String progress = sendGetRequest("/progress");
            System.out.println("Response: " + progress);
            
            System.out.println("\n\n========== ERROR HANDLING DEMO ==========");
            
            System.out.println("\n17. GET /api/exercises/NonExistentExercise - Get non-existent exercise (404)");
            String notFound = sendGetRequest("/exercises/NonExistentExercise");
            System.out.println("Response: " + notFound);
            
            System.out.println("\n=== Demo completed successfully! ===");
            
        } catch (Exception e) {
            System.err.println("\nError: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static String extractFirstEmail(String json) {
        int emailStart = json.indexOf("\"email\"");
        if (emailStart != -1) {
            int colonIndex = json.indexOf(":", emailStart);
            int quoteStart = json.indexOf("\"", colonIndex) + 1;
            int quoteEnd = json.indexOf("\"", quoteStart);
            if (quoteEnd > quoteStart) {
                return json.substring(quoteStart, quoteEnd);
            }
        }
        return null;
    }
    
    private static String extractFirstTitle(String json) {
        int titleStart = json.indexOf("\"title\"");
        if (titleStart != -1) {
            int colonIndex = json.indexOf(":", titleStart);
            int quoteStart = json.indexOf("\"", colonIndex) + 1;
            int quoteEnd = json.indexOf("\"", quoteStart);
            if (quoteEnd > quoteStart) {
                return json.substring(quoteStart, quoteEnd);
            }
        }
        return null;
    }
    
    private static String sendGetRequest(String endpoint) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        
        int responseCode = conn.getResponseCode();
        System.out.println("HTTP Status: " + responseCode);
        
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();
            return response.toString();
        } else {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
            StringBuilder errorResponse = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                errorResponse.append(line);
            }
            in.close();
            return "Error: " + errorResponse.toString();
        }
    }
    
    public static String sendPostRequest(String endpoint, String jsonBody) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
        
        int responseCode = conn.getResponseCode();
        System.out.println("HTTP Status: " + responseCode);
        
        if (responseCode == HttpURLConnection.HTTP_CREATED || responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();
            return response.toString();
        } else {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
            StringBuilder errorResponse = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                errorResponse.append(line);
            }
            in.close();
            return "Error: " + errorResponse.toString();
        }
    }
    
    public static String sendPutRequest(String endpoint, String jsonBody) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("PUT");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
        
        int responseCode = conn.getResponseCode();
        System.out.println("HTTP Status: " + responseCode);
        
        if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();
            return response.toString();
        } else {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
            StringBuilder errorResponse = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                errorResponse.append(line);
            }
            in.close();
            return "Error: " + errorResponse.toString();
        }
    }
    
    public static String sendDeleteRequest(String endpoint) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("DELETE");
        conn.setRequestProperty("Accept", "application/json");
        
        int responseCode = conn.getResponseCode();
        System.out.println("HTTP Status: " + responseCode);
        
        if (responseCode == HttpURLConnection.HTTP_NO_CONTENT || responseCode == HttpURLConnection.HTTP_OK) {
            return "Successfully deleted (204 No Content)";
        } else {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
            StringBuilder errorResponse = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                errorResponse.append(line);
            }
            in.close();
            return "Error: " + errorResponse.toString();
        }
    }
}

