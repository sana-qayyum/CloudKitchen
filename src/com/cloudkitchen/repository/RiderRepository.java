package com.cloudkitchen.repository;

import com.cloudkitchen.model.DeliveryPartner;
import com.cloudkitchen.util.IdGenerator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * File-backed repository for managing DeliveryPartner (rider) records.
 */
public class RiderRepository {
    private final String filePath;
    private final List<DeliveryPartner> riders;

    public RiderRepository(String dataDir) {
        this.filePath = dataDir + "/riders.dat";
        this.riders = FileStorageHelper.loadList(filePath);
        for (DeliveryPartner r : riders) {
            IdGenerator.syncRiderSequence(IdGenerator.extractNumericSuffix(r.getId()));
        }
    }

    public List<DeliveryPartner> findAll() {
        return new ArrayList<>(riders);
    }

    public Optional<DeliveryPartner> findById(String riderId) {
        return riders.stream().filter(r -> r.getId().equals(riderId)).findFirst();
    }

    public void save(DeliveryPartner rider) {
        for (int i = 0; i < riders.size(); i++) {
            if (riders.get(i).getId().equals(rider.getId())) {
                riders.set(i, rider);
                persist();
                return;
            }
        }
        riders.add(rider);
        persist();
    }

    public boolean isEmpty() {
        return riders.isEmpty();
    }

    public void persist() {
        FileStorageHelper.saveList(filePath, riders);
    }
}
