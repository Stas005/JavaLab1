package servlet;

import exception.InvalidDataException;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import repositories.UserRepository;
import service.RepositoryFileService;

import java.io.IOException;
import java.util.List;

public class UsersServlet extends BaseJsonServlet {
    private static final String FILE_PATH = "data/repositories_users.json";
    private RepositoryFileService<User> fileService;
    
    private RepositoryFileService<User> getFileService(HttpServletRequest request) {
        if (fileService == null) {
            ServletContext context = request.getServletContext();
            UserRepository repository = (UserRepository) context.getAttribute("userRepository");
            if (repository == null) {
                repository = new UserRepository();
            }
            fileService = new RepositoryFileService<>(
                    repository,
                    FILE_PATH,
                    User.class,
                    User::getEmail
            );
        }
        return fileService;
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<User> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                List<User> users = service.getAll();
                writeJson(response, users, HttpServletResponse.SC_OK);
            } else {
                User user = service.findByIdentity(pathInfo);
                if (user == null) {
                    writeError(response, "User not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                } else {
                    writeJson(response, user, HttpServletResponse.SC_OK);
                }
            }
        } catch (Exception e) {
            handleException(response, e, "GET user");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<User> service = getFileService(request);
            User user = readJson(request, User.class);
            
            service.add(user);
            writeJson(response, user, HttpServletResponse.SC_CREATED);
            logger.info("Created new user: " + user.getEmail());
        } catch (InvalidDataException e) {
            writeError(response, "Invalid user data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "POST user");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<User> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "User identity (email) is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            User existing = service.findByIdentity(pathInfo);
            if (existing == null) {
                writeError(response, "User not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            User updated = readJson(request, User.class);
            
            service.delete(pathInfo);
            service.add(updated);
            
            writeJson(response, updated, HttpServletResponse.SC_OK);
            logger.info("Updated user: " + pathInfo + " -> " + updated.getEmail());
        } catch (InvalidDataException e) {
            writeError(response, "Invalid user data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "PUT user");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<User> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "User identity (email) is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            boolean deleted = service.delete(pathInfo);
            if (deleted) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                logger.info("Deleted user: " + pathInfo);
            } else {
                writeError(response, "User not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleException(response, e, "DELETE user");
        }
    }
}

