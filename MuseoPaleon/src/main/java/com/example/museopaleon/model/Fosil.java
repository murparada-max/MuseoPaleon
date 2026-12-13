package com.example.museopaleon.model;

public abstract class Fosil implements Conservable {

    protected String idCatalogo;
    protected String especie;
    protected int antiguedad; // en millones de años
    protected double peso;    // en kg
    protected Paleontologo paleontologo;
    protected String estado;

    public Fosil() {
    }

    public Fosil(String idCatalogo, String especie, int antiguedad, double peso,
                 Paleontologo paleontologo, String estado) {
        this.idCatalogo = idCatalogo;
        this.especie = especie;
        this.antiguedad = antiguedad;
        this.peso = peso;
        this.paleontologo = paleontologo;
        this.estado = estado;
    }

    // Método abstracto que identifica el subtipo en BD y tabla
    public abstract String getTipoFosil();

    public String getIdCatalogo() {
        return idCatalogo;
    }

    public void setIdCatalogo(String idCatalogo) {
        this.idCatalogo = idCatalogo;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public int getAntiguedad() {
        return antiguedad;
    }

    public void setAntiguedad(int antiguedad) {
        this.antiguedad = antiguedad;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public Paleontologo getPaleontologo() {
        return paleontologo;
    }

    public void setPaleontologo(Paleontologo paleontologo) {
        this.paleontologo = paleontologo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Métodos auxiliares para que TableView lea directo las propiedades compuestas
    public String getNombrePaleontologo() {
        return paleontologo != null ? paleontologo.getNombreCompleto() : "Sin asignar";
    }

    public String getSeguroFormateado() {
        return String.format("$%,.0f", calcularSeguroConservacion());
    }
}
