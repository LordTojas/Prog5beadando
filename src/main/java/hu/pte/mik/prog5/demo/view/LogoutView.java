package hu.pte.mik.prog5.demo.view;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.security.PermitAll;

@Route("logout-success")
@PageTitle("Kijelentkezés")
@PermitAll
public class LogoutView extends VerticalLayout {

    public LogoutView() {
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        setSizeFull();

        add(new H1("Sikeres kijelentkezés!"));
        add(new Paragraph("Viszontlátásra!"));
        add(new RouterLink("Vissza a bejelentkezéshez", LoginView.class));
    }
}