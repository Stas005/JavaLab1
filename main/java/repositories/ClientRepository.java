package repositories;

import model.Client;
import model.Coach;
import model.Level;

import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;

public class ClientRepository extends GenericRepository<Client> {
    private static final Logger logger = Logger.getLogger(ClientRepository.class.getName());
    private static final Comparator<Client> LEVEL_COMPARATOR =
            Comparator.comparing(client -> toOrdinal(client.getLevel()));
    private static final Comparator<Client> COACH_NAME_COMPARATOR =
            Comparator.comparing(ClientRepository::coachName, String.CASE_INSENSITIVE_ORDER);

    public ClientRepository() {
        super(Client::getEmail);
    }

    public List<Client> sortByLevel(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting clients by level in " + effectiveOrder + " order");
        return sortWithComparator(LEVEL_COMPARATOR, effectiveOrder);
    }

    public List<Client> sortByCoachName(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting clients by coach name in " + effectiveOrder + " order");
        return sortWithComparator(COACH_NAME_COMPARATOR, effectiveOrder);
    }

    private static Integer toOrdinal(Level level) {
        return level == null ? Integer.MAX_VALUE : level.ordinal();
    }

    private static String coachName(Client client) {
        Coach coach = client != null ? client.getCoach() : null;
        return coach == null ? "" : coach.getFullName();
    }

    private SortOrder defaultOrder(SortOrder order) {
        return order == null ? SortOrder.ASCENDING : order;
    }

    public List<Client> findByFirstName(String firstName) {
        logger.info("Searching clients by first name: " + firstName);
        List<Client> results = getAll().stream()
                .filter(client -> client.getFirstName() != null && 
                        client.getFirstName().equalsIgnoreCase(firstName))
                .toList();
        logger.info("Found " + results.size() + " client(s) with first name: " + firstName);
        return results;
    }

    public List<Client> findByLastName(String lastName) {
        logger.info("Searching clients by last name: " + lastName);
        List<Client> results = getAll().stream()
                .filter(client -> client.getLastName() != null && 
                        client.getLastName().equalsIgnoreCase(lastName))
                .toList();
        logger.info("Found " + results.size() + " client(s) with last name: " + lastName);
        return results;
    }

    public List<Client> findByLevel(Level level) {
        logger.info("Searching clients by level: " + level);
        List<Client> results = getAll().stream()
                .filter(client -> client.getLevel() == level)
                .toList();
        logger.info("Found " + results.size() + " client(s) with level: " + level);
        return results;
    }

    public List<Client> findByCoach(Coach coach) {
        logger.info("Searching clients by coach: " + (coach != null ? coach.getFullName() : "null"));
        List<Client> results = getAll().stream()
                .filter(client -> client.getCoach() != null && client.getCoach().equals(coach))
                .toList();
        logger.info("Found " + results.size() + " client(s) with coach: " + (coach != null ? coach.getFullName() : "null"));
        return results;
    }
}

