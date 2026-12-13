package com.example.museopaleon.model;

public class Icnofosil extends Fosil {

    private String tipoRastro;
    private double largoMuestra; // en cm

    public Icnofosil() {
        super();
    }

    public Icnofosil(String idCatalogo, String especie, int antiguedad, double peso,
                     Paleontologo paleontologo, String estado,
                     String tipoRastro, double largoMuestra) {
        super(idCatalogo, especie, antiguedad, peso, paleontologo, estado);
        this.tipoRastro = tipoRastro;
        this.largoMuestra = largoMuestra;
    }

    @Override
    public String getTipoFosil() {
        return "Icnofosil";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Rastro: " + tipoRastro + " (" + largoMuestra + " cm)";
    }

    @Override
    public double calcularSeguroConservacion() {
        return (peso * 700) + (antiguedad * 500) + (largoMuestra * 350);
    }

    public String getTipoRastro() {
        return tipoRastro;
    }

    public void setTipoRastro(String tipoRastro) {
        this.tipoRastro = tipoRastro;
    }

    public double getLargoMuestra() {
        return largoMuestra;
    }

    public void setLargoMuestra(double largoMuestra) {
        this.largoMuestra = largoMuestra;
    }
}
