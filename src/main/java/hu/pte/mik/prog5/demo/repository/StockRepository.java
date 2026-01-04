package hu.pte.mik.prog5.demo.repository;

import hu.pte.mik.prog5.demo.entity.Product;
import hu.pte.mik.prog5.demo.entity.Stock;
import hu.pte.mik.prog5.demo.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockRepository  extends JpaRepository<Stock, Long> {

    List<Stock> findByProduct(Product product);

    Stock findByProductAndWarehouse(Product product, Warehouse warehouse);

}
