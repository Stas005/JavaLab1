package model;


import exception.InvalidDataException;
import util.CoachUtils;
import util.UserUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;

public class Coach extends User {
    private static final Logger logger = Logger.getLogger(Coach.class.getName());
    private int experienceYears;
    
    public Coach() {
        super();
    }
    
    public Coach(String firstName, String lastName, String email, int experienceYears) throws InvalidDataException {
        super(firstName, lastName, email);
        logger.info("Attempting to create Coach with experienceYears=" + experienceYears);
        Map<String, String> errors = new HashMap<>();
        
        if (!CoachUtils.isValidExperienceYears(experienceYears)) {
            errors.put("experienceYears", "must be >= 0 and <= 50");
        }
        
        if (!errors.isEmpty()) {
            logger.warning("Validation failed for Coach: " + errors);
            throw new InvalidDataException("Validation failed", errors);
        }
        
        this.experienceYears = experienceYears;
        logger.info("Successfully created Coach: " + email);
    }
    
    public int getExperienceYears() {
        return experienceYears;
    }
    
    public void setExperienceYears(int experienceYears) throws InvalidDataException {
        logger.info("Attempting to set experienceYears=" + experienceYears + " for Coach");
        if (!CoachUtils.isValidExperienceYears(experienceYears)) {
            String error = "must be >= 0 and <= 50";
            logger.warning("Validation failed for experienceYears: " + error);
            throw new InvalidDataException("experienceYears: " + error, "experienceYears", String.valueOf(experienceYears));
        }
        this.experienceYears = experienceYears;
        logger.info("Successfully set experienceYears for Coach");
    }

    public static Coach createCoach(String firstName, String lastName, int experienceYears) {
        if (CoachUtils.isValidExperienceYears(experienceYears) && UserUtils.isValidName(firstName) && UserUtils.isValidName(lastName)) {
            String email = UserUtils.generateEmailFromNames(firstName, lastName);
            try {
                return new Coach(firstName, lastName, email, experienceYears);
            } catch (InvalidDataException e) {
                return null;
            }
        }
        return null;
    }
    
    @Override
    public String toString() {
        return "Coach{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", experienceYears=" + experienceYears +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Coach coach = (Coach) o;
        return experienceYears == coach.experienceYears;
    }
    
    @Override
    public int hashCode() {
       return Objects.hash(super.hashCode(), experienceYears);
    }
}