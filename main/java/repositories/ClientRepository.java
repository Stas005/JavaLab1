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
}

