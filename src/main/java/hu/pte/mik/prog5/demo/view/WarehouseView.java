package hu.pte.mik.prog5.demo.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.pte.mik.prog5.demo.entity.Warehouse;
import hu.pte.mik.prog5.demo.service.WarehouseService;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Route(value = "warehouses", layout = MainLayout.class)
@PageTitle("Raktárak | Mapei")
@PermitAll
public class WarehouseView extends VerticalLayout {

    private final WarehouseService warehouseService;
    private final Grid<Warehouse> grid = new Grid<>(Warehouse.class);

    private final TextField name = new TextField("Raktár neve");
    private final TextField address = new TextField("Cím");
    private final TextField contact = new TextField("Elérhetőség");

    private final Binder<Warehouse> binder = new Binder<>(Warehouse.class);
    private Warehouse currentWarehouse;
    private boolean isAdmin;

    public WarehouseView(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
        setSizeFull();

        checkRole();
        add(new H2("Raktárak Listája"));

        if (isAdmin) {
            Button addBtn = new Button("Új raktár felvétele", VaadinIcon.PLUS.create());
            addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            addBtn.addClickListener(e -> openEditor(new Warehouse()));
            add(addBtn);
        }

        configureGrid();
        add(grid);
        updateList();
    }

    private void checkRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));
        }
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.removeAllColumns();

        grid.addColumn(Warehouse::getName).setHeader("Név").setSortable(true);
        grid.addColumn(Warehouse::getAddress).setHeader("Cím");
        grid.addColumn(Warehouse::getContact).setHeader("Kapcsolat");


        if (isAdmin) {
            grid.addComponentColumn(warehouse -> {
                Button editBtn = new Button(VaadinIcon.EDIT.create());
                editBtn.addClickListener(e -> openEditor(warehouse));

                Button deleteBtn = new Button(VaadinIcon.TRASH.create());
                deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
                deleteBtn.addClickListener(e -> deleteWarehouse(warehouse));

                return new HorizontalLayout(editBtn, deleteBtn);
            }).setHeader("Műveletek");
        }
    }

    private void updateList() {
        grid.setItems(warehouseService.findAll());
    }

    private void deleteWarehouse(Warehouse warehouse) {
        try {
            warehouseService.delete(warehouse.getId());
            updateList();
            Notification.show("Raktár törölve.");
        } catch (Exception e) {
            Notification.show("Hiba törléskor: " + e.getMessage(), 3000, Notification.Position.MIDDLE);
        }
    }

    private void openEditor(Warehouse warehouse) {
        this.currentWarehouse = warehouse;
        binder.readBean(warehouse);

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(warehouse.getId() == null ? "Új Raktár" : "Raktár szerkesztése");

        FormLayout formLayout = new FormLayout();
        formLayout.add(name, address, contact);
        binder.bindInstanceFields(this);

        Button saveButton = new Button("Mentés", e -> {
            try {
                binder.writeBean(currentWarehouse);
                warehouseService.save(currentWarehouse);
                updateList();
                Notification.show("Sikeres mentés!");
                dialog.close();
            } catch (Exception ex) {
                Notification.show("Mentési hiba: Ellenőrizd az adatokat!");
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancelButton = new Button("Mégse", e -> dialog.close());

        dialog.add(formLayout);
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }
}