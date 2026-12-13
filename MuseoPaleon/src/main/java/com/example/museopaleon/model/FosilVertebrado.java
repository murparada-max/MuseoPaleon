package com.example.museopaleon.model;

public class FosilVertebrado extends Fosil {

    private String tipoEstructura;
    private int porcentajeCompletitud;

    public FosilVertebrado() {
        super();
    }

    public FosilVertebrado(String idCatalogo, String especie, int antiguedad, double peso,
                           Paleontologo paleontologo, String estado,
                           String tipoEstructura, int porcentajeCompletitud) {
        super(idCatalogo, especie, antiguedad, peso, paleontologo, estado);
        this.tipoEstructura = tipoEstructura;
        this.porcentajeCompletitud = porcentajeCompletitud;
    }

    @Override
    public String getTipoFosil() {
        return "Vertebrado";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Estructura: " + tipoEstructura + " (" + porcentajeCompletitud + "% completo)";
    }

    @Override
    public double calcularSeguroConservacion() {
        // Base por peso y antigüedad + bono por completitud ósea
        double base = (peso * 1500) + (antiguedad * 800);
        return base * (1 + (porcentajeCompletitud / 100.0));
    }

    public String getTipoEstructura() {
        return tipoEstructura;
    }

    public void setTipoEstructura(String tipoEstructura) {
        this.tipoEstructura = tipoEstructura;
    }

    public int getPorcentajeCompletitud() {
        return porcentajeCompletitud;
    }

    public void setPorcentajeCompletitud(int porcentajeCompletitud) {
        this.porcentajeCompletitud = porcentajeCompletitud;
    }
}