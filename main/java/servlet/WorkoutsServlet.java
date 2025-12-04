package servlet;

import exception.InvalidDataException;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Workout;
import repositories.WorkoutRepository;
import service.RepositoryFileService;

import java.io.IOException;
import java.util.List;

public class WorkoutsServlet extends BaseJsonServlet {
    private static final String FILE_PATH = "data/repositories_workouts.json";
    private RepositoryFileService<Workout> fileService;
    
    private RepositoryFileService<Workout> getFileService(HttpServletRequest request) {
        if (fileService == null) {
            ServletContext context = request.getServletContext();
            WorkoutRepository repository = (WorkoutRepository) context.getAttribute("workoutRepository");
            if (repository == null) {
                repository = new WorkoutRepository();
            }
            fileService = new RepositoryFileService<>(
                    repository,
                    FILE_PATH,
                    Workout.class,
                    Workout::title
            );
        }
        return fileService;
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Workout> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                List<Workout> workouts = service.getAll();
                writeJson(response, workouts, HttpServletResponse.SC_OK);
            } else {
                Workout workout = service.findByIdentity(pathInfo);
                if (workout == null) {
                    writeError(response, "Workout not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                } else {
                    writeJson(response, workout, HttpServletResponse.SC_OK);
                }
            }
        } catch (Exception e) {
            handleException(response, e, "GET workout");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Workout> service = getFileService(request);
            Workout workout = readJson(request, Workout.class);
            
            service.add(workout);
            writeJson(response, workout, HttpServletResponse.SC_CREATED);
            logger.info("Created new workout: " + workout.title());
        } catch (InvalidDataException e) {
            writeError(response, "Invalid workout data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "POST workout");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Workout> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Workout identity (title) is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            Workout existing = service.findByIdentity(pathInfo);
            if (existing == null) {
                writeError(response, "Workout not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            Workout updated = readJson(request, Workout.class);
            
            service.delete(pathInfo);
            service.add(updated);
            
            writeJson(response, updated, HttpServletResponse.SC_OK);
            logger.info("Updated workout: " + pathInfo + " -> " + updated.title());
        } catch (InvalidDataException e) {
            writeError(response, "Invalid workout data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "PUT workout");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Workout> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Workout identity (title) is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            boolean deleted = service.delete(pathInfo);
            if (deleted) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                logger.info("Deleted workout: " + pathInfo);
            } else {
                writeError(response, "Workout not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleException(response, e, "DELETE workout");
        }
    }
}

