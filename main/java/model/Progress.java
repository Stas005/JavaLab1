package model;


import exception.InvalidDataException;
import util.ProgressUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;

public class Progress implements Comparable<Progress> {
    private static final Logger logger = Logger.getLogger(Progress.class.getName());
    private Date date;
    private double weight;
    private double bmi;
    private Client client;
    
    public Progress() {
    }
    
    public Progress(Date date, double weight, double bmi, Client client) throws InvalidDataException {
        logger.info("Attempting to create Progress with date=" + date + ", weight=" + weight + ", bmi=" + bmi + ", client=" + (client != null ? client.getFullName() : "null"));
        Map<String, String> errors = new HashMap<>();
        
        if (!ProgressUtils.isValidDate(date)) {
            errors.put("date", "cannot be null");
        }
        if (!ProgressUtils.isValidWeight(weight)) {
            errors.put("weight", "must be >= 30.0 and <= 300.0");
        }
        if (!ProgressUtils.isValidBmi(bmi)) {
            errors.put("bmi", "must be >= 10.0 and <= 50.0");
        }
        if (client == null) {
            errors.put("client", "cannot be null");
        }
        
        if (!errors.isEmpty()) {
            logger.warning("Validation failed for Progress: " + errors);
            throw new InvalidDataException("Validation failed", errors);
        }
        
        this.date = date;
        this.weight = weight;
        this.bmi = bmi;
        this.client = client;
        logger.info("Successfully created Progress for client: " + client.getFullName());
    }
    
    public Date getDate() {
        return date;
    }
    
    public void setDate(Date date) throws InvalidDataException {
        logger.info("Attempting to set date=" + date + " for Progress");
        if (!ProgressUtils.isValidDate(date)) {
            String error = "cannot be null";
            logger.warning("Validation failed for date: " + error);
            throw new InvalidDataException("date: " + error, "date", date != null ? date.toString() : null);
        }
        this.date = date;
        logger.info("Successfully set date for Progress");
    }
    
    public double getWeight() {
        return weight;
    }
    
    public void setWeight(double weight) throws InvalidDataException {
        logger.info("Attempting to set weight=" + weight + " for Progress");
        if (!ProgressUtils.isValidWeight(weight)) {
            String error = "must be >= 30.0 and <= 300.0";
            logger.warning("Validation failed for weight: " + error);
            throw new InvalidDataException("weight: " + error, "weight", String.valueOf(weight));
        }
        this.weight = weight;
        logger.info("Successfully set weight for Progress");
    }
    
    public double getBmi() {
        return bmi;
    }
    
    public void setBmi(double bmi) throws InvalidDataException {
        logger.info("Attempting to set bmi=" + bmi + " for Progress");
        if (!ProgressUtils.isValidBmi(bmi)) {
            String error = "must be >= 10.0 and <= 50.0";
            logger.warning("Validation failed for bmi: " + error);
            throw new InvalidDataException("bmi: " + error, "bmi", String.valueOf(bmi));
        }
        this.bmi = bmi;
        logger.info("Successfully set bmi for Progress");
    }
    
    public Client getClient() {
        return client;
    }
    
    public void setClient(Client client) throws InvalidDataException {
        logger.info("Attempting to set client for Progress");
        if (client == null) {
            String error = "cannot be null";
            logger.warning("Validation failed for client: " + error);
            throw new InvalidDataException("client: " + error, "client", null);
        }
        this.client = client;
        logger.info("Successfully set client for Progress");
    }
    
    public static Progress createProgress(Date date, double weight, double bmi, Client client) {
        if(ProgressUtils.isValidDate(date) && ProgressUtils.isValidWeight(weight) && ProgressUtils.isValidBmi(bmi)) {
            try {
                return new Progress(date, weight, bmi, client);
            } catch (InvalidDataException e) {
                return null;
            }
        }
        return null;
    }
    
    @Override
    public int compareTo(Progress other) {
        if (other == null) {
            return 1;
        }

        int dateComparison = compareDates(this.date, other.date);
        if (dateComparison != 0) {
            return dateComparison;
        }

        return Double.compare(this.bmi, other.bmi);
    }
    
    @Override
    public String toString() {
        return "Progress{" +
                "date=" + date +
                ", weight=" + weight +
                ", bmi=" + bmi +
                ", client=" + (client != null ? client.getFullName() : "No Client") +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Progress progress = (Progress) o;

        if (Double.compare(progress.weight, weight) != 0) return false;
        if (Double.compare(progress.bmi, bmi) != 0) return false;
        if (date != null ? !date.equals(progress.date) : progress.date != null) return false;
        return client != null ? client.equals(progress.client) : progress.client == null;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(date, weight, bmi, client);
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
}
