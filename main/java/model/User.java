package model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import util.UserUtils;

import java.util.Objects;

@JsonIgnoreProperties(value = {"fullName"}, ignoreUnknown = true)
public class User implements Comparable<User> {
    protected String firstName;
    protected String lastName;
    protected String email;

    public User() {
    }

    public User(String firstName, String lastName, String email) {
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
    }

    @JsonIgnore
    public String getFullName() {
        return UserUtils.formarName(firstName, lastName);
    }

    public  String getFirstName() {
        return firstName;
    }

    public  void setFirstName(String firstName) {
        if (UserUtils.isValidName(firstName)) {
            this.firstName = UserUtils.capitalizeText(firstName);
        }
    }

    public  String getLastName() {
        return lastName;
    }

    public  void setLastName(String lastName) {
        if (UserUtils.isValidName(lastName)) {
            this.lastName = UserUtils.capitalizeText(lastName);
        }
    }

    public  String getEmail() {
        return email;
    }

    public  void setEmail(String email) {
        if (email != null) {
            String formattedEmail = UserUtils.formatEmail(email);
            if (UserUtils.isValidEmail(formattedEmail)) {
                this.email = formattedEmail;
            }
        }
    }

    public  static User createUser(String firstName, String lastName) {
        if (UserUtils.isValidName(firstName) && UserUtils.isValidName(lastName)) {
            String email = UserUtils.generateEmailFromNames(firstName, lastName);
            return new User(firstName, lastName, email);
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
