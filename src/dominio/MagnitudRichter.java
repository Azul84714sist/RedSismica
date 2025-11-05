package dominio;

import java.util.ArrayList;
import java.util.List;

public class MagnitudRichter {
    private String nombre;
    private String descripcion;

    public MagnitudRichter(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

// CHE ESTO no me queda muy claro que funcion cumple pero aca esta lo que me imagino
    //que podria retornar
    public double obtenerMagnitudPorValor(double Magnitud){

    return Magnitud;
    }

//aca hay que implementar mas goroso pero al menos hice las listas donde agregar
    //las magnitudes pedidas hay que ver en el contexto del ejercio
    public List<MagnitudRichter> obtenerTodasLasMagnitudes(){
        List<MagnitudRichter> Magnitudes = new ArrayList<>();


        return Magnitudes;

    }
}
