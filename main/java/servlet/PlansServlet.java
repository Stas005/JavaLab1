package servlet;

import exception.InvalidDataException;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Plan;
import repositories.PlanRepository;
import service.RepositoryFileService;

import java.io.IOException;
import java.util.List;

public class PlansServlet extends BaseJsonServlet {
    private static final String FILE_PATH = "data/repositories_plans.json";
    private RepositoryFileService<Plan> fileService;
    
    private RepositoryFileService<Plan> getFileService(HttpServletRequest request) {
        if (fileService == null) {
            ServletContext context = request.getServletContext();
            PlanRepository repository = (PlanRepository) context.getAttribute("planRepository");
            if (repository == null) {
                repository = new PlanRepository();
            }
            fileService = new RepositoryFileService<>(
                    repository,
                    FILE_PATH,
                    Plan.class,
                    plan -> {
                        if (plan == null || plan.getStartDate() == null || plan.getClient() == null) {
                            return null;
                        }
                        return plan.getClient().getEmail() + "@" + plan.getStartDate().getTime();
                    }
            );
        }
        return fileService;
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Plan> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                List<Plan> plans = service.getAll();
                writeJson(response, plans, HttpServletResponse.SC_OK);
            } else {
                Plan plan = service.findByIdentity(pathInfo);
                if (plan == null) {
                    writeError(response, "Plan not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                } else {
                    writeJson(response, plan, HttpServletResponse.SC_OK);
                }
            }
        } catch (Exception e) {
            handleException(response, e, "GET plan");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Plan> service = getFileService(request);
            Plan plan = readJson(request, Plan.class);
            
            service.add(plan);
            writeJson(response, plan, HttpServletResponse.SC_CREATED);
            logger.info("Created new plan for client: " + (plan.getClient() != null ? plan.getClient().getEmail() : "unknown"));
        } catch (InvalidDataException e) {
            writeError(response, "Invalid plan data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "POST plan");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Plan> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Plan identity is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            Plan existing = service.findByIdentity(pathInfo);
            if (existing == null) {
                writeError(response, "Plan not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            Plan updated = readJson(request, Plan.class);
            
            service.delete(pathInfo);
            service.add(updated);
            
            writeJson(response, updated, HttpServletResponse.SC_OK);
            logger.info("Updated plan: " + pathInfo);
        } catch (InvalidDataException e) {
            writeError(response, "Invalid plan data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "PUT plan");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Plan> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Plan identity is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            boolean deleted = service.delete(pathInfo);
            if (deleted) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                logger.info("Deleted plan: " + pathInfo);
            } else {
                writeError(response, "Plan not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleException(response, e, "DELETE plan");
        }
    }
}

