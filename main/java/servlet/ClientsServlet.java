package servlet;

import exception.InvalidDataException;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Client;
import repositories.ClientRepository;
import service.RepositoryFileService;

import java.io.IOException;
import java.util.List;

public class ClientsServlet extends BaseJsonServlet {
    private static final String FILE_PATH = "data/repositories_clients.json";
    private RepositoryFileService<Client> fileService;
    
    private RepositoryFileService<Client> getFileService(HttpServletRequest request) {
        if (fileService == null) {
            ServletContext context = request.getServletContext();
            ClientRepository repository = (ClientRepository) context.getAttribute("clientRepository");
            if (repository == null) {
                repository = new ClientRepository();
            }
            fileService = new RepositoryFileService<>(
                    repository,
                    FILE_PATH,
                    Client.class,
                    Client::getEmail
            );
        }
        return fileService;
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Client> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                List<Client> clients = service.getAll();
                writeJson(response, clients, HttpServletResponse.SC_OK);
            } else {
                Client client = service.findByIdentity(pathInfo);
                if (client == null) {
                    writeError(response, "Client not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                } else {
                    writeJson(response, client, HttpServletResponse.SC_OK);
                }
            }
        } catch (Exception e) {
            handleException(response, e, "GET client");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Client> service = getFileService(request);
            Client client = readJson(request, Client.class);
            
            service.add(client);
            writeJson(response, client, HttpServletResponse.SC_CREATED);
            logger.info("Created new client: " + client.getEmail());
        } catch (InvalidDataException e) {
            writeError(response, "Invalid client data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "POST client");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Client> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Client identity (email) is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            Client existing = service.findByIdentity(pathInfo);
            if (existing == null) {
                writeError(response, "Client not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            Client updated = readJson(request, Client.class);
            
            service.delete(pathInfo);
            service.add(updated);
            
            writeJson(response, updated, HttpServletResponse.SC_OK);
            logger.info("Updated client: " + pathInfo + " -> " + updated.getEmail());
        } catch (InvalidDataException e) {
            writeError(response, "Invalid client data: " + e.getMessage(), HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            handleException(response, e, "PUT client");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        logRequest(request);
        
        try {
            RepositoryFileService<Client> service = getFileService(request);
            String pathInfo = extractPathInfo(request);
            
            if (pathInfo == null || pathInfo.isEmpty()) {
                writeError(response, "Client identity (email) is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            
            boolean deleted = service.delete(pathInfo);
            if (deleted) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                logger.info("Deleted client: " + pathInfo);
            } else {
                writeError(response, "Client not found: " + pathInfo, HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            handleException(response, e, "DELETE client");
        }
    }
}

