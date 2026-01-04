package hu.pte.mik.prog5.demo.repository;

import hu.pte.mik.prog5.demo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
