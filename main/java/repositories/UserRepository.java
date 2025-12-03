package repositories;

import model.User;

import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;

public class UserRepository extends GenericRepository<User> {
    private static final Logger logger = Logger.getLogger(UserRepository.class.getName());
    private static final Comparator<User> FIRST_NAME_COMPARATOR =
            Comparator.comparing(user -> normalize(user.getFirstName()), String.CASE_INSENSITIVE_ORDER);
    private static final Comparator<User> LAST_NAME_COMPARATOR =
            Comparator.comparing(user -> normalize(user.getLastName()), String.CASE_INSENSITIVE_ORDER);

    public UserRepository() {
        super(User::getEmail);
    }

    public List<User> sortByFirstName(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting users by first name in " + effectiveOrder + " order");
        return sortWithComparator(FIRST_NAME_COMPARATOR, effectiveOrder);
    }

    public List<User> sortByLastName(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting users by last name in " + effectiveOrder + " order");
        return sortWithComparator(LAST_NAME_COMPARATOR, effectiveOrder);
    }

    private static String normalize(String value) {
        return value == null ? "" : value;
    }

    private SortOrder defaultOrder(SortOrder order) {
        return order == null ? SortOrder.ASCENDING : order;
    }

    public List<User> findByFirstName(String firstName) {
        logger.info("Searching users by first name: " + firstName);
        List<User> results = getAll().stream()
                .filter(user -> user.getFirstName() != null && 
                        user.getFirstName().equalsIgnoreCase(firstName))
                .toList();
        logger.info("Found " + results.size() + " user(s) with first name: " + firstName);
        return results;
    }

    public List<User> findByLastName(String lastName) {
        logger.info("Searching users by last name: " + lastName);
        List<User> results = getAll().stream()
                .filter(user -> user.getLastName() != null && 
                        user.getLastName().equalsIgnoreCase(lastName))
                .toList();
        logger.info("Found " + results.size() + " user(s) with last name: " + lastName);
        return results;
    }

    public List<User> findByEmailContaining(String emailPart) {
        logger.info("Searching users by email containing: " + emailPart);
        List<User> results = getAll().stream()
                .filter(user -> user.getEmail() != null && 
                        user.getEmail().toLowerCase().contains(emailPart.toLowerCase()))
                .toList();
        logger.info("Found " + results.size() + " user(s) with email containing: " + emailPart);
        return results;
    }
}

