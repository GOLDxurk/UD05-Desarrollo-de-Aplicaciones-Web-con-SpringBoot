package empresa.controller;

import empresa.dto.SueldoRespuesta;
import empresa.exceptions.DatosNoCorrectosException;
import empresa.exceptions.EmpleadoNoEncontradoException;
import empresa.model.Empleado;
import empresa.service.EmpleadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.sql.SQLException;
import java.util.List;

/**
 * Servicio <b>REST</b> de empleados: la misma lógica de negocio que el controlador HTML
 * ({@link EmpleadoController}), pero la respuesta es <b>JSON</b> en lugar de una página.
 *
 * <p>{@code @RestController} equivale a {@code @Controller} + {@code @ResponseBody}: lo que devuelve
 * cada método no es el nombre de una vista, sino un objeto que Jackson convierte en JSON. Las peticiones
 * con cuerpo ({@code POST}, {@code PUT}) reciben JSON, que Spring convierte en un {@link EmpleadoForm}
 * y valida con {@code @Valid}. Los errores los traduce {@link GestorErroresRest} a códigos HTTP.</p>
 *
 * <p>Endpoints (todos bajo {@code /api/empleados}):</p>
 * <table>
 *   <caption>Rutas de la API</caption>
 *   <tr><th>Método</th><th>URL</th><th>Descripción</th><th>Respuestas</th></tr>
 *   <tr><td>GET</td><td>/api/empleados</td><td>Lista (con filtros opcionales)</td><td>200</td></tr>
 *   <tr><td>GET</td><td>/api/empleados/{dni}</td><td>Un empleado</td><td>200, 404</td></tr>
 *   <tr><td>GET</td><td>/api/empleados/{dni}/sueldo</td><td>Su sueldo</td><td>200, 404</td></tr>
 *   <tr><td>POST</td><td>/api/empleados</td><td>Alta</td><td>201, 400, 409</td></tr>
 *   <tr><td>PUT</td><td>/api/empleados/{dni}</td><td>Modificación</td><td>200, 400, 404</td></tr>
 * </table>
 *
 * @author Adrián Acevedo Reinoso
 */
@RestController
@RequestMapping("/api/empleados")
@Tag(name = "Empleados", description = "Consulta, alta y modificación de empleados y de sus nóminas")
public class EmpleadoRestController {

    /**
     * Capa de servicio con las operaciones de negocio, inyectada por Spring.
     */
    private final EmpleadoService servicio;

    /**
     * Crea el controlador; Spring inyecta el servicio.
     *
     * @param servicio servicio con las operaciones de negocio
     */
    public EmpleadoRestController(EmpleadoService servicio) {
        this.servicio = servicio;
    }

    /**
     * Devuelve los empleados en JSON, ordenados por DNI. Todos los filtros son opcionales y se
     * combinan con AND; sin ningún filtro devuelve todos los empleados.
     *
     * @param nombre    parte del nombre (opcional)
     * @param dni       parte del DNI (opcional)
     * @param sexo      "M" o "F" (opcional)
     * @param categoria categoría exacta (opcional)
     * @param anyos     años exactos (opcional)
     * @return {@code 200 OK} con un array JSON de empleados (vacío si no hay ninguno)
     * @throws SQLException si ocurre un error de base de datos
     */
    @GetMapping
    @Operation(summary = "Listar o buscar empleados",
            description = "Sin parámetros devuelve todos. Los filtros opcionales se combinan con AND.")
    public List<Empleado> listar(@RequestParam(name = "nombre", required = false) String nombre,
                                 @RequestParam(name = "dni", required = false) String dni,
                                 @RequestParam(name = "sexo", required = false) String sexo,
                                 @RequestParam(name = "categoria", required = false) Integer categoria,
                                 @RequestParam(name = "anyos", required = false) Integer anyos)
            throws SQLException {
        return servicio.buscar(nombre, dni, sexo, categoria, anyos);
    }

    /**
     * Devuelve un empleado por su DNI exacto.
     *
     * @param dni DNI del empleado (variable de la ruta)
     * @return {@code 200 OK} con el empleado en JSON
     * @throws EmpleadoNoEncontradoException si no existe (se traduce en {@code 404})
     * @throws SQLException                  si ocurre un error de base de datos
     */
    @GetMapping("/{dni}")
    @Operation(summary = "Consultar un empleado por DNI")
    public Empleado obtener(@PathVariable("dni") String dni) throws SQLException {
        return existente(dni);
    }

    /**
     * Devuelve el sueldo guardado de un empleado.
     *
     * @param dni DNI del empleado (variable de la ruta)
     * @return {@code 200 OK} con un {@link SueldoRespuesta}
     * @throws EmpleadoNoEncontradoException si no existe (se traduce en {@code 404})
     * @throws SQLException                  si ocurre un error de base de datos
     */
    @GetMapping("/{dni}/sueldo")
    @Operation(summary = "Consultar el sueldo de un empleado")
    public SueldoRespuesta sueldo(@PathVariable("dni") String dni) throws SQLException {
        Empleado emp = existente(dni);
        return new SueldoRespuesta(emp.getDni(), emp.getNombre(), servicio.sueldoDe(dni));
    }

    /**
     * Da de alta un empleado con los datos del cuerpo JSON y calcula su nómina. Si el JSON no
     * cumple las reglas de validación responde {@code 400}; si el DNI ya existe, {@code 409}.
     *
     * @param form datos del empleado recibidos en JSON y ya validados
     * @return {@code 201 Created} con la cabecera {@code Location} (URL del nuevo recurso) y el
     * empleado creado en el cuerpo
     * @throws SQLException si ocurre un error de base de datos
     */
    @PostMapping
    @Operation(summary = "Crear un empleado", description = "El sueldo se calcula automáticamente.")
    public ResponseEntity<Empleado> crear(@Valid @RequestBody EmpleadoForm form) throws SQLException {
        servicio.crear(form.toEmpleado());
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{dni}").buildAndExpand(form.getDni()).toUri();
        return ResponseEntity.created(ubicacion).body(servicio.buscarPorDni(form.getDni()));
    }

    /**
     * Modifica un empleado existente con los datos del cuerpo JSON y recalcula su sueldo. El DNI
     * de la URL y el del cuerpo tienen que coincidir.
     *
     * @param dni  DNI del empleado a modificar (variable de la ruta)
     * @param form nuevos datos del empleado, validados
     * @return {@code 200 OK} con el empleado ya modificado
     * @throws DatosNoCorrectosException     si el DNI de la URL y el del cuerpo no coinciden ({@code 400})
     * @throws EmpleadoNoEncontradoException si no existe (se traduce en {@code 404})
     * @throws SQLException                  si ocurre un error de base de datos
     */
    @PutMapping("/{dni}")
    @Operation(summary = "Modificar un empleado", description = "Recalcula el sueldo con la nueva categoría y años.")
    public Empleado actualizar(@PathVariable("dni") String dni,
                               @Valid @RequestBody EmpleadoForm form) throws SQLException {
        if (!dni.equals(form.getDni())) {
            throw new DatosNoCorrectosException("El DNI de la URL y el del cuerpo no coinciden.");
        }
        servicio.actualizar(form.toEmpleado());
        return servicio.buscarPorDni(dni);
    }

    /**
     * Busca un empleado y lanza {@link EmpleadoNoEncontradoException} si no existe.
     *
     * @param dni DNI del empleado
     * @return el empleado encontrado (nunca {@code null})
     * @throws EmpleadoNoEncontradoException si no existe ningún empleado con ese DNI
     * @throws SQLException                  si ocurre un error de base de datos
     */
    private Empleado existente(String dni) throws SQLException {
        Empleado emp = servicio.buscarPorDni(dni);
        if (emp == null) {
            throw new EmpleadoNoEncontradoException(dni);
        }
        return emp;
    }
}
