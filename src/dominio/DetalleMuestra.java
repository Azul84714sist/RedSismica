package dominio;

public class DetalleMuestra {
    private double valor;
    private TipoDato tipoDato;  //esta es la part donde se refleja la relacion tipo tiene un tipo de dato

    //esta el constructor
    public DetalleMuestra(double valor, TipoDato tipoDato) {
        this.valor = valor;
        this.tipoDato = tipoDato;
    }

    //los gets
    public double getValor() {
        return valor;
    }
    public TipoDato getTipoDato() {
        return tipoDato;
    }

    //FALTA EL METODO +obtenerPorMuestraSismicaId() !!!!!!!!!!!!!!!!!!!!!!!!!!
}
