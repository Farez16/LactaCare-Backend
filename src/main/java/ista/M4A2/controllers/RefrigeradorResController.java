package ista.M4A2.controllers;

import ista.M4A2.models.entity.Refrigerador;
import ista.M4A2.models.services.serv.IRefrigeradorService;
import ista.M4A2.models.services.serv.ISistemaAlertaService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/refrigeradores")
public class RefrigeradorResController {

    @Autowired
    private IRefrigeradorService service;

    @Autowired
    private ISistemaAlertaService sistemaAlertaService;

    // GET: /api/refrigeradores
    @GetMapping
    public List<Refrigerador> index() {
        return service.findAll();
    }

    // GET: /api/refrigeradores/{id}
    @GetMapping("/{id}")
    public Refrigerador show(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    // GET: /api/refrigeradores/numeros-iot-disponibles
    @GetMapping("/numeros-iot-disponibles")
    public List<String> getNumerosIOTDisponibles() {
        return sistemaAlertaService.obtenerNumerosIOTDisponibles();
    }

    // POST: /api/refrigeradores
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Refrigerador create(@RequestBody Refrigerador entity) {
        return service.save(entity);
    }

    // PUT: /api/refrigeradores/{id}
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Refrigerador update(@RequestBody Refrigerador entity, @PathVariable("id") Long id) {
        Refrigerador current = service.findById(id);
        
        // Actualiza todos los campos necesarios
        current.setCapacidadMaxRefri(entity.getCapacidadMaxRefri());
        current.setPisoRefrigerador(entity.getPisoRefrigerador());
        current.setFilaRefrigerador(entity.getFilaRefrigerador());
        current.setColumnaRefrigerador(entity.getColumnaRefrigerador());
        current.setSala_lactancia(entity.getSala_lactancia());
        
        // IMPORTANTE: Actualiza el sistema de alertas (puede ser null)
        current.setSistemaAlerta(entity.getSistemaAlerta());

        return service.save(current);
    }

    // DELETE: /api/refrigeradores/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.deleteById(id);
    }
}