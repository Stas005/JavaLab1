package servlet;

import exception.InvalidDataException;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Progress;
import repositories.ProgressRepository;
import service.RepositoryFileService;

import java.io.IOException;
import java.util.List;

public class ProgressServlet extends BaseJsonServlet {
    private static final String FILE_PATH = "data/repositories_progress.json";
    private RepositoryFileService<Progress> fileService;
    
    private RepositoryFileService<Progress> getFileService(HttpServletRequest request) {
        if (fileService == null) {
            ServletContext context = request.getServletContext();
            ProgressRepository repository = (ProgressRepository) context.getAttribute("progressRepository");
            if (repository == null) {
                repository = new ProgressRepository();
            }
            fileService = new RepositoryFileService<>(
                    repository,
                    FILE_PATH,
                    Progress.class,
                    progress -> {
                        if (progress == null || progress.getDate() == null || progress.getClient() == null) {
                            return null;
                        }
                        return progress.getClient().getEmail() + "@" + progress.getDate().getTime();
                    }
            );
        }
        return fileService;
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Progress> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                List<Progress> progressList = service.getAll();
                writeJson(response, progressList, HttpServletResponse.SC_OK);
            } else {
                Progress progress = service.findByIdentity(pathInfo);
                if (progress == null) {
                    writeError(response, "Progress not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                } else {
                    writeJson(response, progress, HttpServletResponse.SC_OK);
                }
            }
        } catch (Exception e) {
            handleException(response, e, "GET progress");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Progress> service = getFileService(request);
            Progress progress = readJson(request, Progress.class);
            
            service.add(progress);
            writeJson(response, progress, HttpServletResponse.SC_CREATED);
            logger.info("Created new progress entry for client: " + (progress.getClient() != null ? progress.getClient().getEmail() : "unknown"));
        } catch (InvalidDataException e) {
            writeError(response, "Invalid progress data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "POST progress");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Progress> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Progress identity is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            Progress existing = service.findByIdentity(pathInfo);
            if (existing == null) {
                writeError(response, "Progress not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            Progress updated = readJson(request, Progress.class);
            
            service.delete(pathInfo);
            service.add(updated);
            
            writeJson(response, updated, HttpServletResponse.SC_OK);
            logger.info("Updated progress: " + pathInfo);
        } catch (InvalidDataException e) {
            writeError(response, "Invalid progress data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "PUT progress");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Progress> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Progress identity is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            boolean deleted = service.delete(pathInfo);
            if (deleted) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                logger.info("Deleted progress: " + pathInfo);
            } else {
                writeError(response, "Progress not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleException(response, e, "DELETE progress");
        }
    }
}

