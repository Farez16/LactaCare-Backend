package ista.M4A2.controllers;

import ista.M4A2.models.dto.InstitucionDTO;
import ista.M4A2.models.entity.Institucion;
import ista.M4A2.models.services.serv.IInstitucionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/instituciones")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {
    RequestMethod.GET, 
    RequestMethod.POST, 
    RequestMethod.PUT, 
    RequestMethod.DELETE
})
public class InstitucionResController {

    @Autowired
    private IInstitucionService institucionService;

    /**
     * GET: /api/instituciones
     * Obtener todas las instituciones (devuelve DTOs con logo en Base64)
     */
    @GetMapping
    public ResponseEntity<List<InstitucionDTO>> index() {
        try {
            List<Institucion> instituciones = institucionService.findAll();
            List<InstitucionDTO> dtos = instituciones.stream()
                    .map(InstitucionDTO::new)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            System.err.println("Error al obtener instituciones: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET: /api/instituciones/{id}
     * Obtener una institución por ID (devuelve DTO con logo en Base64)
     */
    @GetMapping("/{id}")
    public ResponseEntity<InstitucionDTO> show(@PathVariable("id") Long id) {
        try {
            Institucion institucion = institucionService.findById(id);
            if (institucion == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(new InstitucionDTO(institucion));
        } catch (Exception e) {
            System.err.println("Error al obtener institución con ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * POST: /api/instituciones
     * Crear una nueva institución
     * Recibe: InstitucionDTO con logo en Base64 (String)
     * Devuelve: InstitucionDTO creada
     */
    @PostMapping
    public ResponseEntity<InstitucionDTO> create(@RequestBody InstitucionDTO dto) {
        try {
            Institucion entity = new Institucion();
            entity.setNombreInstitucion(dto.getNombreInstitucion());
            
            // El logo ya es String, se guarda directamente
            if (dto.getLogoInstitucion() != null && !dto.getLogoInstitucion().isEmpty()) {
                entity.setLogoInstitucion(dto.getLogoInstitucion());
            }
            
            Institucion saved = institucionService.save(entity);
            return ResponseEntity.status(HttpStatus.CREATED).body(new InstitucionDTO(saved));
            
        } catch (Exception e) {
            System.err.println("Error al crear institución: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * PUT: /api/instituciones/{id}
     * Actualizar una institución existente
     * Recibe: InstitucionDTO con logo en Base64 (String)
     * Devuelve: InstitucionDTO actualizada
     */
    @PutMapping("/{id}")
    public ResponseEntity<InstitucionDTO> update(
            @RequestBody InstitucionDTO dto, 
            @PathVariable("id") Long id) {
        
        try {
            Institucion current = institucionService.findById(id);
            if (current == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Actualizar nombre
            if (dto.getNombreInstitucion() != null) {
                current.setNombreInstitucion(dto.getNombreInstitucion());
            }
            
            // Actualizar logo (ya es String)
            if (dto.getLogoInstitucion() != null && !dto.getLogoInstitucion().isEmpty()) {
                current.setLogoInstitucion(dto.getLogoInstitucion());
            }
            
            Institucion updated = institucionService.save(current);
            return ResponseEntity.ok(new InstitucionDTO(updated));
            
        } catch (Exception e) {
            System.err.println("Error al actualizar institución con ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * DELETE: /api/instituciones/{id}
     * Eliminar una institución
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        try {
            Institucion institucion = institucionService.findById(id);
            if (institucion == null) {
                return ResponseEntity.notFound().build();
            }
            
            institucionService.deleteById(id);
            return ResponseEntity.noContent().build();
            
        } catch (Exception e) {
            System.err.println("Error al eliminar institución con ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}