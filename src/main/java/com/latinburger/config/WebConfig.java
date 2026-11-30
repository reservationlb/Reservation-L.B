package com.latinburger.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AutenticacionInterceptor autenticacionInterceptor;

    public WebConfig(AutenticacionInterceptor autenticacionInterceptor) {
        this.autenticacionInterceptor = autenticacionInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(autenticacionInterceptor)
                .addPathPatterns(
                        "/PanelClienteServlet", "/MisPedidosServlet", "/FacturaServlet",
                        "/DisponibilidadServlet", "/EventoServlet", "/DecoracionServlet",
                        "/ColorServlet", "/MenuServlet", "/ResumenServlet",
                        "/Admin*", "/Admin*/**", "/api/admin/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/Imagenes/**").addResourceLocations("classpath:/static/img/");
        registry.addResourceHandler("/JavaScript/**").addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/Css/**").addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/CssAdministrador/**").addResourceLocations("classpath:/static/css/administrador/");
    }
}
