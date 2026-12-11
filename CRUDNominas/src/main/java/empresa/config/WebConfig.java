package empresa.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración personalizada de Spring MVC.
 *
 * <p>Con Spring Boot ya no hace falta {@code @EnableWebMvc} (de hecho, lo desactivaría la
 * autoconfiguración), ni declarar el {@code ViewResolver} (Thymeleaf busca las plantillas en
 * {@code src/main/resources/templates}) ni los recursos estáticos (Boot sirve
 * {@code src/main/resources/static}, donde está {@code css/estilos.css}). Solo queda declarar las URL
 * que muestran una vista sin lógica.</p>
 *
 * @author Adrián Acevedo Reinoso
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Declara las URL que solo muestran una plantilla y no necesitan ningún método de controlador.
     * La raíz {@code /} redirige al menú.
     *
     * @param registry registro donde se declaran estas rutas
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", "/menu");
        registry.addViewController("/menu").setViewName("menu");
        registry.addViewController("/empleados/buscar").setViewName("formBuscar");
        registry.addViewController("/empleados/consultar-salario").setViewName("formSalario");
    }
}
