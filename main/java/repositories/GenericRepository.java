package repositories;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public class GenericRepository<T> {
    private static final Logger logger = Logger.getLogger(GenericRepository.class.getName());
    private final Map<String, T> items;
    private final IdentityExtractor<T> identityExtractor;

    public GenericRepository(IdentityExtractor<T> identityExtractor) {
        this.identityExtractor = identityExtractor;
        this.items = new ConcurrentHashMap<>();
        logger.info("GenericRepository initialized with IdentityExtractor");
    }

    public void add(T item) throws exception.InvalidDataException {
        logger.info("Attempting to add item to repository: " + (item != null ? item.getClass().getSimpleName() : "null"));
        
        if (item == null) {
            logger.warning("Try to add null item to repository");
            throw new exception.InvalidDataException("Item cannot be null");
        }

        String identity = identityExtractor.extractIdentity(item);
        if (identity == null || identity.trim().isEmpty()) {
            logger.warning("Try to add item with null or empty identity");
            throw new exception.InvalidDataException("Item identity cannot be null or empty");
        }

        T existing = items.putIfAbsent(identity, item);
        if (existing != null) {
            logger.warning("Duplicate: Item with identity " + identity + "  exists. Duplicate not added.");
            throw new exception.InvalidDataException("Item with identity '" + identity + "' already exists");
        }
        logger.info("Successfully added item with identity: " + identity);
    }

    public boolean delete(String identity) {
        if (identity == null || identity.trim().isEmpty()) {
            logger.warning("Try to delete item with null or empty identity");
            return false;
        }

        T removed = items.remove(identity);
        if (removed != null) {
            logger.info("Deleted item with identity: " + identity);
            return true;
        } else {
            logger.info("No item found with identity: " + identity + ". Nothing deleted.");
            return false;
        }
    }

    public List<T> getAll() {
        List<T> allItems = new ArrayList<>(items.values());
        logger.info("Get all items. Total count: " + allItems.size());
        return allItems;
    }

    public List<T> sortByIdentity(SortOrder order) {
        SortOrder effectiveOrder = order == null ? SortOrder.ASCENDING : order;
        logger.info("Sorting items by identity in " + effectiveOrder + " order");
        Comparator<T> comparator = Comparator.comparing(
                identityExtractor::extractIdentity,
                Comparator.nullsFirst(String::compareToIgnoreCase));
        return sortWithComparator(comparator, effectiveOrder);
    }

    public T findByIdentity(String identity) {
        if (identity == null || identity.trim().isEmpty()) {
            logger.warning("Try to find item with null or empty identity");
            return null;
        }

        T item = items.get(identity);
        return item;
    }

    protected List<T> sortWithComparator(Comparator<T> comparator, SortOrder order) {
        Objects.requireNonNull(comparator, "Comparator must not be null");
        SortOrder effectiveOrder = order == null ? SortOrder.ASCENDING : order;
        List<T> sortedItems = new ArrayList<>(items.values());
        Comparator<T> effectiveComparator = effectiveOrder == SortOrder.DESCENDING
                ? comparator.reversed()
                : comparator;
        sortedItems.sort(effectiveComparator);
        logger.info("Sorted " + sortedItems.size() + " items using custom comparator in " + effectiveOrder + " order");
        return sortedItems;
    }
}
