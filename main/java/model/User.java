package model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import exception.InvalidDataException;
import util.UserUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;

@JsonIgnoreProperties(value = {"fullName"}, ignoreUnknown = true)
public class User implements Comparable<User> {
    private static final Logger logger = Logger.getLogger(User.class.getName());
    protected String firstName;
    protected String lastName;
    protected String email;

    public User() {
    }

    public User(String firstName, String lastName, String email) throws InvalidDataException {
        logger.info("Attempting to create User with firstName='" + firstName + "', lastName='" + lastName + "', email='" + email + "'");
        Map<String, String> errors = new HashMap<>();
        
        if (!UserUtils.isValidName(firstName)) {
            errors.put("firstName", "cannot be empty or invalid (must be 2-50 characters)");
        }
        if (!UserUtils.isValidName(lastName)) {
            errors.put("lastName", "cannot be empty or invalid (must be 2-50 characters)");
        }
        if (email != null) {
            String formattedEmail = UserUtils.formatEmail(email);
            if (!UserUtils.isValidEmail(formattedEmail)) {
                errors.put("email", "must be a valid email address");
            }
        } else {
            errors.put("email", "cannot be null");
        }
        
        if (!errors.isEmpty()) {
            logger.warning("Validation failed for User: " + errors);
            throw new InvalidDataException("Validation failed", errors);
        }
        
        this.firstName = UserUtils.capitalizeText(firstName);
        this.lastName = UserUtils.capitalizeText(lastName);
        this.email = UserUtils.formatEmail(email);
        logger.info("Successfully created User: " + this.email);
    }

    @JsonIgnore
    public String getFullName() {
        return UserUtils.formarName(firstName, lastName);
    }

    public  String getFirstName() {
        return firstName;
    }

    public  void setFirstName(String firstName) throws InvalidDataException {
        logger.info("Attempting to set firstName='" + firstName + "' for User");
        if (!UserUtils.isValidName(firstName)) {
            String error = "cannot be empty or invalid (must be 2-50 characters)";
            logger.warning("Validation failed for firstName: " + error);
            throw new InvalidDataException("firstName: " + error, "firstName", firstName);
        }
        this.firstName = UserUtils.capitalizeText(firstName);
        logger.info("Successfully set firstName for User");
    }

    public  String getLastName() {
        return lastName;
    }

    public  void setLastName(String lastName) throws InvalidDataException {
        logger.info("Attempting to set lastName='" + lastName + "' for User");
        if (!UserUtils.isValidName(lastName)) {
            String error = "cannot be empty or invalid (must be 2-50 characters)";
            logger.warning("Validation failed for lastName: " + error);
            throw new InvalidDataException("lastName: " + error, "lastName", lastName);
        }
        this.lastName = UserUtils.capitalizeText(lastName);
        logger.info("Successfully set lastName for User");
    }

    public  String getEmail() {
        return email;
    }

    public  void setEmail(String email) throws InvalidDataException {
        logger.info("Attempting to set email='" + email + "' for User");
        if (email == null) {
            String error = "cannot be null";
            logger.warning("Validation failed for email: " + error);
            throw new InvalidDataException("email: " + error, "email", null);
        }
        String formattedEmail = UserUtils.formatEmail(email);
        if (!UserUtils.isValidEmail(formattedEmail)) {
            String error = "must be a valid email address";
            logger.warning("Validation failed for email: " + error);
            throw new InvalidDataException("email: " + error, "email", email);
        }
        this.email = formattedEmail;
        logger.info("Successfully set email for User");
    }

    public  static User createUser(String firstName, String lastName) {
        if (UserUtils.isValidName(firstName) && UserUtils.isValidName(lastName)) {
            String email = UserUtils.generateEmailFromNames(firstName, lastName);
            try {
                return new User(firstName, lastName, email);
            } catch (InvalidDataException e) {
                return null;
            }
        }
        return null;
    }
    @Override
    public int compareTo(User other) {
        if (other == null) {
            return 1;
        }
        String currentEmail = getEmail();
        String otherEmail = other.getEmail();
        if (currentEmail == null && otherEmail == null) {
            return 0;
        }
        if (currentEmail == null) {
            return -1;
        }
        if (otherEmail == null) {
            return 1;
        }
        return currentEmail.compareToIgnoreCase(otherEmail);
    }

    @Override
    public  String toString() {
        return "User{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
    
    @Override
    public  boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        User user = (User) obj;

        return Objects.equals(firstName, user.firstName) &&
                Objects.equals(lastName, user.lastName) &&
                Objects.equals(email, user.email);
    }
    
    @Override
    public  int hashCode() {
        return Objects.hash(firstName, lastName, email);
    }
}
