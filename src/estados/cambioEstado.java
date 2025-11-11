package estados;

import java.time.LocalDateTime;

public class cambioEstado {

    private String nombreEstado;
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;

    public cambioEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
        this.fechaHoraInicio = LocalDateTime.now();
        this.fechaHoraFin = null;
    }

    public String getNombreEstado() { return nombreEstado; }
    public LocalDateTime getFechaHoraInicio() { return fechaHoraInicio; }
    public LocalDateTime getFechaHoraFin() { return fechaHoraFin; }

    public void setNombreEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
    }

    public void setFechaHoraInicio(LocalDateTime fechaHoraInicio) {
        this.fechaHoraInicio = fechaHoraInicio;
    }

    public void setFechaHoraFin(LocalDateTime fechaHoraFin) {
        this.fechaHoraFin = fechaHoraFin;
    }
    public void setFechaHoraFin() {
        this.fechaHoraFin = fechaHoraFin;
    }


    public void cerrarEstado() {
        this.fechaHoraFin = LocalDateTime.now();
    }
}
