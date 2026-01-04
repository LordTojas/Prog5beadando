package hu.pte.mik.prog5.demo.repository;

import hu.pte.mik.prog5.demo.entity.Order;
import hu.pte.mik.prog5.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository  extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);

}
