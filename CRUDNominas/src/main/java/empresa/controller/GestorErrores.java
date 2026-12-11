package empresa.controller;

import empresa.exceptions.DatosNoCorrectosException;
import empresa.exceptions.ReglaNegocioException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.ui.Model;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.sql.SQLException;

/**
 * Gestión centralizada de errores de los controladores (sustituye al bloque
 * {@code try/catch} de {@code FrontController.procesar()}).
 *
 * <p>Cuando un método de un controlador lanza una excepción, Spring busca aquí
 * el método {@code @ExceptionHandler} de ese tipo, deja el mensaje en el
 * atributo {@code mensajeError} del modelo y muestra la plantilla {@code error.html}. Así los
 * controladores solo escriben el camino correcto y no repiten código de
 * errores.</p>
 *
 * <p>Solo atiende al controlador de páginas ({@link EmpleadoController}); los errores de la API REST
 * los traduce a JSON {@link GestorErroresRest}.</p>
 *
 * @author Adrián Acevedo Reinoso
 */
@ControllerAdvice(assignableTypes = EmpleadoController.class)
public class GestorErrores {

    /**
     * Registro (log) donde se escriben en la consola los errores inesperados.
     */
    private static final Log log = LogFactory.getLog(GestorErrores.class);

    /**
     * Se incumple una regla de negocio (DNI repetido, empleado inexistente...).
     *
     * @param e     excepción lanzada por la capa de servicio
     * @param model modelo donde se deja el mensaje
     * @return la plantilla {@code error}
     */
    @ExceptionHandler(ReglaNegocioException.class)
    public String reglaNegocio(ReglaNegocioException e, Model model) {
        return error(model, e.getMessage());
    }

    /**
     * Los datos de un empleado no son válidos y se saltaron la validación del
     * formulario (el constructor de {@code Empleado} es la última barrera).
     *
     * @param model modelo donde se deja el mensaje
     * @return la plantilla {@code error}
     */
    @ExceptionHandler(DatosNoCorrectosException.class)
    public String datosNoCorrectos(Model model) {
        return error(model, "Datos no correctos: revisa el DNI (9 caracteres), el sexo (M/F), "
                + "la categoría (1-10) y los años (0 o más).");
    }

    /**
     * Falta un parámetro obligatorio, o un parámetro numérico tiene un valor
     * que no se puede convertir a número.
     *
     * @param model modelo donde se deja el mensaje
     * @return la plantilla {@code error}
     */
    @ExceptionHandler({MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class})
    public String parametroNoValido(Model model) {
        return error(model, "Faltan datos o hay un campo numérico con un valor no válido.");
    }

    /**
     * Falla el acceso a la base de datos.
     *
     * @param e     excepción lanzada por los DAO
     * @param model modelo donde se deja el mensaje
     * @return la plantilla {@code error}
     */
    @ExceptionHandler(SQLException.class)
    public String baseDeDatos(SQLException e, Model model) {
        return error(model, "Error al acceder a la base de datos: " + e.getMessage());
    }

    /**
     * Cualquier otro error no previsto (un fallo de programación, por ejemplo).
     * Se escribe con su traza completa en la consola para poder localizarlo, y
     * al usuario se le muestra el tipo y el mensaje de la excepción. Los errores
     * HTTP de Spring (como un 400) se vuelven a lanzar para que los trate el
     * contenedor como siempre.
     *
     * @param e     excepción no prevista
     * @param model modelo donde se deja el mensaje
     * @return la plantilla {@code error}
     */
    @ExceptionHandler(RuntimeException.class)
    public String inesperado(RuntimeException e, Model model) {
        if (e instanceof ErrorResponse) {
            throw e;
        }
        log.error("Error inesperado en un controlador", e);
        return error(model, "Ha ocurrido un error inesperado: " + e);
    }

    /**
     * Deja el mensaje en el modelo y devuelve la vista de error.
     *
     * @param model   modelo donde se deja el mensaje
     * @param mensaje texto que verá el usuario
     * @return la plantilla {@code error}
     */
    private String error(Model model, String mensaje) {
        model.addAttribute("mensajeError", mensaje);
        return "error";
    }
}
