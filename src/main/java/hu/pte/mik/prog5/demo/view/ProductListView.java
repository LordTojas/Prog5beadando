package hu.pte.mik.prog5.demo.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hu.pte.mik.prog5.demo.entity.Product;
import hu.pte.mik.prog5.demo.service.ProductService;
import hu.pte.mik.prog5.demo.service.ShoppingCart;
import jakarta.annotation.security.PermitAll;

import java.util.List;
import java.util.stream.Collectors;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Termékek | Mapei Enciklopédia")
@PermitAll
public class ProductListView extends VerticalLayout {

    private final ProductService productService;
    private final ShoppingCart shoppingCart;
    private final Grid<Product> grid = new Grid<>(Product.class);
    private final TextField filterText = new TextField();


    public ProductListView(ProductService productService, ShoppingCart shoppingCart) {
        this.productService = productService;
        this.shoppingCart = shoppingCart;

        addClassName("list-view");
        setSizeFull();

        configureGrid();
        configureFilter();

        add(
                new H2("Mapei Termékkatalógus"),
                getToolbar(),
                grid
        );

        updateList();
    }

    private Component getToolbar() {
        filterText.setPlaceholder("Keresés név alapján...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList());
        filterText.setWidth("300px");

        return new HorizontalLayout(filterText);
    }

    private void configureFilter() {

    }

    private void configureGrid() {
        grid.addClassNames("product-grid");
        grid.setSizeFull();
        grid.removeAllColumns();


        grid.addColumn(new ComponentRenderer<>(product -> {
            String url = product.getImageUrl();
            if (url == null || url.isEmpty()) {
                return new Span("Nincs kép");
            }
            Image image = new Image(url, product.getName());
            image.setHeight("60px");
            image.getStyle().set("border-radius", "5px");
            return image;
        })).setHeader("Kép").setWidth("100px").setFlexGrow(0);


        grid.addColumn(Product::getName).setHeader("Terméknév").setSortable(true).setFlexGrow(1);
        grid.addColumn(Product::getCategory).setHeader("Kategória").setSortable(true).setWidth("150px");
        grid.addColumn(Product::getUsage).setHeader("Felhasználás").setWidth("150px");


        grid.addColumn(product -> {
            String desc = product.getDescription();
            return (desc != null && desc.length() > 50) ? desc.substring(0, 50) + "..." : desc;
        }).setHeader("Leírás");


        grid.addComponentColumn(product -> {
            Button orderBtn = new Button(new Icon(VaadinIcon.CART));
            orderBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            orderBtn.addClickListener(e -> openOrderDialog(product));
            return orderBtn;
        }).setHeader("Rendelés").setWidth("100px").setFlexGrow(0);
    }

    private void updateList() {
        List<Product> allProducts = productService.findAll();
        String filter = filterText.getValue().toLowerCase();

        List<Product> filtered = allProducts.stream()
                .filter(p -> p.getName().toLowerCase().contains(filter) ||
                        p.getCategory().toLowerCase().contains(filter))
                .collect(Collectors.toList());

        grid.setItems(filtered);
    }

    private void openOrderDialog(Product product) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Kosárba: " + product.getName());

        VerticalLayout dialogLayout = new VerticalLayout();

        IntegerField quantityField = new IntegerField("Mennyiség");
        quantityField.setValue(1);
        quantityField.setMin(1);
        quantityField.setStepButtonsVisible(true);

        dialogLayout.add(new Span("Termék ára: 1000 Ft (Demo ár)"), quantityField);

        Button confirmButton = new Button("Hozzáadás", e -> {
            int quantity = quantityField.getValue();
            shoppingCart.add(product, quantity);
            Notification.show(quantity + " db " + product.getName() + " a kosárba került!",
                    3000, Notification.Position.MIDDLE);
            dialog.close();
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Mégse", e -> dialog.close());

        dialog.add(dialogLayout);
        dialog.getFooter().add(cancelButton, confirmButton);
        dialog.open();
    }
}