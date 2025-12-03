package repositories;

import model.Client;
import model.Plan;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;

public class PlanRepository extends GenericRepository<Plan> {
    private static final Logger logger = Logger.getLogger(PlanRepository.class.getName());
    private static final Comparator<Plan> START_DATE_COMPARATOR =
            Comparator.comparing(Plan::getStartDate, Comparator.nullsLast(Comparator.naturalOrder()));
    private static final Comparator<Plan> WORKOUT_COUNT_COMPARATOR =
            Comparator.comparingInt(plan -> plan.getWorkouts() == null ? 0 : plan.getWorkouts().size());
    private static final Comparator<Plan> CLIENT_NAME_COMPARATOR =
            Comparator.comparing(plan -> normalizeClientName(plan), String.CASE_INSENSITIVE_ORDER);

    public PlanRepository() {
        super(PlanRepository::identityForPlan);
    }

    public List<Plan> sortByStartDate(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting plans by start date in " + effectiveOrder + " order");
        return sortWithComparator(START_DATE_COMPARATOR, effectiveOrder);
    }

    public List<Plan> sortByWorkoutCount(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting plans by workout count in " + effectiveOrder + " order");
        return sortWithComparator(WORKOUT_COUNT_COMPARATOR, effectiveOrder);
    }

    public List<Plan> sortByClientName(SortOrder order) {
        SortOrder effectiveOrder = defaultOrder(order);
        logger.info("Sorting plans by client name in " + effectiveOrder + " order");
        return sortWithComparator(CLIENT_NAME_COMPARATOR, effectiveOrder);
    }

    private static String identityForPlan(Plan plan) {
        if (plan == null || plan.getStartDate() == null || plan.getClient() == null) {
            return null;
        }
        return plan.getClient().getEmail() + "@" + plan.getStartDate().getTime();
    }

    private static String normalizeClientName(Plan plan) {
        return plan != null && plan.getClient() != null ? plan.getClient().getFullName() : "";
    }

    private SortOrder defaultOrder(SortOrder order) {
        return order == null ? SortOrder.ASCENDING : order;
    }

    public List<Plan> findByClient(Client client) {
        logger.info("Searching plans by client: " + (client != null ? client.getFullName() : "null"));
        List<Plan> results = getAll().stream()
                .filter(plan -> plan.getClient() != null && plan.getClient().equals(client))
                .toList();
        logger.info("Found " + results.size() + " plan(s) for client: " + (client != null ? client.getFullName() : "null"));
        return results;
    }

    public List<Plan> findByStartDateRange(Date from, Date to) {
        logger.info("Searching plans by start date range: " + from + " - " + to);
        List<Plan> results = getAll().stream()
                .filter(plan -> {
                    Date startDate = plan.getStartDate();
                    if (startDate == null) return false;
                    boolean afterFrom = from == null || !startDate.before(from);
                    boolean beforeTo = to == null || !startDate.after(to);
                    return afterFrom && beforeTo;
                })
                .toList();
        logger.info("Found " + results.size() + " plan(s) with start date between " + from + " and " + to);
        return results;
    }

    public List<Plan> findByWorkoutCountRange(int min, int max) {
        logger.info("Searching plans by workout count range: " + min + " - " + max);
        List<Plan> results = getAll().stream()
                .filter(plan -> {
                    int count = plan.getWorkouts() == null ? 0 : plan.getWorkouts().size();
                    return count >= min && count <= max;
                })
                .toList();
        logger.info("Found " + results.size() + " plan(s) with workout count between " + min + " and " + max);
        return results;
    }
}

