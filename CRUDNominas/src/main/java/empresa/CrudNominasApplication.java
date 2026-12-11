package empresa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase de arranque de la aplicación Spring Boot.
 *
 * <p>{@code @SpringBootApplication} reúne tres anotaciones:</p>
 * <ul>
 *   <li>{@code @Configuration}: esta clase puede declarar beans.</li>
 *   <li>{@code @ComponentScan}: Spring busca {@code @Controller}, {@code @Service},
 *       {@code @Repository}... en este paquete ({@code empresa}) y en todos los de debajo.</li>
 *   <li>{@code @EnableAutoConfiguration}: Spring Boot configura solo, según las dependencias del
 *       {@code pom.xml}, el servidor Tomcat embebido, el {@code DispatcherServlet}, Thymeleaf,
 *       Jackson (JSON), el {@code DataSource} (HikariCP), el filtro UTF-8, etc.</li>
 * </ul>
 *
 * <p>Sustituye a {@code AppInitializer}, {@code RootConfig} y a casi toda {@code WebConfig} de la
 * versión anterior (Spring MVC "a pelo" desplegado como WAR en un Tomcat externo). Ahora la
 * aplicación se arranca con el método {@code main} o con {@code mvn spring-boot:run}.</p>
 *
 * @author Adrián Acevedo Reinoso
 */
@SpringBootApplication
public class CrudNominasApplication {

    /**
     * Punto de entrada de la aplicación: arranca el contexto de Spring y el Tomcat embebido
     * (por defecto en el puerto 8080).
     *
     * @param args argumentos de la línea de comandos (se pasan a Spring Boot)
     */
    public static void main(String[] args) {
        SpringApplication.run(CrudNominasApplication.class, args);
    }
}
