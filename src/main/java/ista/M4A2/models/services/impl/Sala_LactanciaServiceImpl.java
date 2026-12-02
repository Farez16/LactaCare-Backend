package ista.M4A2.models.services.impl;

import ista.M4A2.models.dao.*;
import ista.M4A2.models.dto.SalaLactanciaDTO;
import ista.M4A2.models.entity.*;
import ista.M4A2.models.services.serv.ISala_LactanciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class Sala_LactanciaServiceImpl implements ISala_LactanciaService {
    
    @Autowired
    private Sala_LactanciaDao lactarioDao;
    
    @Autowired
    private ICubiculosDao cubiculosDao;
    
    @Autowired
    private HorariosSalaDao horariosSalaDao;
    
    @Autowired
    private DiasLaborablesSalaDao diasLaborablesSalaDao;
    
    @Override
    @Transactional(readOnly = true)
    public List<Sala_Lactancia> findAll() {
        List<Sala_Lactancia> salas = lactarioDao.findAll();
        
        // Inicializar SOLO lo necesario (sin tocar reservas de cubiculos)
        salas.forEach(sala -> {
            try {
                // Institucion
                if (sala.getInstitucion() != null) {
                    sala.getInstitucion().getIdInstitucion();
                    sala.getInstitucion().getNombreInstitucion();
                }
                
                // Horario
                if (sala.getHorarioSala() != null) {
                    sala.getHorarioSala().getIdHorarioSala();
                    sala.getHorarioSala().getHoraApertura();
                    sala.getHorarioSala().getHoraCierre();
                    sala.getHorarioSala().getHoraInicioDescanso();
                    sala.getHorarioSala().getHoraFinDescanso();
                }
                
                // Días Laborables
                if (sala.getDiasLaborablesSala() != null) {
                    sala.getDiasLaborablesSala().getIdDiaLaborableSala();
                    sala.getDiasLaborablesSala().getDiaLunes();
                    sala.getDiasLaborablesSala().getDiaMartes();
                    sala.getDiasLaborablesSala().getDiaMiercoles();
                    sala.getDiasLaborablesSala().getDiaJueves();
                    sala.getDiasLaborablesSala().getDiaViernes();
                    sala.getDiasLaborablesSala().getDiaSabado();
                    sala.getDiasLaborablesSala().getDiaDomingo();
                }
                
                // 🔥 Cubículos - SOLO datos básicos, NO tocar reservas
                if (sala.getCubiculos() != null) {
                    sala.getCubiculos().size(); // Forzar carga
                    sala.getCubiculos().forEach(cubiculo -> {
                        cubiculo.getId();
                        cubiculo.getNombreCb();
                        cubiculo.getEstadoCb();
                    });
                }
            } catch (Exception e) {
                System.err.println("⚠️ Error inicializando sala ID " + 
                    sala.getIdLactario() + ": " + e.getMessage());
            }
        });
        
        return salas;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Sala_Lactancia> findAllActive() {
        List<Sala_Lactancia> salas = lactarioDao.findAllActive();
        // Inicializar relaciones
        salas.forEach(this::initializeRelations);
        return salas;
    }
    
    @Override
    @Transactional
    public Sala_Lactancia save(Sala_Lactancia lactario) {
        if (lactario.getIdLactario() == null && lactario.getEstado() == null) {
            lactario.setEstado("ACTIVO");
        }
        return lactarioDao.save(lactario);
    }
    

    @Override
    @Transactional
    public Sala_Lactancia saveConCubiculos(Sala_Lactancia salaLactancia, int numeroCubiculos) {
        // Establecer estado ACTIVO por defecto
        if (salaLactancia.getIdLactario() == null && salaLactancia.getEstado() == null) {
            salaLactancia.setEstado("ACTIVO");
        }
        
        // 🔥 PASO 1: Guardar el horario PRIMERO
        if (salaLactancia.getHorarioSala() != null) {
            HorariosSala horario = salaLactancia.getHorarioSala();
            horario.setIdHorarioSala(null); // Forzar creación
            HorariosSala horarioGuardado = horariosSalaDao.save(horario);
            salaLactancia.setHorarioSala(horarioGuardado);
        }
        
        // 🔥 PASO 2: Guardar días laborables PRIMERO
        if (salaLactancia.getDiasLaborablesSala() != null) {
            DiasLaborablesSala dias = salaLactancia.getDiasLaborablesSala();
            dias.setIdDiaLaborableSala(null); // Forzar creación
            DiasLaborablesSala diasGuardados = diasLaborablesSalaDao.save(dias);
            salaLactancia.setDiasLaborablesSala(diasGuardados);
        }
        
        // 🔥 PASO 3: Guardar la sala
        Sala_Lactancia salaGuardada = lactarioDao.save(salaLactancia);
        
        // PASO 4: Crear cubículos
        if (numeroCubiculos > 0) {
            List<Cubiculos> cubiculosCreados = new ArrayList<>();
            
            for (int i = 1; i <= numeroCubiculos; i++) {
                Cubiculos cubiculo = new Cubiculos();
                cubiculo.setNombreCb("Cubículo " + i);
                cubiculo.setEstadoCb("DISPONIBLE");
                cubiculo.setSalaLactancia(salaGuardada);
                
                Cubiculos cubiculoGuardado = cubiculosDao.save(cubiculo);
                cubiculosCreados.add(cubiculoGuardado);
            }
            
            salaGuardada.setCubiculos(cubiculosCreados);
        }
        
        initializeRelations(salaGuardada);
        return salaGuardada;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Sala_Lactancia findById(Long id) {
        Sala_Lactancia sala = lactarioDao.findById(id).orElse(null);
        if (sala != null) {
            initializeRelations(sala);
        }
        return sala;
    }
    
    @Override
    @Transactional
    public void deleteById(Long id) {
        lactarioDao.deleteById(id);
    }
    
    @Override
    @Transactional
    public void softDeleteById(Long id) {
        Sala_Lactancia sala = lactarioDao.findById(id).orElse(null);
        if (sala != null) {
            sala.setEstado("INACTIVO");
            lactarioDao.save(sala);
        }
    }
    
    @Override
    @Transactional
    public void activateById(Long id) {
        Sala_Lactancia sala = lactarioDao.findById(id).orElse(null);
        if (sala != null) {
            sala.setEstado("ACTIVO");
            lactarioDao.save(sala);
        }
    }
    
    /**
     * Inicializa SOLO las relaciones necesarias, evitando lazy collections problemáticas
     */
    private void initializeRelations(Sala_Lactancia sala) {
        try {
            // Inicializar Institucion (SOLO campos simples)
            if (sala.getInstitucion() != null) {
                sala.getInstitucion().getIdInstitucion();
                sala.getInstitucion().getNombreInstitucion();
                // NO acceder a salas_lactancia de Institucion
            }
            
            // Inicializar Horario
            if (sala.getHorarioSala() != null) {
                sala.getHorarioSala().getIdHorarioSala();
                sala.getHorarioSala().getHoraApertura();
                sala.getHorarioSala().getHoraCierre();
                sala.getHorarioSala().getHoraInicioDescanso();
                sala.getHorarioSala().getHoraFinDescanso();
            }
            
            // Inicializar Días Laborables
            if (sala.getDiasLaborablesSala() != null) {
                sala.getDiasLaborablesSala().getIdDiaLaborableSala();
                sala.getDiasLaborablesSala().getDiaLunes();
                sala.getDiasLaborablesSala().getDiaMartes();
                sala.getDiasLaborablesSala().getDiaMiercoles();
                sala.getDiasLaborablesSala().getDiaJueves();
                sala.getDiasLaborablesSala().getDiaViernes();
                sala.getDiasLaborablesSala().getDiaSabado();
                sala.getDiasLaborablesSala().getDiaDomingo();
            }
            
            // Inicializar Cubículos
            if (sala.getCubiculos() != null) {
                sala.getCubiculos().size();
                sala.getCubiculos().forEach(cubiculo -> {
                    cubiculo.getId();
                    cubiculo.getNombreCb();
                    cubiculo.getEstadoCb();
                });
            }
        } catch (Exception e) {
            System.err.println("Error inicializando relaciones de sala ID " + 
                sala.getIdLactario() + ": " + e.getMessage());
        }
    }
    
    // ==========================================
    // === MÉTODO PARA DEVOLVER DTOs ===
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<SalaLactanciaDTO> findAllActiveDTO() {
        List<Sala_Lactancia> salas = lactarioDao.findAllActive();
        return salas.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    private SalaLactanciaDTO convertirADTO(Sala_Lactancia sala) {
        SalaLactanciaDTO dto = new SalaLactanciaDTO();

        // Datos básicos de la sala
        dto.setIdLactario(sala.getIdLactario());
        dto.setNombreCMedico(sala.getNombreCMedico());
        dto.setDireccionCMedico(sala.getDireccionCMedico());
        dto.setCorreoCMedico(sala.getCorreoCMedico());
        dto.setTelefonoCMedico(sala.getTelefonoCMedico());
        dto.setLatitudCMedico(sala.getLatitudCMedico());
        dto.setLongitudCMedico(sala.getLongitudCMedico());
        dto.setEstado(sala.getEstado());

        // Aplanar Horario
        if (sala.getHorarioSala() != null) {
            dto.setHoraApertura(sala.getHorarioSala().getHoraApertura());
            dto.setHoraCierre(sala.getHorarioSala().getHoraCierre());
        }

        // Aplanar Institución
        if (sala.getInstitucion() != null) {
            dto.setNombreInstitucion(sala.getInstitucion().getNombreInstitucion());
        }

        return dto;
    }
    
}