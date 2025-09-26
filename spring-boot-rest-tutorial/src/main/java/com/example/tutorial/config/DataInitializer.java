package com.example.tutorial.config;

import com.example.tutorial.entity.Product;
import com.example.tutorial.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Inicializador de datos para poblar la base de datos con datos de prueba
 * 
 * CommandLineRunner permite ejecutar código después de que la aplicación se inicie.
 * Útil para:
 * - Insertar datos de prueba
 * - Verificar configuración
 * - Realizar tareas de inicialización
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final ProductRepository productRepository;

    @Autowired
    public DataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("Inicializando datos de prueba...");

        // Solo agregar datos si la base de datos está vacía
        if (productRepository.count() == 0) {
            insertSampleData();
            logger.info("Datos de prueba insertados exitosamente");
        } else {
            logger.info("Base de datos ya contiene datos, omitiendo inicialización");
        }
    }

    private void insertSampleData() {
        // Productos de electrónicos
        productRepository.save(new Product(
                "iPhone 15 Pro",
                "El último smartphone de Apple con chip A17 Pro",
                new BigDecimal("1199.99"),
                25
        ));

        productRepository.save(new Product(
                "Samsung Galaxy S24",
                "Smartphone Android con cámara de 200MP",
                new BigDecimal("899.99"),
                30
        ));

        productRepository.save(new Product(
                "MacBook Pro M3",
                "Laptop profesional con chip M3 de Apple",
                new BigDecimal("2499.99"),
                15
        ));

        // Productos de hogar
        productRepository.save(new Product(
                "Cafetera Nespresso",
                "Cafetera de cápsulas automática",
                new BigDecimal("199.99"),
                8  // Stock bajo para testing
        ));

        productRepository.save(new Product(
                "Aspiradora Robot",
                "Robot aspiradora con navegación inteligente",
                new BigDecimal("299.99"),
                12
        ));

        // Productos de deportes
        productRepository.save(new Product(
                "Bicicleta Montaña",
                "Bicicleta de montaña con suspensión completa",
                new BigDecimal("799.99"),
                20
        ));

        productRepository.save(new Product(
                "Zapatillas Running",
                "Zapatillas para correr con tecnología de amortiguación",
                new BigDecimal("149.99"),
                50
        ));

        // Productos con stock muy bajo para testing
        productRepository.save(new Product(
                "Auriculares Premium",
                "Auriculares inalámbricos con cancelación de ruido",
                new BigDecimal("349.99"),
                5  // Stock bajo
        ));

        productRepository.save(new Product(
                "Tablet Pro",
                "Tablet profesional con stylus incluido",
                new BigDecimal("599.99"),
                3  // Stock muy bajo
        ));

        productRepository.save(new Product(
                "Smartwatch",
                "Reloj inteligente con monitoreo de salud",
                new BigDecimal("249.99"),
                18
        ));

        logger.debug("Insertados {} productos de prueba", productRepository.count());
    }
}