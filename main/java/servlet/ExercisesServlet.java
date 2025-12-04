package servlet;

import exception.InvalidDataException;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Exercise;
import repositories.ExerciseRepository;
import service.RepositoryFileService;

import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class ExercisesServlet extends BaseJsonServlet {
    private static final Logger logger = Logger.getLogger(ExercisesServlet.class.getName());
    private static final String FILE_PATH = "data/repositories_exercises.json";
    private RepositoryFileService<Exercise> fileService;
    
    @Override
    public void init() {
        super.init();
        logger.info("ExercisesServlet init() called - demonstrating servlet lifecycle");
    }
    
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws IOException, jakarta.servlet.ServletException {
        logger.info("ExercisesServlet service() called - demonstrating servlet lifecycle");
        super.service(request, response);
    }
    
    @Override
    public void destroy() {
        logger.info("ExercisesServlet destroy() called - demonstrating servlet lifecycle");
        super.destroy();
    }
    
    private RepositoryFileService<Exercise> getFileService(HttpServletRequest request) {
        if (fileService == null) {
            ServletContext context = request.getServletContext();
            ExerciseRepository repository = (ExerciseRepository) context.getAttribute("exerciseRepository");
            if (repository == null) {
                logger.warning("ExerciseRepository not found in servlet context");
                repository = new ExerciseRepository();
            }
            fileService = new RepositoryFileService<>(
                    repository,
                    FILE_PATH,
                    Exercise.class,
                    Exercise::name
            );
        }
        return fileService;
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Exercise> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                List<Exercise> exercises = service.getAll();
                writeJson(response, exercises, HttpServletResponse.SC_OK);
            } else {
                Exercise exercise = service.findByIdentity(pathInfo);
                if (exercise == null) {
                    writeError(response, "Exercise not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                } else {
                    writeJson(response, exercise, HttpServletResponse.SC_OK);
                }
            }
        } catch (Exception e) {
            handleException(response, e, "GET exercise");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Exercise> service = getFileService(request);
            Exercise exercise = readJson(request, Exercise.class);
            
            service.add(exercise);
            writeJson(response, exercise, HttpServletResponse.SC_CREATED);
            logger.info("Created new exercise: " + exercise.name());
        } catch (InvalidDataException e) {
            writeError(response, "Invalid exercise data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "POST exercise");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Exercise> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Exercise identity (name) is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            Exercise existing = service.findByIdentity(pathInfo);
            if (existing == null) {
                writeError(response, "Exercise not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            Exercise updated = readJson(request, Exercise.class);
            
            service.delete(pathInfo);
            service.add(updated);
            
            writeJson(response, updated, HttpServletResponse.SC_OK);
            logger.info("Updated exercise: " + pathInfo + " -> " + updated.name());
        } catch (InvalidDataException e) {
            writeError(response, "Invalid exercise data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "PUT exercise");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Exercise> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Exercise identity (name) is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            boolean deleted = service.delete(pathInfo);
            if (deleted) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                logger.info("Deleted exercise: " + pathInfo);
            } else {
                writeError(response, "Exercise not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleException(response, e, "DELETE exercise");
        }
    }
}

