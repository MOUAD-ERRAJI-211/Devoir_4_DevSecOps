package ma.inpt.registry.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.web.ApiLocaleResolver;
import ma.inpt.registry.web.ApiVersion;
import ma.inpt.registry.web.ApiVersionFilter;
import ma.inpt.registry.web.CompressionFilter;
import ma.inpt.registry.web.CsvHttpMessageConverter;
import ma.inpt.registry.web.Formats;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.web.filter.ShallowEtagHeaderFilter;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration web du Devoir 3 : CORS, negociation de contenu, filtres (compression, version, ETag),
 * langue de l'API.
 * <p>
 * Ordre des filtres (du plus externe au plus interne) :
 * compression -> version (/v1, /v2) -> ETag -> Spring MVC. La compression est la derniere chose faite
 * sur la reponse : l'ETag est calcule sur le contenu non compresse (ETag faible, W/"...").
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** Origines (sites web) autorisees a appeler l'API depuis un navigateur, separees par des virgules. */
    @Value("${app.cors.allowed-origins}")
    private String[] allowedOrigins;

    // ------------------------------------------------------------------ CORS

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "HEAD", "POST", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("Content-Type", "Accept", "Accept-Language", ApiVersion.HEADER,
                        "If-None-Match", "If-Modified-Since")
                // en-tetes de reponse lisibles par le JavaScript du site client
                .exposedHeaders("ETag", "Last-Modified", "Link", "X-Total-Count", "Location",
                        "Content-Language", ApiVersion.HEADER)
                .allowCredentials(false)
                .maxAge(3600);
    }

    // ---------------------------------------------------- negociation de contenu

    /**
     * Le format est choisi par l'en-tete Accept (avec coefficients q, ex.
     * {@code Accept: text/csv;q=0.5, application/xml;q=0.9}) ou par {@code ?format=json|xml|csv}.
     * Sans preference (ou Accept: *&#47;*) : JSON.
     */
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer.favorParameter(true)
                .parameterName("format")
                .mediaType("json", MediaType.APPLICATION_JSON)
                .mediaType("xml", MediaType.APPLICATION_XML)
                .mediaType("csv", Formats.CSV_TYPE)
                .defaultContentType(MediaType.APPLICATION_JSON, MediaType.ALL);
    }

    /** Ajoute le convertisseur CSV aux convertisseurs JSON et XML de Spring Boot. */
    @Override
    public void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
        builder.addCustomConverter(new CsvHttpMessageConverter());
    }

    // ------------------------------------------------------------- version

    /** Une version inconnue dans l'en-tete API-Version -> 400 PARAMS_NOT_VALID (message traduit). */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                Object invalid = request.getAttribute(ApiVersion.class.getName() + ".invalid");
                if (invalid != null) {
                    throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.version.unsupported", invalid, "1, 2");
                }
                return true;
            }
        });
    }

    // ------------------------------------------------------------- langue

    /** Remplace le resolveur de Spring Boot : ?lang= puis Accept-Language, francais ou anglais. */
    @Bean
    public LocaleResolver localeResolver() {
        return new ApiLocaleResolver();
    }

    // ------------------------------------------------------------- filtres

    @Bean
    public FilterRegistrationBean<CompressionFilter> compressionFilter() {
        FilterRegistrationBean<CompressionFilter> reg = new FilterRegistrationBean<>(new CompressionFilter());
        reg.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return reg;
    }

    @Bean
    public FilterRegistrationBean<ApiVersionFilter> apiVersionFilter() {
        FilterRegistrationBean<ApiVersionFilter> reg = new FilterRegistrationBean<>(new ApiVersionFilter());
        reg.setOrder(Ordered.HIGHEST_PRECEDENCE + 20);
        return reg;
    }

    /**
     * ETag calcule sur le corps de chaque reponse GET 200 ; si le client renvoie le meme ETag dans
     * If-None-Match, la reponse est remplacee par 304 Not Modified, sans corps.
     */
    @Bean
    public FilterRegistrationBean<ShallowEtagHeaderFilter> etagFilter() {
        ShallowEtagHeaderFilter filter = new ShallowEtagHeaderFilter() {
            @Override
            protected boolean shouldNotFilter(HttpServletRequest request) {
                String path = request.getRequestURI().substring(request.getContextPath().length());
                return path.startsWith("/graphql") || request.getHeader("Upgrade") != null;
            }
        };
        filter.setWriteWeakETag(true);
        FilterRegistrationBean<ShallowEtagHeaderFilter> reg = new FilterRegistrationBean<>(filter);
        reg.setOrder(Ordered.HIGHEST_PRECEDENCE + 30);
        return reg;
    }
}
