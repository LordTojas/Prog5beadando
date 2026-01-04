package hu.pte.mik.prog5.demo.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.pte.mik.prog5.demo.entity.Product;
import hu.pte.mik.prog5.demo.service.ProductService;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "admin", layout = MainLayout.class)
@PageTitle("Adminisztráció | Mapei")
@RolesAllowed("ADMIN")
public class AdminView extends VerticalLayout {

    private final ProductService productService;
    private final Grid<Product> grid = new Grid<>(Product.class);


    private final TextField name = new TextField("Név");
    private final TextField category = new TextField("Kategória");
    private final TextField description = new TextField("Leírás");
    private final TextField usage = new TextField("Felhasználás");
    private final TextField imageUrl = new TextField("Kép URL");

    private final Binder<Product> binder = new Binder<>(Product.class);
    private Product currentProduct;

    public AdminView(ProductService productService) {
        this.productService = productService;
        setSizeFull();

        add(new H2("Termék Adminisztráció"));


        Button addBtn = new Button("Új termék hozzáadása");
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> openEditor(new Product()));

        configureGrid();

        add(addBtn, grid);
        updateList();
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.setColumns("name", "category", "usage");

        grid.addComponentColumn(product -> {
            Button editBtn = new Button("Szerk.");
            editBtn.addClickListener(e -> openEditor(product));

            Button deleteBtn = new Button("Törlés");
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
            deleteBtn.addClickListener(e -> {
                productService.delete(product.getId());
                updateList();
            });

            return new HorizontalLayout(editBtn, deleteBtn);
        });
    }

    private void updateList() {
        grid.setItems(productService.findAll());
    }

    private void openEditor(Product product) {
        this.currentProduct = product;
        binder.readBean(product);

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(product.getId() == null ? "Új termék" : "Termék szerkesztése");

        FormLayout formLayout = new FormLayout();
        formLayout.add(name, category, description, usage, imageUrl);
        binder.bindInstanceFields(this);

        Button saveButton = new Button("Mentés", e -> {
            try {
                binder.writeBean(currentProduct);
                productService.save(currentProduct);
                updateList();
                dialog.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        Button cancelButton = new Button("Mégse", e -> dialog.close());

        dialog.add(formLayout);
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }
}