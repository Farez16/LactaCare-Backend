package ista.M4A2.controllers;

import ista.M4A2.dto.CambioImgEmpleadoDTO;
import ista.M4A2.dto.CambioPasswordDTO;
import ista.M4A2.dto.PersonaEmpleadoUpdateDTO;
import ista.M4A2.models.dto.PersonaEmpleadoDTO;
import ista.M4A2.models.entity.PersonaEmpleado;
import ista.M4A2.models.entity.Sala_Lactancia;
import ista.M4A2.models.services.serv.ISala_LactanciaService;
import ista.M4A2.models.services.serv.PersonaEmpleadoService;
import ista.M4A2.models.services.serv.RolesService;
import ista.M4A2.models.services.serv.DiasLaborablesEmpleadoService;
import ista.M4A2.models.services.serv.HorariosEmpleadoService;
import ista.M4A2.verificaciones.PasswordValidator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/empleados")
@CrossOrigin(origins = "*")
public class PersonaEmpleadoRestController {

    @Autowired
    private PersonaEmpleadoService empleadoService;

    @Autowired
    private ISala_LactanciaService salaLactanciaService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private HorariosEmpleadoService horarioEmpleadoService;

    @Autowired
    private RolesService rolService;

    @Autowired
    private DiasLaborablesEmpleadoService diasLaborablesEmpleadoService;

    @GetMapping
    public ResponseEntity<List<PersonaEmpleadoDTO>> obtenerTodos() {
        try {
            List<PersonaEmpleado> empleados = empleadoService.obtenerTodos();
            List<PersonaEmpleadoDTO> empleadosDTO = empleados.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(empleadosDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonaEmpleadoDTO> obtenerPorId(@PathVariable("id") Integer id) {
        try {
            PersonaEmpleado empleado = empleadoService.obtenerPorId(id);
            return ResponseEntity.ok(convertToDTO(empleado));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/cedula/{cedula}")
    public ResponseEntity<PersonaEmpleadoDTO> obtenerPorCedula(@PathVariable("cedula") String cedula) {
        try {
            PersonaEmpleado empleado = empleadoService.obtenerPorCedula(cedula);
            return ResponseEntity.ok(convertToDTO(empleado));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/correo/{correo}")
    public ResponseEntity<PersonaEmpleadoDTO> obtenerPorCorreo(@PathVariable("correo") String correo) {
        try {
            PersonaEmpleado empleado = empleadoService.obtenerPorCorreo(correo);
            return ResponseEntity.ok(convertToDTO(empleado));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/rol/{idRol}")
    public ResponseEntity<List<PersonaEmpleadoDTO>> obtenerPorRol(@PathVariable("idRol") Integer idRol) {
        try {
            List<PersonaEmpleado> empleados = empleadoService.obtenerPorRol(idRol);
            List<PersonaEmpleadoDTO> empleadosDTO = empleados.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(empleadosDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody PersonaEmpleado empleado) {
        try {
            // Validar contraseña si se proporciona
            if (empleado.getPassword() != null && !empleado.getPassword().isEmpty()) {
                String passwordError = PasswordValidator.validatePassword(empleado.getPassword());
                if (passwordError != null) {
                    return ResponseEntity.badRequest().body(passwordError);
                }
                // Encriptar contraseña
                empleado.setPassword(passwordEncoder.encode(empleado.getPassword()));
            }

            PersonaEmpleado nuevoEmpleado = empleadoService.guardar(empleado);
            return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(nuevoEmpleado));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable("id") Integer id,
            @RequestBody PersonaEmpleadoUpdateDTO dto) {

        PersonaEmpleado empleado = empleadoService.obtenerPorId(id);
        if (empleado == null) {
            return ResponseEntity.notFound().build();
        }

        empleado.setPerfilEmpleadoImg(dto.getPerfilEmpleadoImg());
        empleado.setCedula(dto.getCedula());
        empleado.setPrimerNombre(dto.getPrimerNombre());
        empleado.setSegundoNombre(dto.getSegundoNombre());
        empleado.setPrimerApellido(dto.getPrimerApellido());
        empleado.setSegundoApellido(dto.getSegundoApellido());
        empleado.setCorreo(dto.getCorreo());
        empleado.setTelefono(dto.getTelefono());
        empleado.setFechaNacimiento(dto.getFechaNacimiento());

        if (dto.getRolId() != null) {
            empleado.setRol(rolService.obtenerPorId(dto.getRolId()));
        }

        if (dto.getSalaLactanciaId() != null) {
            empleado.setSalaLactancia(
                    salaLactanciaService.findById(dto.getSalaLactanciaId().longValue()));
        }

        if (dto.getHorarioEmpleadoId() != null) {
            empleado.setHorarioEmpleado(
                    horarioEmpleadoService.obtenerPorId(dto.getHorarioEmpleadoId()));
        }

        if (dto.getDiasLaborablesEmpleadoId() != null) {
            empleado.setDiasLaborablesEmpleado(
                    diasLaborablesEmpleadoService.obtenerPorId(dto.getDiasLaborablesEmpleadoId().longValue()));
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            String error = PasswordValidator.validatePassword(dto.getPassword());
            if (error != null) {
                return ResponseEntity.badRequest().body(error);
            }
            empleado.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        return ResponseEntity.ok(
                convertToDTO(empleadoService.guardar(empleado)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        try {
            empleadoService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Método auxiliar para convertir PersonaEmpleado a DTO
     */
    private PersonaEmpleadoDTO convertToDTO(PersonaEmpleado empleado) {
        PersonaEmpleadoDTO dto = new PersonaEmpleadoDTO();
        dto.setIdPerEmpleado(empleado.getIdPerEmpleado());
        dto.setPerfilEmpleadoImg(empleado.getPerfilEmpleadoImg());
        dto.setCedula(empleado.getCedula());
        dto.setPrimerNombre(empleado.getPrimerNombre());
        dto.setSegundoNombre(empleado.getSegundoNombre());
        dto.setPrimerApellido(empleado.getPrimerApellido());
        dto.setSegundoApellido(empleado.getSegundoApellido());
        dto.setCorreo(empleado.getCorreo());
        dto.setTelefono(empleado.getTelefono());
        dto.setFechaNacimiento(empleado.getFechaNacimiento());

        // Convertir rol a DTO (sin la colección de empleados)
        if (empleado.getRol() != null) {
            PersonaEmpleadoDTO.RolDTO rolDTO = new PersonaEmpleadoDTO.RolDTO();
            rolDTO.setIdRol(empleado.getRol().getIdRoles()); // ⭐ Corregido: getIdRoles()
            rolDTO.setNombreRol(empleado.getRol().getNombreRol());
            dto.setRol(rolDTO);
        }

        // IDs de relaciones opcionales
        if (empleado.getSalaLactancia() != null) {
            // ⭐ Corregido: getIdLactario() y convertir Long a Integer
            dto.setSalaLactanciaId(empleado.getSalaLactancia().getIdLactario().intValue());
        }
        if (empleado.getHorarioEmpleado() != null) {
            dto.setHorarioEmpleadoId(empleado.getHorarioEmpleado().getIdHorarioEmpleado());
        }
        if (empleado.getDiasLaborablesEmpleado() != null) {
            dto.setDiasLaborablesEmpleadoId(empleado.getDiasLaborablesEmpleado().getIdDiaLaborableEmpleado());
        }
        return dto;
    }

    @PutMapping("/{id}/cambiar-password")
    public ResponseEntity<?> cambiarPassword(
            @PathVariable("id") Integer id,
            @RequestBody CambioPasswordDTO dto) {

        try {
            PersonaEmpleado empleado = empleadoService.obtenerPorId(id);

            if (!passwordEncoder.matches(dto.getPasswordActual(), empleado.getPassword())) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("La contraseña actual es incorrecta");
            }
            String passwordError = PasswordValidator.validatePassword(dto.getPasswordNueva());
            if (passwordError != null) {
                return ResponseEntity.badRequest().body(passwordError);
            }

            empleado.setPassword(passwordEncoder.encode(dto.getPasswordNueva()));
            empleadoService.actualizar(id, empleado);

            return ResponseEntity.noContent().build();

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}/cambiar-lactario")
    public ResponseEntity<?> cambiarLactario(
            @PathVariable("id") Integer id,
            @RequestBody PersonaEmpleadoDTO dto) {

        try {
            PersonaEmpleado empleado = empleadoService.obtenerPorId(id);

            if (dto.getSalaLactanciaId() == 0 || dto.getSalaLactanciaId() == null) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("La sala de lactancia no puede ser nula");
            }
            Sala_Lactancia salaLactancia = salaLactanciaService.findById(dto.getSalaLactanciaId().longValue());
            if (salaLactancia == null) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("La sala de lactancia no existe");
            }
            empleado.setSalaLactancia(salaLactancia);
            empleadoService.actualizar(id, empleado);

            return ResponseEntity.noContent().build();

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}/cambiar-imagen")
    public ResponseEntity<?> cambiarImagen(
            @PathVariable("id") Integer id,
            @RequestBody CambioImgEmpleadoDTO dto) {

        try {
            PersonaEmpleado empleado = empleadoService.obtenerPorId(id);
            empleado.setPerfilEmpleadoImg(dto.getPerfilEmpleadoImg());
            System.out.println("Empleado actualizado " + empleado);
            empleadoService.actualizar(id, empleado);

            return ResponseEntity.noContent().build();

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}