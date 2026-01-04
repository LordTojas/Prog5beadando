package hu.pte.mik.prog5.demo.service;

import hu.pte.mik.prog5.demo.entity.Warehouse;
import hu.pte.mik.prog5.demo.repository.WarehouseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;

    public WarehouseService(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    public List<Warehouse> findAll() {
        return warehouseRepository.findAll();
    }

    public Warehouse findById(Long id) {
        return warehouseRepository.findById(id).orElse(null);
    }

    public Warehouse save(Warehouse warehouse) {
        return warehouseRepository.save(warehouse);
    }

    public void delete(Long id) {
        warehouseRepository.deleteById(id);
    }
}
