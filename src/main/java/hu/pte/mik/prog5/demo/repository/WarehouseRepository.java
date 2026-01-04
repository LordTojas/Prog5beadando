package hu.pte.mik.prog5.demo.repository;

import hu.pte.mik.prog5.demo.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
}
