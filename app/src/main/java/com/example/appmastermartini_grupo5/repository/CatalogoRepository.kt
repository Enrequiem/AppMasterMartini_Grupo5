package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.model.Curso

class CatalogoRepository {

    private val cursos = listOf(
        Curso(
            id = "templado_chocolate",
            categoria = "Chocolatería",
            categoriaProducto = "Chocolatería",
            titulo = "Templado de Chocolate Ariba",
            descripcionCorta = "Cómo lograr brillo y un quiebre perfecto en bombones y tabletas.",
            introduccion = "El templado o precristalización del chocolate Ariba busca ordenar los cristales " +
                    "de la manteca de cacao en su forma estable. Así se consigue un desmolde limpio, " +
                    "un brillo espejo que dura, sin vetas grises y con el quiebre sonoro que se espera " +
                    "en la bombonería fina.",
            youtubeVideoId = "v_WinlHRQt0",
            puntosClave = listOf(
                "Fundir el chocolate entre 45 °C y 50 °C para disolver todos los cristales sin quemarlo.",
                "Trabajar la cobertura entre 31 °C y 32 °C: se mantiene fluida y conserva los cristales estables.",
                "Un buen templado da brillo, facilita el desmolde y entrega un quiebre firme.",
                "Si no se templa, la grasa sube a la superficie y aparecen manchas grises.",
                "Evitar cualquier gota de agua: el chocolate se espesa y se pierde."
            )
        ),
        Curso(
            id = "torta_caravella",
            categoria = "Chocolatería",
            categoriaProducto = "Chocolatería",
            titulo = "Torta de chocolate y avellana con Caravella",
            descripcionCorta = "Receta paso a paso usando la línea Caravella Deco.",
            introduccion = "Caravella es la línea de coberturas de Master Martini para bañar, cubrir y rellenar. " +
                    "En este video se prepara una torta de chocolate y avellana con Caravella Deco, " +
                    "pensada para lograr terminaciones prolijas de forma rápida.",
            youtubeVideoId = "ZwOkabO177M",
            puntosClave = listOf(
                "Las coberturas sucedáneas como Caravella no necesitan templado: se derriten y se usan.",
                "Sirven para bañar, cubrir y rellenar tortas, galletas y bombones.",
                "Derretir en tandas cortas y revolver entre cada una para que no se queme.",
                "Guardar en un lugar fresco y seco, lejos de olores fuertes."
            )
        ),
        Curso(
            id = "crema_vegetal",
            categoria = "Pastelería de vitrina",
            categoriaProducto = "Panadería y Pastelería",
            titulo = "Montado de Crema Vegetal Decor Up",
            descripcionCorta = "Rendimiento y estabilidad para tortas y postres de vitrina.",
            introduccion = "Las cremas vegetales UHT de Master Martini están pensadas para aumentar varias veces " +
                    "su volumen, con una blancura pareja, textura suave y buena resistencia a soltar líquido, " +
                    "algo clave para los productos que pasan horas en la vitrina.",
            youtubeVideoId = "3n-h0n7Ttks",
            puntosClave = listOf(
                "Refrigerar la crema entre 4 °C y 8 °C antes de batir para lograr el máximo volumen.",
                "Llenar el bol solo hasta un 25%: la crema aumenta hasta 4 veces su volumen.",
                "Batir a velocidad media para formar burbujas pequeñas y una textura fácil de manguear.",
                "La decoración no se agrieta ni suelta líquido aunque esté mucho tiempo en exhibición.",
                "Acepta pulpas de fruta, pastas de frutos secos y chocolate fundido sin cortarse."
            )
        ),
        Curso(
            id = "pasteleria_instantanea",
            categoria = "Pastelería de vitrina",
            categoriaProducto = "Panadería y Pastelería",
            titulo = "Crema pastelera, merengue y chantilly en polvo",
            descripcionCorta = "Mezclas instantáneas que se preparan en frío en pocos minutos.",
            introduccion = "La línea de pastelería instantánea permite preparar en minutos crema chantilly, " +
                    "crema pastelera, merengue, polvo de hornear y azúcar glass. Se preparan en frío con agua " +
                    "o leche y entregan texturas suaves y cremosas, ideales cuando se necesita rapidez.",
            youtubeVideoId = "1U1twaw6bP0",
            puntosClave = listOf(
                "Se preparan en frío, con agua o leche, sin necesidad de cocción.",
                "Respetar la cantidad de líquido que indica el envase para lograr la textura correcta.",
                "Batir hasta que la mezcla quede lisa y sin grumos.",
                "Sirven para rellenar berlines, tortas y pasteles de vitrina en poco tiempo."
            )
        ),
        Curso(
            id = "helado_frutos_bosque",
            categoria = "Heladería",
            categoriaProducto = "Gelatería",
            titulo = "Helado artesanal de frutos del bosque",
            descripcionCorta = "Preparación de helado con la línea Martini Gelato.",
            introduccion = "Martini Gelato es la línea de Master Martini para maestros heladeros. Sus bases " +
                    "líquidas UHT vienen listas: solo se agrega la fruta o la pasta saborizante, se mezcla " +
                    "y se lleva a la máquina. En este video se prepara un helado de frutos del bosque.",
            youtubeVideoId = "R2N_oOG0xI8",
            puntosClave = listOf(
                "Las bases líquidas UHT son ultra pasteurizadas y sin gluten.",
                "Agregar la fruta o la pasta, mezclar bien y llevar a la máquina mantecadora.",
                "Los variegatos (salsas con trozos de fruta) dan color y textura al helado terminado.",
                "Guardar el helado bien tapado para que no se formen cristales de hielo."
            )
        ),
        Curso(
            id = "helado_avellana",
            categoria = "Heladería",
            categoriaProducto = "Gelatería",
            titulo = "Helado artesanal de avellana",
            descripcionCorta = "Uso de la base blanca y las pastas de Martini Gelato.",
            introduccion = "Las pastas de fruta y crema de Martini Gelato son concentradas, sin gluten y sin " +
                    "colorantes ni saborizantes artificiales. Junto con la base blanca permiten preparar " +
                    "sabores clásicos como la avellana con un resultado parejo en cada producción.",
            youtubeVideoId = "KhhA9pAJZxA",
            puntosClave = listOf(
                "La base blanca es el punto de partida para cualquier sabor de crema.",
                "La pasta de avellana se agrega a la base según la dosis que indica el fabricante.",
                "Mezclar bien antes de mantecar para que el sabor quede parejo.",
                "Las brunellas (cremas con galleta) se mantienen crujientes aun congeladas."
            )
        ),
        Curso(
            id = "laminado_hoja",
            categoria = "Bollería y masas de hoja",
            categoriaProducto = "Panadería y Pastelería",
            titulo = "Laminado con Margarina Gran Master Hoja",
            descripcionCorta = "Pliegues simples y dobles para croissants, empanadas de hoja y milhojas.",
            introduccion = "El éxito de un croissant alveolado o de un milhojas parejo depende de la plasticidad " +
                    "de la margarina de hoja y de mantener la misma consistencia entre la masa y la materia " +
                    "grasa durante todos los pliegues y reposos en frío.",
            youtubeVideoId = "8JxOOw7Wqkw",
            puntosClave = listOf(
                "La masa y la margarina deben tener la misma consistencia para que las capas no se rompan.",
                "El pliegue simple dobla un tercio al centro y el otro encima, triplicando las capas.",
                "Reposar en frío entre pliegues relaja el gluten y evita que la masa se encoja.",
                "Al hornear, el agua de la masa se transforma en vapor y separa las capas.",
                "Si la masa se calienta, la grasa se derrite, las capas se unen y se pierde el hojaldrado."
            )
        ),
        Curso(
            id = "royale_quiche",
            categoria = "Cocina y food service",
            categoriaProducto = "Food Service",
            titulo = "Royale para quiches con Bravo Crem Cocina",
            descripcionCorta = "Preparación salada para casinos, cafeterías y restaurantes.",
            introduccion = "La línea Food Service de Master Martini está pensada para hoteles, casinos, cafeterías " +
                    "y restaurantes. Bravo Crem Cocina es una crema vegetal para cocinar que permite preparar " +
                    "salsas, gratinados y rellenos como la royale de los quiches.",
            youtubeVideoId = "7i2UkZ0AHMg",
            puntosClave = listOf(
                "La royale es la mezcla de huevos y crema que se usa como relleno de los quiches.",
                "La crema vegetal para cocinar soporta la cocción sin cortarse.",
                "Hornear a temperatura media hasta que el centro quede firme.",
                "También sirve para gratinados, salsas y cremas de verduras."
            )
        )
    )

    fun obtenerCursos(): List<Curso> = cursos

    fun obtenerCursoPorId(id: String): Curso? = cursos.find { it.id == id }

    fun obtenerCategorias(): List<String> = cursos.map { it.categoria }.distinct()
}
