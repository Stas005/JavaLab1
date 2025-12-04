package service;

import exception.DataSerializationException;
import exception.InvalidDataException;
import repositories.GenericRepository;
import repositories.IdentityExtractor;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RepositoryFileService<T> {
    private static final Logger logger = Logger.getLogger(RepositoryFileService.class.getName());
    
    private final GenericRepository<T> repository;
    private final JsonSerializationService jsonService;
    private final String filePath;
    private final Class<T> itemClass;
    private final IdentityExtractor<T> identityExtractor;
    
    public RepositoryFileService(GenericRepository<T> repository, String filePath, Class<T> itemClass, IdentityExtractor<T> identityExtractor) {
        this.repository = repository;
        this.jsonService = new JsonSerializationService();
        this.filePath = filePath;
        this.itemClass = itemClass;
        this.identityExtractor = identityExtractor;
    }
    
    public void add(T item) throws InvalidDataException {
        repository.add(item);
        saveToFile();
        logger.info("Added item to repository and saved to file: " + filePath);
    }
    
    public boolean delete(String identity) {
        boolean deleted = repository.delete(identity);
        if (deleted) {
            saveToFile();
            logger.info("Deleted item from repository and saved to file: " + filePath);
        }
        return deleted;
    }
    
    public List<T> getAll() {
        return repository.getAll();
    }
    
    public T findByIdentity(String identity) {
        T item = repository.findByIdentity(identity);
        if (item == null) {
            // Try to load from file
            item = loadFromFileByIdentity(identity);
            if (item != null) {
                try {
                    repository.add(item);
                    logger.info("Loaded item from file and added to repository: " + identity);
                } catch (InvalidDataException e) {
                    logger.log(Level.WARNING, "Failed to add item loaded from file: " + identity, e);
                }
            }
        }
        return item;
    }
    
    public void saveToFile() {
        try {
            List<T> allItems = repository.getAll();
            jsonService.serializeToFile(allItems, filePath, itemClass);
            logger.info("Successfully saved " + allItems.size() + " items to file: " + filePath);
        } catch (DataSerializationException e) {
            logger.log(Level.SEVERE, "Failed to save repository to file: " + filePath, e);
        }
    }
    
    private T loadFromFileByIdentity(String identity) {
        try {
            List<T> items = jsonService.deserializeFromFile(filePath, itemClass);
            return items.stream()
                    .filter(item -> {
                        String itemIdentity = identityExtractor.extractIdentity(item);
                        return identity.equals(itemIdentity);
                    })
                    .findFirst()
                    .orElse(null);
        } catch (DataSerializationException e) {
            logger.log(Level.WARNING, "Failed to load item from file: " + filePath + " for identity: " + identity, e);
            return null;
        }
    }
}

