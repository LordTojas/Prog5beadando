package hu.pte.mik.prog5.demo.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.pte.mik.prog5.demo.entity.Order;
import hu.pte.mik.prog5.demo.entity.User;
import hu.pte.mik.prog5.demo.service.OrderService;
import hu.pte.mik.prog5.demo.service.UserService;
import hu.pte.mik.prog5.demo.util.Role;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

@Route(value = "orders", layout = MainLayout.class)
@PageTitle("Rendelések | Mapei")
@PermitAll
public class OrderView extends VerticalLayout {

    private final OrderService orderService;
    private final UserService userService;
    private final Grid<Order> grid = new Grid<>(Order.class);
    private boolean isAdmin;

    public OrderView(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;

        setSizeFull();
        checkRole();

        add(new H2(isAdmin ? "Beérkező rendelések (Admin)" : "Korábbi rendeléseim"));

        configureGrid();
        add(grid);
        updateList();
    }

    private void checkRole() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + Role.ADMIN.name()));
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.removeAllColumns();
        grid.addColumn(Order::getId).setHeader("Rendelés ID").setWidth("80px").setFlexGrow(0);
        grid.addColumn(Order::getDate).setHeader("Dátum");
        grid.addColumn(order -> order.getUser().getUsername()).setHeader("Felhasználó");
        grid.addColumn(Order::getTotalPrice).setHeader("Összeg");
        grid.addColumn(new ComponentRenderer<>(order -> {
            Span span = new Span(order.getStatus());
            String theme = switch (order.getStatus()) {
                case "Teljesítve" -> "success";
                case "Törölve" -> "error";
                case "Feldolgozás alatt" -> "contrast";
                default -> "primary";
            };
            span.getElement().getThemeList().add("badge " + theme);
            return span;
        })).setHeader("Státusz");


        grid.addComponentColumn(order -> {
            HorizontalLayout buttons = new HorizontalLayout();
            if (!"Törölve".equals(order.getStatus())) {
                Button deleteBtn = new Button(VaadinIcon.TRASH.create());
                deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
                deleteBtn.addClickListener(e -> deleteOrder(order));
                buttons.add(deleteBtn);
            }
            if (isAdmin) {
                Button editBtn = new Button(VaadinIcon.EDIT.create());
                editBtn.addClickListener(e -> openStatusDialog(order));
                buttons.add(editBtn);
            }

            return buttons;
        }).setHeader("Műveletek");
    }

    private void updateList() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userService.findByUsername(currentUsername);

        if (isAdmin) {
            grid.setItems(orderService.findAll());
        } else {
            grid.setItems(orderService.findByUser(currentUser));
        }
    }


    private void deleteOrder(Order order) {

        orderService.delete(order.getId());

        updateList(); // Lista frissítése
        Notification.show("Rendelés törölve.");
    }

    private void openStatusDialog(Order order) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Rendelés státusza");

        Select<String> statusSelect = new Select<>();
        statusSelect.setLabel("Új státusz");
        statusSelect.setItems("Feldolgozás alatt", "Összekészítés", "Szállítás alatt", "Teljesítve", "Törölve");
        statusSelect.setValue(order.getStatus());

        Button saveButton = new Button("Mentés", e -> {
            order.setStatus(statusSelect.getValue());
            orderService.save(order);
            updateList();
            Notification.show("Státusz frissítve!");
            dialog.close();
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        VerticalLayout layout = new VerticalLayout(statusSelect, saveButton);
        dialog.add(layout);
        dialog.open();
    }
}