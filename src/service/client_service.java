package service;

import java.util.*;
import bank.Client;

public class client_service {
    private final Map<String, Client> clients = new HashMap<>();

    public void add(Client c) {
        if (clients.containsKey(c.getId()))
            throw new IllegalArgumentException("This client already exists!");
        clients.put(c.getId(), c);
    }

    public Client find(String id) {
        return clients.get(id);
    }

    public boolean remove(String id) {
        return clients.remove(id) != null;
    }

    public Collection<Client> getAll() {
        return clients.values();
    }
}