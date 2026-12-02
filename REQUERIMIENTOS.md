# DOCUMENTO DE REQUERIMIENTOS Y REGLAS DE NEGOCIO - PROYECTO LACTACARE

Este documento define la verdad absoluta sobre las validaciones, flujos y reglas que deben respetarse tanto en Backend (Spring Boot) como en Frontend (Android Kotlin).

## 1. REGLAS GLOBALES DE UX/UI Y ERRORES
- **Manejo de Espacios:** Se debe eliminar automáticamente cualquier espacio en blanco (`trim()`) al inicio o final en campos de Contraseña y Correo antes de enviar la petición.
- **Mensajes de Error:**
  - Login/Registro fallido: Usar mensajes cortos y amigables ("Usuario no encontrado", "Cedula ya registrada") en lugar de mostrar stack traces o mensajes largos del backend.
  - Validación de campos: Mostrar error en tiempo real o al pulsar confirmar, indicando exactamente qué campo falta.
- **Navegación:** Al iniciar sesión, siempre redirigir al HOME actualizado.

## 2. AUTENTICACIÓN (LOGIN)
### Reglas Generales
- **Validación de Rol Estricta:**
  - Si un PACIENTE intenta entrar en Login de MEDICO/ADMIN -> Error: "Rol incorrecto. Esta cuenta es de Paciente".
  - Si un MEDICO/ADMIN intenta entrar en Login de PACIENTE -> Error: "Rol incorrecto".
- **Google Auth:**
  - Si el correo no está registrado -> Error: "Usuario no encontrado" (Paciente) o "Correo no autorizado" (Médico/Admin).
  - Si el correo existe pero con otro rol -> Error: "Rol incorrecto".

### Recuperación de Contraseña
- **Restricción de Rol:** Un Admin NO puede solicitar cambio de contraseña desde la pantalla de Medico (y viceversa). Mostrar "Rol incorrecto".
- **Cuentas Google:** Si el usuario se registró originalmente con Google, al intentar recuperar contraseña mostrar: "Cuenta de Google detectada. Inicie sesión con el botón de Google".
- **Flujo:** Correo -> Código (validar error si es incorrecto) -> Nueva Contraseña (sin espacios, min 8 chars).

## 3. MÓDULO PACIENTE

### A. Registro de Paciente (Manual)
**Campos y Validaciones (Client-Side en Android):**
1. **Cédula:** Solo números. Algoritmo de validación de Cédula Ecuatoriana obligatorio.
2. **Nombres/Apellidos:** Solo letras. Primera letra mayúscula obligatoria (`capitalize`).
3. **Fecha Nacimiento:**
   - Widget de Calendario (Año/Mes/Dia).
   - Validación: Debe ser MAYOR de edad (>= 18 años).
   - Validación: No permitir fechas futuras ni el día actual.
4. **Correo:** Formato válido (Regex).
5. **Teléfono:** Solo números. Exactamente 10 dígitos.
6. **Discapacidad:** Opcional. Solo letras y números (sin caracteres especiales).
7. **Contraseña:** Min 8 caracteres. Al menos 1 Mayúscula. Sin espacios.
8. **UX:** Habilitación secuencial de campos.

### B. Registro de Paciente (Vía Google)
- **Extracción de Nombres:** Si la cuenta Google tiene nombres compuestos (Ej: "Juan Carlos Perez Lopez"), dividir correctamente:
  - Primer Nombre: Juan
  - Segundo Nombre: Carlos
  - Primer Apellido: Perez
  - Segundo Apellido: Lopez
- **Datos Faltantes:** Solicitar obligatoriamente: Cédula (validada), Teléfono, Fecha Nacimiento (validada >18).

### C. Home y Navegación
- **Header:** Mostrar Foto, Nombre Completo y Mensaje de Bienvenida.
- **Botón Refresh:** Necesario para recargar datos si la pantalla queda en blanco.
- **Chatbot:** No permitir enviar mensajes vacíos.

### D. Reservas (Lactario)
**Flujo Actualizado:**
1. Seleccionar Lactario -> Ver Mapa/Ubicación.
2. **NUEVO:** Seleccionar Cubículo (Filtrar solo los disponibles/Libres).
3. Seleccionar Fecha y Hora.
**Validaciones de Tiempo:**
- No permitir fechas pasadas.
- Si es el día actual, bloquear horas que ya pasaron (Ej: Si son las 10am, bloquear las 8am).
- Estados de Reserva: EN RESERVA (Pendiente), ANULADO (No asistió), ACTIVO (En uso), FINALIZADO.
- **Notificaciones:** Cargar en icono de campana al reservar. Notificar 10 min antes.

### E. Inventario (NUEVO)
- **Visualización:** Tarjetas con cantidad de leche. Filtros: Todo, Caducada, Refrigerada, Congelada, Retirada.
- **Acción Retirar:**
  - Solo permitido en estados: Refrigerada y Congelada.
  - Confirmación: Mostrar fecha, cantidad y estado antes de aceptar.
  - Actualizar lista tras retiro.
- **Origen de Datos:** La cantidad la ingresa el MÉDICO tras confirmar la cita.

## 4. MÓDULO MÉDICO Y ADMIN (Gestión de Cuentas)
- **Registro:** No se autoregistran. Son creados por otro Admin.
- **Primer Acceso (Correo de Bienvenida):**
  - Opción 1: Login con Google (Directo).
  - Opción 2: Login con Contraseña Temporal.
    - Flujo Obligatorio: Login -> Pantalla "Cambiar Contraseña Temporal".
    - Validar Contraseña Nueva: 8 chars, 1 Mayúscula, 1 Número, 1 Especial.
    - Error claro si la contraseña temporal ingresada es incorrecta.