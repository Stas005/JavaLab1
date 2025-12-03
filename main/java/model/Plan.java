package model;


import exception.InvalidDataException;
import util.PlanUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;

public class Plan implements Comparable<Plan> {
    private static final Logger logger = Logger.getLogger(Plan.class.getName());
    private Date startDate;
    private Client client;
    private List<Workout> workouts;
    
    public Plan() {
        this.workouts = new ArrayList<Workout>();
    }
    
    public Plan(List<Workout> workouts, Date startDate, Client client) throws InvalidDataException {
        logger.info("Attempting to create Plan with startDate=" + startDate + ", client=" + (client != null ? client.getFullName() : "null"));
        Map<String, String> errors = new HashMap<>();
        
        if (!PlanUtils.isValidStartDate(startDate)) {
            errors.put("startDate", "cannot be null and must be in the future");
        }
        if (client == null) {
            errors.put("client", "cannot be null");
        }
        if (workouts == null) {
            errors.put("workouts", "cannot be null");
        }
        
        if (!errors.isEmpty()) {
            logger.warning("Validation failed for Plan: " + errors);
            throw new InvalidDataException("Validation failed", errors);
        }
        
        this.startDate = startDate;
        this.client = client;
        this.workouts = workouts != null ? new ArrayList<>(workouts) : new ArrayList<>();
        logger.info("Successfully created Plan for client: " + client.getFullName());
    }
    
    public Date getStartDate() {
        return startDate;
    }
    
    public void setStartDate(Date startDate) throws InvalidDataException {
        logger.info("Attempting to set startDate=" + startDate + " for Plan");
        if (!PlanUtils.isValidStartDate(startDate)) {
            String error = "cannot be null and must be in the future";
            logger.warning("Validation failed for startDate: " + error);
            throw new InvalidDataException("startDate: " + error, "startDate", startDate != null ? startDate.toString() : null);
        }
        this.startDate = startDate;
        logger.info("Successfully set startDate for Plan");
    }
    
    public Client getClient() {
        return client;
    }
    
    public void setClient(Client client) throws InvalidDataException {
        logger.info("Attempting to set client for Plan");
        if (client == null) {
            String error = "cannot be null";
            logger.warning("Validation failed for client: " + error);
            throw new InvalidDataException("client: " + error, "client", null);
        }
        this.client = client;
        logger.info("Successfully set client for Plan");
    }
    
    public List<Workout> getWorkouts() {
        return workouts;
    }
    
    public void setWorkouts(List<Workout> workouts) throws InvalidDataException {
        logger.info("Attempting to set workouts for Plan");
        if (workouts == null) {
            String error = "cannot be null";
            logger.warning("Validation failed for workouts: " + error);
            throw new InvalidDataException("workouts: " + error, "workouts", null);
        }
        this.workouts = new ArrayList<>(workouts);
        logger.info("Successfully set workouts for Plan");
    }
    
    public void addWorkout(Workout workout) {
        this.workouts.add(workout);
    }
    
    public void removeWorkout(Workout workout) {
        this.workouts.remove(workout);
    }
    
    public static Plan createPlan(List<Workout> workouts, Date startDate, Client client) {
        if(PlanUtils.isValidStartDate(startDate)) {
            try {
                return new Plan(workouts, startDate, client);
            } catch (InvalidDataException e) {
                return null;
            }
        }
        return null;
    }
    
    @Override
    public int compareTo(Plan other) {
        if (other == null) {
            return 1;
        }

        int dateComparison = compareDates(this.startDate, other.startDate);
        if (dateComparison != 0) {
            return dateComparison;
        }

        String thisClientName = clientFullName(this.client);
        String otherClientName = clientFullName(other.client);
        return compareStringsIgnoreCase(thisClientName, otherClientName);
    }
    
    @Override
    public String toString() {
        return "Plan{" +
                "startDate=" + startDate +
                ", client=" + (client != null ? client.getFullName() : "No Client") +
                ", workouts=" + (workouts != null ? workouts.size() : 0) +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Plan plan = (Plan) o;

        if (startDate != null ? !startDate.equals(plan.startDate) : plan.startDate != null) return false;
        if (client != null ? !client.equals(plan.client) : plan.client != null) return false;
        return workouts != null ? workouts.equals(plan.workouts) : plan.workouts == null;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(startDate, client, workouts);
    }

    private static int compareDates(Date first, Date second) {
        if (first == null && second == null) {
            return 0;
        }
        if (first == null) {
            return -1;
        }
        if (second == null) {
            return 1;
        }
        return first.compareTo(second);
    }

    private static String clientFullName(Client client) {
        return client != null ? client.getFullName() : null;
    }

    private static int compareStringsIgnoreCase(String first, String second) {
        if (first == null && second == null) {
            return 0;
        }
        if (first == null) {
            return -1;
        }
        if (second == null) {
            return 1;
        }
        return first.compareToIgnoreCase(second);
    }
}
