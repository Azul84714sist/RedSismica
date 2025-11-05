package dominio;
import java.time.LocalDateTime;
import java.util.List;

public class SerieTemporal {
    private boolean condicionAlarma;
    private double frecuenciaMuestreo;
    private LocalDateTime fechaHoraInicioRegistro;
    private LocalDateTime fechaHoraFinRegistro;
    //private List<MuestraSismica> muestras;

    public SerieTemporal(boolean condicionAlarma, double frecuenciaMuestreo,
                         LocalDateTime fechaHoraInicioRegistro, LocalDateTime fechaHoraFinRegistro,
                         List<MuestraSismica> muestras) {
        this.condicionAlarma = condicionAlarma;
        this.frecuenciaMuestreo = frecuenciaMuestreo;
        this.fechaHoraInicioRegistro = fechaHoraInicioRegistro;
        this.fechaHoraFinRegistro = fechaHoraFinRegistro;
        //this.muestras = muestras;
    }
    //ACA HAY BANDA DE COSAS POR HACER


}