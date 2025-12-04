package listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import repositories.*;
import service.RepositoryDataLoader;

import java.util.logging.Logger;

public class RepositoryInitializationListener implements ServletContextListener {
    private static final Logger logger = Logger.getLogger(RepositoryInitializationListener.class.getName());
    
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("Initializing repositories on application startup");
        
        ServletContext context = sce.getServletContext();
        
        UserRepository userRepository = new UserRepository();
        CoachRepository coachRepository = new CoachRepository();
        ClientRepository clientRepository = new ClientRepository();
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        WorkoutRepository workoutRepository = new WorkoutRepository();
        PlanRepository planRepository = new PlanRepository();
        ProgressRepository progressRepository = new ProgressRepository();
        
        context.setAttribute("userRepository", userRepository);
        context.setAttribute("coachRepository", coachRepository);
        context.setAttribute("clientRepository", clientRepository);
        context.setAttribute("exerciseRepository", exerciseRepository);
        context.setAttribute("workoutRepository", workoutRepository);
        context.setAttribute("planRepository", planRepository);
        context.setAttribute("progressRepository", progressRepository);
        
        RepositoryDataLoader loader = new RepositoryDataLoader();
        loader.loadAllFromJsonWithParallelStream(
                userRepository,
                coachRepository,
                clientRepository,
                exerciseRepository,
                workoutRepository,
                planRepository,
                progressRepository
        );
        
        logger.info("Repositories initialized and data loaded successfully");
    }
    
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Application context destroyed");
    }
}

