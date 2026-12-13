package com.example.museopaleon.model;

public class Paleontologo {

    private String rut;
    private String nombreCompleto;
    private String especialidad;
    private String correoInstitucional;

    public Paleontologo() {
    }

    public Paleontologo(String rut, String nombreCompleto, String especialidad, String correoInstitucional) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.especialidad = especialidad;
        this.correoInstitucional = correoInstitucional;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getCorreoInstitucional() {
        return correoInstitucional;
    }

    public void setCorreoInstitucional(String correoInstitucional) {
        this.correoInstitucional = correoInstitucional;
    }

    // Se usa directamente para mostrar nombre y RUT en el ComboBox de JavaFX
    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}