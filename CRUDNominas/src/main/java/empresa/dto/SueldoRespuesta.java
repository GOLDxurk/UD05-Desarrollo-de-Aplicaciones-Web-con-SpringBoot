package empresa.dto;

/**
 * Objeto de transferencia (DTO) que viaja como JSON en la respuesta de
 * {@code GET /api/empleados/{dni}/sueldo}. Es un {@code record}: Jackson lo convierte en
 * {@code {"dni":"...","nombre":"...","sueldo":55000.0}}.
 *
 * @param dni    DNI del empleado
 * @param nombre nombre del empleado
 * @param sueldo sueldo guardado en la tabla de nóminas, en euros
 * @author Adrián Acevedo Reinoso
 */
public record SueldoRespuesta(String dni, String nombre, double sueldo) {
}
