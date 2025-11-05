package dominio;

public class TipoDato {
    private String denominacion;
    private double valorUmbral;
    private String nombreUnidadMedida;

    public TipoDato(String denominacion, double valorUmbral, String nombreUnidadMedida) {
        this.denominacion = denominacion;
        this.valorUmbral = valorUmbral;
        this.nombreUnidadMedida = nombreUnidadMedida;
    }

    public String getDenominacion() {
        return denominacion;
    }

    public double getValorUmbral() {
        return valorUmbral;
    }

    public String getNombreUnidadMedida() {
        return nombreUnidadMedida;
    }

    //aca falta un metodo get datos!! ____________________________________________
}
