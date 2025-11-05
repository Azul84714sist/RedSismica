package dominio;

public class ClasificacionSismo {
    private double kmProfundidadDesde;
    private double kmProfundidadHasta;
    private String nombre;

    public ClasificacionSismo(String nombre, double desde, double hasta) {
        this.nombre = nombre;
        this.kmProfundidadDesde = desde;
        this.kmProfundidadHasta = hasta;
    }

    public String getNombre() {
        return nombre;
    }
}//si decido agregar estos dos gets tengo que sacar esta llave
//yo los agregue pero despues los saque porque no estan escritos en la clase como tal
/*
    public double getKmProfundidadDesde() {
        return kmProfundidadDesde;
    }

    public double getKmProfundidadHasta() {
        return kmProfundidadHasta;
    }
}           */

