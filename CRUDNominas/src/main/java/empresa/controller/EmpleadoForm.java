package empresa.controller;

import empresa.model.Empleado;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Objeto de formulario: transporta los datos que el usuario escribe en las
 * pantallas de alta y de modificación (sustituye a {@code Peticion.empleadoDe}). También es el
 * cuerpo JSON que recibe la API REST en el alta y la modificación
 * ({@code {"nombre":"Ana","dni":"12345678A","sexo":"F","categoria":3,"anyos":2}}).
 *
 * <p>Spring rellena sus campos con los parámetros del formulario y comprueba
 * las anotaciones de validación antes de entrar en el controlador. Las reglas
 * son las mismas que valida el constructor de {@link Empleado}: DNI de 9
 * caracteres, sexo M o F, categoría de 1 a 10 y años de 0 en adelante.
 * Cuando los datos son válidos se convierte en un {@link Empleado} con
 * {@link #toEmpleado()}.</p>
 *
 * @author Adrián Acevedo Reinoso
 */
public class EmpleadoForm {

    /**
     * Nombre del empleado (obligatorio).
     */
    @NotBlank(message = "El nombre es obligatorio.")
    private String nombre;

    /**
     * DNI del empleado: exactamente 9 caracteres.
     */
    @NotNull(message = "El DNI es obligatorio.")
    @Size(min = 9, max = 9, message = "El DNI debe tener 9 caracteres.")
    private String dni;

    /**
     * Sexo del empleado: "M" o "F".
     */
    @NotNull(message = "El sexo es obligatorio.")
    @Pattern(regexp = "[MF]", message = "El sexo debe ser M o F.")
    private String sexo;

    /**
     * Categoría laboral, de 1 a 10 ({@code Integer} para detectar un campo vacío).
     */
    @NotNull(message = "La categoría es obligatoria.")
    @Min(value = 1, message = "La categoría mínima es 1.")
    @Max(value = 10, message = "La categoría máxima es 10.")
    private Integer categoria;

    /**
     * Años de antigüedad, 0 o más.
     */
    @NotNull(message = "Los años son obligatorios.")
    @Min(value = 0, message = "Los años no pueden ser negativos.")
    private Integer anyos = 0;

    /**
     * Convierte el formulario, ya validado, en la entidad del modelo.
     *
     * @return el {@link Empleado} con los datos del formulario
     * @throws empresa.exceptions.DatosNoCorrectosException si los datos no
     *                                                      cumplieran las reglas del modelo (última barrera de validación)
     */
    public Empleado toEmpleado() {
        return new Empleado(nombre, dni, sexo.charAt(0), categoria, anyos);
    }

    /**
     * Crea el formulario a partir de un empleado, para rellenar la pantalla de
     * modificación con sus datos actuales.
     *
     * @param e empleado del que se copian los datos
     * @return el formulario con los datos del empleado
     */
    public static EmpleadoForm desde(Empleado e) {
        EmpleadoForm f = new EmpleadoForm();
        f.nombre = e.getNombre();
        f.dni = e.getDni();
        f.sexo = String.valueOf(e.getSexo());
        f.categoria = e.getCategoria();
        f.anyos = e.getAnyos();
        return f;
    }

    /**
     * Devuelve el nombre.
     *
     * @return el nombre escrito en el formulario
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre.
     *
     * @param nombre nombre del empleado
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve el DNI.
     *
     * @return el DNI escrito en el formulario
     */
    public String getDni() {
        return dni;
    }

    /**
     * Establece el DNI.
     *
     * @param dni DNI del empleado
     */
    public void setDni(String dni) {
        this.dni = dni;
    }

    /**
     * Devuelve el sexo.
     *
     * @return "M" o "F"
     */
    public String getSexo() {
        return sexo;
    }

    /**
     * Establece el sexo.
     *
     * @param sexo "M" o "F"
     */
    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    /**
     * Devuelve la categoría.
     *
     * @return la categoría, o {@code null} si no se ha rellenado
     */
    public Integer getCategoria() {
        return categoria;
    }

    /**
     * Establece la categoría.
     *
     * @param categoria categoría laboral (1-10)
     */
    public void setCategoria(Integer categoria) {
        this.categoria = categoria;
    }

    /**
     * Devuelve los años de antigüedad.
     *
     * @return los años, o {@code null} si no se han rellenado
     */
    public Integer getAnyos() {
        return anyos;
    }

    /**
     * Establece los años de antigüedad.
     *
     * @param anyos años trabajados (0 o más)
     */
    public void setAnyos(Integer anyos) {
        this.anyos = anyos;
    }
}
