package hu.pte.mik.prog5.demo.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.pte.mik.prog5.demo.entity.Order;
import hu.pte.mik.prog5.demo.entity.OrderItem;
import hu.pte.mik.prog5.demo.service.OrderService;
import hu.pte.mik.prog5.demo.service.ShoppingCart;
import hu.pte.mik.prog5.demo.service.UserService;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;

@Route(value = "cart", layout = MainLayout.class)
@PageTitle("Kosár | Mapei")
@PermitAll
public class CartView extends VerticalLayout {

    private final ShoppingCart shoppingCart;
    private final OrderService orderService;
    private final UserService userService;
    private final Grid<OrderItem> grid = new Grid<>(OrderItem.class);
    private final Span totalPriceSpan = new Span();

    public CartView(ShoppingCart shoppingCart, OrderService orderService, UserService userService) {
        this.shoppingCart = shoppingCart;
        this.orderService = orderService;
        this.userService = userService;

        setSizeFull();
        add(new H2("Kosár tartalma"));

        configureGrid();

        Button checkoutBtn = new Button("Rendelés véglegesítése");
        checkoutBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        checkoutBtn.addClickListener(e -> placeOrder());

        add(grid, new HorizontalLayout(new Span("Összesen (becsült): "), totalPriceSpan), checkoutBtn);

        updateView();
    }

    private void configureGrid() {
        grid.removeAllColumns();
        grid.addColumn(item -> item.getProduct().getName()).setHeader("Termék");
        grid.addColumn(OrderItem::getQuantity).setHeader("Mennyiség");

        grid.addComponentColumn(item -> {
            Button removeBtn = new Button(VaadinIcon.TRASH.create());
            removeBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
            removeBtn.addClickListener(e -> {
                shoppingCart.remove(item);
                updateView();
            });
            return removeBtn;
        }).setHeader("Törlés");
    }

    private void updateView() {
        grid.setItems(shoppingCart.getItems());
        totalPriceSpan.setText(shoppingCart.getTotalPrice() + " Ft");
    }

    private void placeOrder() {
        if (shoppingCart.getItems().isEmpty()) {
            Notification.show("A kosár üres!");
            return;
        }
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        var user = userService.findByUsername(username);

        Order order = new Order();
        order.setDate(LocalDateTime.now());
        order.setStatus("Feldolgozás alatt");
        order.setUser(user);
        order.setTotalPrice(shoppingCart.getTotalPrice());

        for (OrderItem cartItem : shoppingCart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(1000.0);
            order.addOrderItem(orderItem);
        }
        orderService.save(order);
        shoppingCart.clear();
        updateView();
        Notification.show("Rendelés sikeresen leadva!");

        getUI().ifPresent(ui -> ui.navigate(OrderView.class));
    }
}