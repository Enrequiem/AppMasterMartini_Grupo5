package com.mastermartini.msproductos.config;

import com.mastermartini.msproductos.model.Producto;
import com.mastermartini.msproductos.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final ProductoRepository productoRepository;

    public DataLoader(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public void run(String... args) {
        if (productoRepository.count() > 0) {
            return;
        }

        List<Producto> productos = List.of(
                new Producto(null, "Margarina Gran Master Hoja", "Panadería y Pastelería",
                        "Margarina de hojaldre de origen italiano para masas de hoja, croissants, empanadas y palmeras.",
                        "Caja 10 kg", 42990, 50),
                new Producto(null, "Manteca Unigral", "Panadería y Pastelería",
                        "Manteca de origen vegetal para panadería y masas de horneo.",
                        "Caja 10 kg", 38990, 45),
                new Producto(null, "Crema Vegetal Bravo Crem Azucarada", "Panadería y Pastelería",
                        "Crema líquida UHT tipo chantilly para montar, decorar y rellenar.",
                        "Caja 12 x 1 L", 36990, 30),
                new Producto(null, "Crema Pastelera Instantánea Delice", "Panadería y Pastelería",
                        "Mezcla en polvo que se prepara en frío con agua o leche.",
                        "Bolsa 1 kg", 9990, 70),
                new Producto(null, "Chocolate Caravella Dark", "Chocolatería",
                        "Cobertura sucedánea para bañar, cubrir y rellenar.",
                        "Bolsa 1 kg", 11990, 60),
                new Producto(null, "Chocolate Ariba Discos 70%", "Chocolatería",
                        "Chocolate puro con cacao de Costa de Marfil, ideal para templado y bombonería.",
                        "Bolsa 1 kg", 18990, 40),
                new Producto(null, "Chocolate Ariba Zero Latto 60%", "Chocolatería",
                        "Chocolate libre de leche, soya y gluten. Apto para veganos.",
                        "Bolsa 1 kg", 19990, 25),
                new Producto(null, "Base Líquida UHT Blanca Martini Gelato", "Gelatería",
                        "Base completa ultra pasteurizada para helados artesanales. Sin gluten.",
                        "Caja 12 x 1 L", 45990, 20),
                new Producto(null, "Pasta de Avellana Martini Gelato", "Gelatería",
                        "Pasta concentrada para saborizar helados, sin colorantes artificiales.",
                        "Balde 3 kg", 52990, 15),
                new Producto(null, "Bravo Crem Cocina", "Food Service",
                        "Crema vegetal para cocinar: salsas, gratinados y quiches.",
                        "Caja 12 x 1 L", 32990, 35)
        );

        productoRepository.saveAll(productos);
    }
}
