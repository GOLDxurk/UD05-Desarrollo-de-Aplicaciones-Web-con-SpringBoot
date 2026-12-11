package empresa.controller;

import empresa.exceptions.DatosNoCorrectosException;
import empresa.exceptions.EmpleadoDuplicadoException;
import empresa.exceptions.EmpleadoNoEncontradoException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestión centralizada de errores de la API REST: convierte las excepciones en respuestas JSON con el
 * código HTTP adecuado, siguiendo el formato estándar <b>Problem Details</b> (RFC 9457,
 * {@code application/problem+json}).
 *
 * <p>Es el equivalente REST de {@link GestorErrores}: aquel devuelve la página {@code error.html} y este
 * devuelve JSON. Cada uno solo actúa sobre su controlador gracias a {@code assignableTypes}. Al heredar de
 * {@link ResponseEntityExceptionHandler}, los errores típicos de Spring (JSON mal formado, método HTTP no
 * permitido, parámetro con tipo incorrecto...) también salen como JSON con su código correcto.</p>
 *
 * <table>
 *   <caption>Excepción y código HTTP</caption>
 *   <tr><th>Excepción</th><th>HTTP</th></tr>
 *   <tr><td>{@link EmpleadoNoEncontradoException}</td><td>404 Not Found</td></tr>
 *   <tr><td>{@link EmpleadoDuplicadoException}</td><td>409 Conflict</td></tr>
 *   <tr><td>{@link MethodArgumentNotValidException}, {@link DatosNoCorrectosException}</td><td>400 Bad Request</td></tr>
 *   <tr><td>{@link SQLException}</td><td>500 Internal Server Error</td></tr>
 * </table>
 *
 * @author Adrián Acevedo Reinoso
 */
@RestControllerAdvice(assignableTypes = EmpleadoRestController.class)
public class GestorErroresRest extends ResponseEntityExceptionHandler {

    /**
     * Registro (log) donde se escriben en la consola los errores de base de datos.
     */
    private static final Log log = LogFactory.getLog(GestorErroresRest.class);

    /**
     * El empleado pedido no existe.
     *
     * @param e excepción lanzada por el controlador
     * @return respuesta {@code 404} con el detalle del error
     */
    @ExceptionHandler(EmpleadoNoEncontradoException.class)
    public ProblemDetail noEncontrado(EmpleadoNoEncontradoException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Se intenta crear un empleado con un DNI que ya existe.
     *
     * @param e excepción lanzada por la capa de servicio
     * @return respuesta {@code 409} con el detalle del error
     */
    @ExceptionHandler(EmpleadoDuplicadoException.class)
    public ProblemDetail duplicado(EmpleadoDuplicadoException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    /**
     * Los datos no cumplen las reglas del modelo (última barrera de validación).
     *
     * @param e excepción lanzada al crear el {@code Empleado}
     * @return respuesta {@code 400} con el detalle del error
     */
    @ExceptionHandler(DatosNoCorrectosException.class)
    public ProblemDetail datosNoCorrectos(DatosNoCorrectosException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /**
     * Falla el acceso a la base de datos. El detalle se escribe en el log; al cliente no se le
     * entrega el mensaje interno de SQL.
     *
     * @param e excepción lanzada por los DAO
     * @return respuesta {@code 500} con un mensaje genérico
     */
    @ExceptionHandler(SQLException.class)
    public ProblemDetail baseDeDatos(SQLException e) {
        log.error("Error de base de datos en la API REST", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error al acceder a la base de datos.");
    }

    /**
     * El cuerpo JSON no pasa la validación ({@code @Valid}). Se amplía la respuesta estándar
     * con la propiedad {@code errores}, un mapa campo → mensaje, por ejemplo
     * {@code "errores": {"dni": "El DNI debe tener 9 caracteres."}}.
     *
     * @param ex      excepción con los errores de validación
     * @param headers cabeceras de la respuesta
     * @param status  código HTTP ({@code 400})
     * @param request petición actual
     * @return respuesta {@code 400} con el mapa de errores por campo
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> errores.putIfAbsent(fe.getField(), fe.getDefaultMessage()));

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Los datos enviados no son válidos.");
        problema.setProperty("errores", errores);
        return handleExceptionInternal(ex, problema, headers, status, request);
    }
}
