package com.textrack.muestratrack.controlador;

import com.textrack.muestratrack.dto.CatalogosDto;
import com.textrack.muestratrack.servicio.CatalogoServicio;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalogos")
public class CatalogoControlador {

    private final CatalogoServicio catalogoServicio;

    public CatalogoControlador(CatalogoServicio catalogoServicio) {
        this.catalogoServicio = catalogoServicio;
    }

    @GetMapping
    public CatalogosDto obtener() {
        return catalogoServicio.obtener();
    }
}
