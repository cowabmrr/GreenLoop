package com.ouchi.packaging.service;

import com.ouchi.packaging.dao.ClientDao;
import com.ouchi.packaging.model.Client;
import com.ouchi.packaging.util.ValidationUtil;

import java.util.List;
import java.util.Optional;

public class ClientService {
    private final ClientDao clientDao = new ClientDao();

    public List<Client> getClients(String searchTerm) {
        return clientDao.findAll(searchTerm);
    }

    public List<Client> getActiveClients() {
        return clientDao.findActiveClients();
    }

    public Optional<Client> getClientById(int clientId) {
        return clientDao.findById(clientId);
    }

    public int createClient(Client client) {
        validateClient(client);
        return clientDao.insert(client);
    }

    public void updateClient(Client client) {
        if (client.getClientId() == null) {
            throw new IllegalArgumentException("Client ID is required for update.");
        }
        validateClient(client);
        clientDao.update(client);
    }

    public void deleteClient(int clientId) {
        clientDao.deactivate(clientId);
    }

    private void validateClient(Client client) {
        ValidationUtil.requireNotBlank(client.getClientName(), "Client name");
        ValidationUtil.validatePhone(client.getPhone());
        ValidationUtil.validateEmail(client.getEmail(), false);
        ValidationUtil.requireNotBlank(client.getAddressLine1(), "Address line 1");
        ValidationUtil.requireNotBlank(client.getCity(), "City");
    }
}
