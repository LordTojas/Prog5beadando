package hu.pte.mik.prog5.demo.service;

import hu.pte.mik.prog5.demo.entity.Order;
import hu.pte.mik.prog5.demo.entity.User;
import hu.pte.mik.prog5.demo.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Order findById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public Order save(Order order) {
        return orderRepository.save(order);
    }

    public List<Order> findByUser(User user) {
        return orderRepository.findByUser(user);
    }
    public void delete(Long id) {
        orderRepository.deleteById(id);
    }
}
