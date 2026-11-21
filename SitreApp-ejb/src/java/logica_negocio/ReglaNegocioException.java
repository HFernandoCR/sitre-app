package logica_negocio;

@javax.ejb.ApplicationException(rollback = true)
public class ReglaNegocioException extends Exception {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
