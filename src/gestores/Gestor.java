package gestores;

import dominio.EventoSismico;
import ui.VentanaEventos;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;

public class Gestor {

    // Se mantiene como atributo, pero no se usa en este caso de uso.
    private List<EventoSismico> listaEventos;

    public void opcRegistrarResultadoDeRevisionManual(VentanaEventos ventana) {
        // 🟢 MODIFICADO: Llama a buscarEventosSismicos, que ahora devuelve List<EventoSismico>
        List<EventoSismico> eventosSismicosAutoDetectados = this.buscarEventosSismicos();

        // 🟢 MODIFICADO: Pasa la lista de objetos EventoSismico directamente a la ventana
        ventana.mostrarEventosEncontrados(eventosSismicosAutoDetectados);
    }

    // 🟢 MODIFICADO: El tipo de retorno es ahora List<EventoSismico>
    private List<EventoSismico> buscarEventosSismicos() {
        // Lista para almacenar los objetos de Dominio filtrados
        List<EventoSismico> eventosFiltrados = new ArrayList<>();

        List<EventoSismico> todosLosEventos = EventoSismico.obtenerTodos();

        // 1. Armar el loop y filtrar en el dominio
        for (EventoSismico evento : todosLosEventos) {
            if (evento.estaAutoDetectado()) {
                eventosFiltrados.add(evento); // 🟢 Almacena el objeto completo
            }
        }

        // 2. ORDENAR LA LISTA DE OBJETOS DE DOMINIO
        eventosFiltrados = ordenarEventosSismicos(eventosFiltrados);

        // 🛑 Eliminamos el paso de transformación a Object[]

        return eventosFiltrados; // 🟢 Retorna los objetos de dominio ordenados
    }

    public List<EventoSismico> ordenarEventosSismicos(List<EventoSismico> eventos) {
        // Ordena por fechaHoraOcurrencia ascendente
        Collections.sort(eventos, Comparator.comparing(EventoSismico::getFechaHoraOcurrencia));
        return eventos;
    }

    /* ... otros métodos comentados ... */

}