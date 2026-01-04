package hu.pte.mik.prog5.demo.service;

import hu.pte.mik.prog5.demo.entity.OrderItem;
import hu.pte.mik.prog5.demo.entity.Product;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.util.ArrayList;
import java.util.List;

@Component
@SessionScope
public class ShoppingCart {

    private final List<OrderItem> items = new ArrayList<>();

    public void add(Product product, int quantity) {

        for (OrderItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }

        OrderItem newItem = new OrderItem();
        newItem.setProduct(product);
        newItem.setQuantity(quantity);

        newItem.setPrice(0.0);
        items.add(newItem);
    }

    public void remove(OrderItem item) {
        items.remove(item);
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void clear() {
        items.clear();
    }

    public double getTotalPrice() {

        return items.stream().mapToDouble(i -> i.getQuantity() * 1000.0).sum();
    }
}