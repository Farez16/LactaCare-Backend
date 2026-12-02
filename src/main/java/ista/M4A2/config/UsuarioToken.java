package ista.M4A2.config;

/**
 * Datos del usuario que vienen en el JWT. JwtAuthenticationFilter los guarda en los
 * "details" de la autenticación (el principal sigue siendo el correo).
 */
public record UsuarioToken(Long id, String tipo, String rol) {
}
