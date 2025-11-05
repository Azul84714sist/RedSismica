package dominio;

import java.util.ArrayList; // Necesario para crear la lista (la implementación concreta)
import java.util.List;    // Necesario para definir el tipo de retorno

public class OrigenDeGeneracion {
    private String nombre;
    private String descripcion;

    public OrigenDeGeneracion(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    //aca tengo los 2 get de la clase
    public String getNombre() {
        return nombre;
    }
    public String getDescripcion() {
        return descripcion;
    }

    //aca tengo el metodo obtenerTodosLosOrigenes que devuleve una lista con elementos
    //del tipo OrigenDeGeneeracion esta lo basico la creacion,la creacion de la lista
    // y su retorno como obtener los datos esta a punto de verse???

    public List<OrigenDeGeneracion> obtenerTodosLosOrigenes(){
        List<OrigenDeGeneracion> listaOrigenes = new ArrayList<>();


        return listaOrigenes;

    }
    //esteEsElOtroMetodo que vamos a tener que meter pila para implementar
    public List<OrigenDeGeneracion> obtenerOrigenesPorNombre(){
        List<OrigenDeGeneracion> listaOrigenesNombre = new ArrayList<>();


        return listaOrigenesNombre;

    }
}
