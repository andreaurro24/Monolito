// MODULAR MONOLITH: Punto de entrada del sistema universitario.
// Un solo JAR desplegable que contiene 3 módulos bien delimitados.
// Cada módulo expone su API pública a través de interfaces en api/,
// manteniendo su implementación privada en internal/.
//
// Está en el paquete raíz com.universidad.sistema para que el
// auto-scan de Spring Boot (@SpringBootApplication, @EnableJpaRepositories)
// encuentre todos los componentes y repositorios de los 3 módulos.
package com.universidad.sistema;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SistemaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SistemaApplication.class, args);
    }
}
