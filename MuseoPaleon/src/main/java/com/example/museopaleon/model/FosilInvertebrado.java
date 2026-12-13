package com.example.museopaleon.model;

public class FosilInvertebrado extends Fosil {

    private String tipoFosilizacion;
    private String calidadDetalle;

    public FosilInvertebrado() {
        super();
    }

    public FosilInvertebrado(String idCatalogo, String especie, int antiguedad, double peso,
                             Paleontologo paleontologo, String estado,
                             String tipoFosilizacion, String calidadDetalle) {
        super(idCatalogo, especie, antiguedad, peso, paleontologo, estado);
        this.tipoFosilizacion = tipoFosilizacion;
        this.calidadDetalle = calidadDetalle;
    }

    @Override
    public String getTipoFosil() {
        return "Invertebrado";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Fosilización: " + tipoFosilizacion + " | Detalle: " + calidadDetalle;
    }

    @Override
    public double calcularSeguroConservacion() {
        double base = (peso * 900) + (antiguedad * 650);
        if ("Alta".equalsIgnoreCase(calidadDetalle)) {
            return base * 1.40;
        } else if ("Media".equalsIgnoreCase(calidadDetalle)) {
            return base * 1.15;
        }
        return base;
    }

    public String getTipoFosilizacion() {
        return tipoFosilizacion;
    }

    public void setTipoFosilizacion(String tipoFosilizacion) {
        this.tipoFosilizacion = tipoFosilizacion;
    }

    public String getCalidadDetalle() {
        return calidadDetalle;
    }

    public void setCalidadDetalle(String calidadDetalle) {
        this.calidadDetalle = calidadDetalle;
    }
}