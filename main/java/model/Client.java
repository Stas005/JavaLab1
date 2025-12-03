package model;

import exception.InvalidDataException;
import util.ClientUtils;
import util.UserUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;

public class Client extends User {
    private static final Logger logger = Logger.getLogger(Client.class.getName());
    private Level level;
    private Coach coach;
    
    public Client() {
        super();
    }
    
    public Client(String firstName, String lastName, String email, Level level, Coach coach) throws InvalidDataException {
        super(firstName, lastName, email);
        logger.info("Attempting to create Client with level='" + level + "', coach=" + (coach != null ? coach.getFullName() : "null"));
        Map<String, String> errors = new HashMap<>();
        
        if (level == null) {
            errors.put("level", "cannot be null");
        }
        
        if (!errors.isEmpty()) {
            logger.warning("Validation failed for Client: " + errors);
            throw new InvalidDataException("Validation failed", errors);
        }
        
        this.level = level;
        this.coach = coach;
        logger.info("Successfully created Client: " + email);
    }
    
    public Level getLevel() {
        return level;
    }
    
    public void setLevel(Level level) throws InvalidDataException {
        logger.info("Attempting to set level='" + level + "' for Client");
        if (level == null) {
            String error = "cannot be null";
            logger.warning("Validation failed for level: " + error);
            throw new InvalidDataException("level: " + error, "level", null);
        }
        this.level = level;
        logger.info("Successfully set level for Client");
    }
    
    public Coach getCoach() {
        return coach;
    }
    
    public void setCoach(Coach coach) {
        logger.info("Attempting to set coach for Client");
        this.coach = coach;
        logger.info("Successfully set coach for Client");
    }
    
    public static Client createClient(String firstName, String lastName, Level level, Coach coach) {
        if (level != null && UserUtils.isValidName(firstName) && UserUtils.isValidName(lastName)) {
            String email = UserUtils.generateEmailFromNames(firstName, lastName);
            try {
                return new Client(firstName, lastName, email, level, coach);
            } catch (InvalidDataException e) {
                return null;
            }
        }
        return null;
    }

    public static Client createClient(String firstName, String lastName, String levelString, Coach coach) {
        Level parsed = ClientUtils.parseLevel(levelString);
        if (parsed != null && UserUtils.isValidName(firstName) && UserUtils.isValidName(lastName)) {
            String email = UserUtils.generateEmailFromNames(firstName, lastName);
            try {
                return new Client(firstName, lastName, email, parsed, coach);
            } catch (InvalidDataException e) {
                return null;
            }
        }
        return null;
    }

    @Override 
    public String toString() {
        return "Client{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", level='" + level + '\'' +
                ", coach=" + (coach != null ? coach.getFullName() : "No Coach") +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Client client = (Client) o;
        return Objects.equals(level, client.level) &&
                Objects.equals(coach, client.coach);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), level, coach);
    }
}
