package empresa.exceptions;

/**
 * Regla de negocio incumplida: se trabaja con un empleado que no existe.
 *
 * <p>Hereda de {@link ReglaNegocioException}, así que la capa web HTML la sigue tratando igual; la
 * API REST la distingue para responder con el código HTTP {@code 404 Not Found}.</p>
 *
 * @author Adrián Acevedo Reinoso
 */
public class EmpleadoNoEncontradoException extends ReglaNegocioException {

    /**
     * Crea la excepción para un DNI inexistente.
     *
     * @param dni DNI que no se ha encontrado
     */
    public EmpleadoNoEncontradoException(String dni) {
        super("No existe ningún empleado con el DNI " + dni + ".");
    }
}
