package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exception.DataSerializationException;
import exception.InvalidDataException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class BaseJsonServlet extends HttpServlet {
    protected static final Logger logger = Logger.getLogger(BaseJsonServlet.class.getName());
    protected ObjectMapper objectMapper;
    
    @Override
    public void init() {
        objectMapper = new ObjectMapper();
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.enable(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT);
        logger.info(getClass().getSimpleName() + " initialized");
    }
    
    protected <T> T readJson(HttpServletRequest request, Class<T> clazz) throws IOException {
        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
        }
        
        String jsonString = json.toString();
        if (jsonString.isEmpty()) {
            throw new IOException("Request body is empty");
        }
        
        try {
            return objectMapper.readValue(jsonString, clazz);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            logger.log(Level.WARNING, "Failed to parse JSON: " + jsonString, e);
            throw new IOException("Invalid JSON format", e);
        }
    }
    
    protected void writeJson(HttpServletResponse response, Object object, int statusCode) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(statusCode);
        
        try {
            String json = objectMapper.writeValueAsString(object);
            response.getWriter().write(json);
            
            int itemCount = object instanceof java.util.Collection ? ((java.util.Collection<?>) object).size() : 1;
            logger.info("HTTP " + statusCode + " - Returned " + itemCount + " item(s)");
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            logger.log(Level.SEVERE, "Failed to serialize object to JSON", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writeError(response, "Failed to serialize response", HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    protected void writeError(HttpServletResponse response, String message, int statusCode) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(statusCode);
        
        ErrorResponse error = new ErrorResponse(message, statusCode);
        String json = objectMapper.writeValueAsString(error);
        response.getWriter().write(json);
        
        logger.warning("HTTP " + statusCode + " - Error: " + message);
    }
    
    protected void handleException(HttpServletResponse response, Exception e, String operation) throws IOException {
        logger.log(Level.SEVERE, "Error during " + operation, e);
        
        if (e instanceof InvalidDataException) {
            writeError(response, "Invalid data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } else if (e instanceof DataSerializationException) {
            writeError(response, "Serialization error: " + e.getMessage(), HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } else if (e instanceof IOException) {
            writeError(response, "IO error: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } else {
            writeError(response, "Internal server error: " + e.getMessage(), HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    protected String extractPathInfo(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            return null;
        }
        return pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
    }
    
    protected void logRequest(HttpServletRequest request) {
        logger.info("HTTP " + request.getMethod() + " " + request.getRequestURI() + 
                   (request.getQueryString() != null ? "?" + request.getQueryString() : ""));
    }
    
    public static class ErrorResponse {
        private String message;
        private int status;
        
        public ErrorResponse(String message, int status) {
            this.message = message;
            this.status = status;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
        
        public int getStatus() {
            return status;
        }
        
        public void setStatus(int status) {
            this.status = status;
        }
    }
}

