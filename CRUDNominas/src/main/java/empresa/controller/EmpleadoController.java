package empresa.controller;

import empresa.model.Empleado;
import empresa.service.EmpleadoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.SQLException;

/**
 * Controlador de Spring MVC (la <b>C</b> de MVC) para la gestión de empleados.
 *
 * <p>Genera páginas HTML con Thymeleaf. La versión JSON de las mismas operaciones está en
 * {@link EmpleadoRestController}.</p>
 *
 * <p>Sustituye a {@code FrontController}, {@code ComandoFactory} y a los
 * comandos de la versión anterior. El {@code DispatcherServlet} de Spring recibe
 * las peticiones y llama al método cuya anotación ({@code @GetMapping} o
 * {@code @PostMapping}) coincide con la URL y el método HTTP. Cada método:</p>
 * <ol>
 *   <li>recibe los datos de la petición (parámetros, ruta o formulario),</li>
 *   <li>llama a la capa de servicio ({@link EmpleadoService}),</li>
 *   <li>deja los datos que necesita la vista en el {@link Model}, y</li>
 *   <li>devuelve el nombre de la vista (plantilla Thymeleaf de
 *       {@code src/main/resources/templates}, sin extensión) o una redirección.</li>
 * </ol>
 * <p>Los errores no se tratan aquí: los gestiona {@link GestorErrores}.</p>
 *
 * <p>Rutas (todas bajo {@code /empleados}):</p>
 * <ul>
 *   <li>{@code GET /empleados}: listado</li>
 *   <li>{@code GET /empleados/resultados}: resultados de la búsqueda</li>
 *   <li>{@code GET /empleados/salario?dni=}: salario de un empleado</li>
 *   <li>{@code GET /empleados/nuevo} y {@code POST /empleados}: alta</li>
 *   <li>{@code GET /empleados/{dni}/editar} y {@code POST /empleados/actualizar}: modificación</li>
 * </ul>
 *
 * @author Adrián Acevedo Reinoso
 */
@Controller
@RequestMapping("/empleados")
public class EmpleadoController {

    /**
     * Fachada con las operaciones de negocio, inyectada por Spring.
     */
    private final EmpleadoService servicio;

    /**
     * Crea el controlador; Spring inyecta el servicio.
     *
     * @param servicio servicio con las operaciones de negocio
     */
    public EmpleadoController(EmpleadoService servicio) {
        this.servicio = servicio;
    }

    // ------------------------------------------------------------------
    // Consultas (GET)
    // ------------------------------------------------------------------

    /**
     * Muestra todos los empleados, ordenados por DNI.
     * Atributo para la vista: {@code empleados} (lista de {@link Empleado}).
     *
     * @param model modelo donde se dejan los datos para la vista
     * @return la vista {@code listado}
     * @throws SQLException si ocurre un error de base de datos
     */
    @GetMapping
    public String listar(Model model) throws SQLException {
        model.addAttribute("empleados", servicio.listar());
        return "listado";
    }

    /**
     * Busca empleados combinando filtros opcionales: los que no se rellenan no
     * se aplican. Atributo para la vista: {@code empleados} (puede estar vacío).
     *
     * @param nombre    parte del nombre (opcional)
     * @param dni       parte del DNI (opcional)
     * @param sexo      "M" o "F" (opcional)
     * @param categoria categoría exacta (opcional)
     * @param anyos     años exactos (opcional)
     * @param model     modelo donde se dejan los datos para la vista
     * @return la vista {@code resultados}
     * @throws SQLException si ocurre un error de base de datos
     */
    @GetMapping("/resultados")
    public String buscar(@RequestParam(name = "nombre", required = false) String nombre,
                         @RequestParam(name = "dni", required = false) String dni,
                         @RequestParam(name = "sexo", required = false) String sexo,
                         @RequestParam(name = "categoria", required = false) Integer categoria,
                         @RequestParam(name = "anyos", required = false) Integer anyos,
                         Model model) throws SQLException {
        model.addAttribute("empleados", servicio.buscar(nombre, dni, sexo, categoria, anyos));
        return "resultados";
    }

    /**
     * Muestra el salario de un empleado. Atributos para la vista:
     * {@code empleado} (o {@code null} si no existe) y, si existe, {@code sueldo}.
     *
     * @param dni   DNI del empleado
     * @param model modelo donde se dejan los datos para la vista
     * @return la vista {@code salario}
     * @throws SQLException si ocurre un error de base de datos
     */
    @GetMapping("/salario")
    public String salario(@RequestParam("dni") String dni, Model model) throws SQLException {
        Empleado emp = servicio.buscarPorDni(dni);
        model.addAttribute("empleado", emp);
        if (emp != null) {
            model.addAttribute("sueldo", servicio.sueldoDe(dni));
        }
        return "salario";
    }

    // ------------------------------------------------------------------
    // Alta
    // ------------------------------------------------------------------

    /**
     * Muestra el formulario de alta con un {@link EmpleadoForm} vacío. Spring lo
     * necesita en el modelo para pintar los campos del formulario.
     *
     * @param model modelo donde se deja el formulario vacío
     * @return la vista {@code crear}
     */
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("empleadoForm", new EmpleadoForm());
        return "crear";
    }

    /**
     * Da de alta un empleado con los datos del formulario. Si los datos no son
     * válidos, vuelve al formulario mostrando los errores junto a cada campo.
     * Si todo va bien, redirige a la página de mensaje (patrón
     * <i>Post-Redirect-Get</i>) para que recargar la página no repita el alta.
     *
     * @param form   datos del formulario, ya rellenados y validados por Spring
     * @param result resultado de la validación (debe ir justo después del {@code @Valid})
     * @param flash  atributos que sobreviven a la redirección (el mensaje de éxito)
     * @return la vista {@code crear} si hay errores, o la redirección a la página de mensaje
     * @throws SQLException                             si ocurre un error de base de datos
     * @throws empresa.exceptions.ReglaNegocioException si ya existe un empleado con ese DNI
     */
    @PostMapping
    public String crear(@Valid @ModelAttribute("empleadoForm") EmpleadoForm form,
                        BindingResult result,
                        RedirectAttributes flash) throws SQLException {
        if (result.hasErrors()) {
            return "crear";
        }
        servicio.crear(form.toEmpleado());
        flash.addFlashAttribute("mensaje",
                "Empleado creado correctamente. Su sueldo se ha calculado automáticamente.");
        return "redirect:/empleados/mensaje";
    }

    // ------------------------------------------------------------------
    // Modificación
    // ------------------------------------------------------------------

    /**
     * Muestra el formulario de modificación con los datos actuales del
     * empleado. Si no existe, la vista muestra que no se ha encontrado.
     * Atributos para la vista: {@code empleadoForm} y {@code sueldo} (solo
     * si el empleado existe).
     *
     * @param dni   DNI del empleado a modificar (variable de la ruta)
     * @param model modelo donde se dejan los datos para la vista
     * @return la vista {@code editar}
     * @throws SQLException si ocurre un error de base de datos
     */
    @GetMapping("/{dni}/editar")
    public String editar(@PathVariable("dni") String dni, Model model) throws SQLException {
        Empleado emp = servicio.buscarPorDni(dni);
        if (emp != null) {
            model.addAttribute("empleadoForm", EmpleadoForm.desde(emp));
            model.addAttribute("sueldo", servicio.sueldoDe(dni));
        }
        return "editar";
    }

    /**
     * Modifica un empleado con los datos del formulario y recalcula su sueldo.
     * Si los datos no son válidos, vuelve al formulario con los errores; si
     * todo va bien, redirige a la página de mensaje (Post-Redirect-Get).
     *
     * @param form   datos del formulario, ya rellenados y validados por Spring
     * @param result resultado de la validación (debe ir justo después del {@code @Valid})
     * @param model  modelo, para volver a mostrar el sueldo si hay errores
     * @param flash  atributos que sobreviven a la redirección (el mensaje de éxito)
     * @return la vista {@code editar} si hay errores, o la redirección a la página de mensaje
     * @throws SQLException                             si ocurre un error de base de datos
     * @throws empresa.exceptions.ReglaNegocioException si no existe el empleado
     */
    @PostMapping("/actualizar")
    public String actualizar(@Valid @ModelAttribute("empleadoForm") EmpleadoForm form,
                             BindingResult result,
                             Model model,
                             RedirectAttributes flash) throws SQLException {
        if (result.hasErrors()) {
            model.addAttribute("sueldo", servicio.sueldoDe(form.getDni()));
            return "editar";
        }
        servicio.actualizar(form.toEmpleado());
        flash.addFlashAttribute("mensaje",
                "Empleado actualizado correctamente. Su sueldo se ha recalculado.");
        return "redirect:/empleados/mensaje";
    }

    /**
     * Página de "operación realizada" a la que se llega tras una redirección.
     * El texto lo trae el atributo flash {@code mensaje}.
     *
     * @return la vista {@code mensaje}
     */
    @GetMapping("/mensaje")
    public String mensaje() {
        return "mensaje";
    }
}
