package empresa.exceptions;

/**
 * Regla de negocio incumplida: se intenta dar de alta un empleado cuyo DNI ya existe.
 *
 * <p>Hereda de {@link ReglaNegocioException}, así que la capa web HTML la sigue tratando igual; la
 * API REST la distingue para responder con el código HTTP {@code 409 Conflict}.</p>
 *
 * @author Adrián Acevedo Reinoso
 */
public class EmpleadoDuplicadoException extends ReglaNegocioException {

    /**
     * Crea la excepción para un DNI repetido.
     *
     * @param dni DNI que ya existe en la base de datos
     */
    public EmpleadoDuplicadoException(String dni) {
        super("Ya existe un empleado con el DNI " + dni + ".");
    }
}
