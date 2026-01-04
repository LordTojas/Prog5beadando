package hu.pte.mik.prog5.demo.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.theme.lumo.LumoUtility;
import hu.pte.mik.prog5.demo.util.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

public class MainLayout extends AppLayout {

    private final SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();

    public MainLayout() {
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("Mapei Enciklopédia");
        logo.addClassNames(
                LumoUtility.FontSize.LARGE,
                LumoUtility.Margin.MEDIUM);


        Button logout = new Button("Kijelentkezés", click -> {
            logoutHandler.logout(
                    com.vaadin.flow.server.VaadinServletRequest.getCurrent().getHttpServletRequest(), null, null);
            getUI().ifPresent(ui -> ui.getPage().setLocation("/login"));
        });

        var header = new HorizontalLayout(new DrawerToggle(), logo, logout);

        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(logo);
        header.setWidthFull();
        header.addClassNames(
                LumoUtility.Padding.Vertical.NONE,
                LumoUtility.Padding.Horizontal.MEDIUM);

        addToNavbar(header);
    }

    private void createDrawer() {
        RouterLink listLink = new RouterLink("Termékek", ProductListView.class);
        RouterLink cartLink = new RouterLink("Kosár", CartView.class);
        RouterLink ordersLink = new RouterLink("Rendelések", OrderView.class);
        RouterLink warehousesLink = new RouterLink("Raktárak", WarehouseView.class);
        VerticalLayout layout = new VerticalLayout();
        layout.add(listLink, cartLink, ordersLink, warehousesLink);
        if (isAdmin()) {
            RouterLink adminLink = new RouterLink("Adminisztráció (Termékek)", AdminView.class);
            layout.add(adminLink);
        }

        addToDrawer(layout);
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + Role.ADMIN.name()));
    }
}