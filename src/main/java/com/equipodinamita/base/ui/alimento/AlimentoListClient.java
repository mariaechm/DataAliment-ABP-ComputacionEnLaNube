package com.equipodinamita.base.ui.alimento;

import com.equipodinamita.base.Service.AlimentoService;
import com.equipodinamita.base.ui.MainLayout;
import com.equipodinamita.base.ui.ViewToolbar;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "alimentos_usuario", layout = MainLayout.class)
@PageTitle("Alimentos")
// @Menu(order = 1, icon = "vaadin:list", title = "Alimentos")
class AlimentoListClient extends VerticalLayout implements BeforeEnterObserver {

    private final CatalogoAlimentos catalogo;

    AlimentoListClient(AlimentoService alimentoService) {
        catalogo = new CatalogoAlimentos(alimentoService, AlimentoListClient.class);

        setPadding(false);
        setSpacing(false);
        add(new ViewToolbar("Lista de alimentos"), catalogo);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        catalogo.mostrar(event.getLocation());
    }
}
