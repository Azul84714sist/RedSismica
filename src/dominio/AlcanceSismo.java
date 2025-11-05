package dominio;

public class AlcanceSismo {
    private String nombre;
    private String descripcion;

    //constructorEs el metodo especial que se llama al crear un nuevo objeto
    // (new AlcanceSismo(...)). Recibe dos argumentos.
    public AlcanceSismo(String nombre, String descripcion) {
        this.nombre = nombre; //Asignación: Asigna el valor del parámetro nombre (el que entra al constructor) al campo de la clase this.nombre.
        this.descripcion = descripcion; //el segundo le corresponde a la descripcion
    }
//que otros códigos accedan (lean) el valor del campo nombre y direccion.
    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
