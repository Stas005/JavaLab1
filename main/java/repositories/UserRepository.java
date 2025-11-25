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
}

