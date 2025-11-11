package estados;

public class AutoDetectado implements Estado {

    // 🔹 Atributo necesario para almacenar el nombre del estado
    private final String nombre = "autoDetectado";

    /**
     * Devuelve el nombre descriptivo del estado.
     */
    @Override
    public String getNombre() {
        return nombre;
    }

    /**
     * Pregunta si el estado actual es el que corresponde a un evento auto detectado.
     * Siempre devuelve true para esta clase, ya que ESTE es el estado de filtro.
     */
    @Override
    public boolean esAutoDetectado() {
        return true;
    }
}