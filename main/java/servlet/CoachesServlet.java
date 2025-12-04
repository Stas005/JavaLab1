package servlet;

import exception.InvalidDataException;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Coach;
import repositories.CoachRepository;
import service.RepositoryFileService;

import java.io.IOException;
import java.util.List;

public class CoachesServlet extends BaseJsonServlet {
    private static final String FILE_PATH = "data/repositories_coaches.json";
    private RepositoryFileService<Coach> fileService;
    
    private RepositoryFileService<Coach> getFileService(HttpServletRequest request) {
        if (fileService == null) {
            ServletContext context = request.getServletContext();
            CoachRepository repository = (CoachRepository) context.getAttribute("coachRepository");
            if (repository == null) {
                repository = new CoachRepository();
            }
            fileService = new RepositoryFileService<>(
                    repository,
                    FILE_PATH,
                    Coach.class,
                    Coach::getEmail
            );
        }
        return fileService;
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Coach> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                List<Coach> coaches = service.getAll();
                writeJson(response, coaches, HttpServletResponse.SC_OK);
            } else {
                Coach coach = service.findByIdentity(pathInfo);
                if (coach == null) {
                    writeError(response, "Coach not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                } else {
                    writeJson(response, coach, HttpServletResponse.SC_OK);
                }
            }
        } catch (Exception e) {
            handleException(response, e, "GET coach");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Coach> service = getFileService(request);
            Coach coach = readJson(request, Coach.class);
            
            service.add(coach);
            writeJson(response, coach, HttpServletResponse.SC_CREATED);
            logger.info("Created new coach: " + coach.getEmail());
        } catch (InvalidDataException e) {
            writeError(response, "Invalid coach data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "POST coach");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Coach> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Coach identity (email) is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            Coach existing = service.findByIdentity(pathInfo);
            if (existing == null) {
                writeError(response, "Coach not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            Coach updated = readJson(request, Coach.class);
            
            service.delete(pathInfo);
            service.add(updated);
            
            writeJson(response, updated, HttpServletResponse.SC_OK);
            logger.info("Updated coach: " + pathInfo + " -> " + updated.getEmail());
        } catch (InvalidDataException e) {
            writeError(response, "Invalid coach data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "PUT coach");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Coach> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Coach identity (email) is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            boolean deleted = service.delete(pathInfo);
            if (deleted) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                logger.info("Deleted coach: " + pathInfo);
            } else {
                writeError(response, "Coach not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleException(response, e, "DELETE coach");
        }
    }
}

