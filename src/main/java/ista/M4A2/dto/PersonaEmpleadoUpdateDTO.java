package ista.M4A2.dto;

import java.time.LocalDate;

public class PersonaEmpleadoUpdateDTO {

    private String perfilEmpleadoImg;
    private String cedula;
    private String primerNombre;
    private String segundoNombre;
    private String primerApellido;
    private String segundoApellido;
    private String correo;
    private String telefono;
    private LocalDate fechaNacimiento;

    private Integer rolId;
    private Integer salaLactanciaId;
    private Integer horarioEmpleadoId;
    private Integer diasLaborablesEmpleadoId;

    private String password;

	public String getPerfilEmpleadoImg() {
		return perfilEmpleadoImg;
	}

	public void setPerfilEmpleadoImg(String perfilEmpleadoImg) {
		this.perfilEmpleadoImg = perfilEmpleadoImg;
	}

	public String getCedula() {
		return cedula;
	}

	public void setCedula(String cedula) {
		this.cedula = cedula;
	}

	public String getPrimerNombre() {
		return primerNombre;
	}

	public void setPrimerNombre(String primerNombre) {
		this.primerNombre = primerNombre;
	}

	public String getSegundoNombre() {
		return segundoNombre;
	}

	public void setSegundoNombre(String segundoNombre) {
		this.segundoNombre = segundoNombre;
	}

	public String getPrimerApellido() {
		return primerApellido;
	}

	public void setPrimerApellido(String primerApellido) {
		this.primerApellido = primerApellido;
	}

	public String getSegundoApellido() {
		return segundoApellido;
	}

	public void setSegundoApellido(String segundoApellido) {
		this.segundoApellido = segundoApellido;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public LocalDate getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(LocalDate fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	public Integer getRolId() {
		return rolId;
	}

	public void setRolId(Integer rolId) {
		this.rolId = rolId;
	}

	public Integer getSalaLactanciaId() {
		return salaLactanciaId;
	}

	public void setSalaLactanciaId(Integer salaLactanciaId) {
		this.salaLactanciaId = salaLactanciaId;
	}

	public Integer getHorarioEmpleadoId() {
		return horarioEmpleadoId;
	}

	public void setHorarioEmpleadoId(Integer horarioEmpleadoId) {
		this.horarioEmpleadoId = horarioEmpleadoId;
	}

	public Integer getDiasLaborablesEmpleadoId() {
		return diasLaborablesEmpleadoId;
	}

	public void setDiasLaborablesEmpleadoId(Integer diasLaborablesEmpleadoId) {
		this.diasLaborablesEmpleadoId = diasLaborablesEmpleadoId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
    
}