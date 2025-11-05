package dominio;

import java.time.LocalDateTime;
import java.util.List;

public class MuestraSismica {
    private LocalDateTime fechaHora;
    private List<DetalleMuestra> detalles;

    public MuestraSismica(LocalDateTime fechaHora, List<DetalleMuestra> detalles) {
        this.fechaHora = fechaHora;
        this.detalles = detalles;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    /* FALTAN ESTOS 3 METODOS
    public _____________ getDetalleMuestra() {
        return detalles;
    }

    public _____________ cargarDetallesMuestra() {
        return detalles;

    public _____________ obtenerPorSerieTemporal() {
        return detalles;



    */


}
