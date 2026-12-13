package com.cloudkitchen.repository;

import com.cloudkitchen.model.KitchenTicket;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * File-backed repository for kitchen preparation tickets.
 */
public class KitchenTicketRepository {
    private final String filePath;
    private final List<KitchenTicket> tickets;

    public KitchenTicketRepository(String dataDir) {
        this.filePath = dataDir + "/kitchen_tickets.dat";
        this.tickets = FileStorageHelper.loadList(filePath);
    }

    public List<KitchenTicket> findAll() {
        return new ArrayList<>(tickets);
    }

    public Optional<KitchenTicket> findByOrderId(String orderId) {
        return tickets.stream().filter(t -> t.getOrderId().equals(orderId)).findFirst();
    }

    public void save(KitchenTicket ticket) {
        for (int i = 0; i < tickets.size(); i++) {
            if (tickets.get(i).getTicketId().equals(ticket.getTicketId())) {
                tickets.set(i, ticket);
                persist();
                return;
            }
        }
        tickets.add(ticket);
        persist();
    }

    public void persist() {
        FileStorageHelper.saveList(filePath, tickets);
    }
}
