package gestores;

import dominio.EventoSismico;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Gestor {

    public List<EventoSismico> ordenarEventosSismicos(List<EventoSismico> eventos) {
        // Ordena por fechaHoraOcurrencia ascendente
        Collections.sort(eventos, Comparator.comparing(EventoSismico::getFechaHoraOcurrencia));
        return eventos;
    }
    public void buscarDatosSismicos(EventoSismico evento) {
        evento.buscarDatosSismicos();
    }
    public void procesarSeleccion(EventoSismico eventoSeleccionado, int idAnalista) {
        eventoSeleccionado.bloquearEventoSismico(idAnalista);
    }



}
