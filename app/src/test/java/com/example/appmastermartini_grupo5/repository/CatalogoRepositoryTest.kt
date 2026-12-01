package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.model.Opciones
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

class CatalogoRepositoryTest : StringSpec({

    val repository = CatalogoRepository()

    "el catálogo tiene 8 cursos" {
        repository.obtenerCursos() shouldHaveSize 8
    }

    "cada curso tiene un video de YouTube y puntos clave" {
        repository.obtenerCursos().forEach { curso ->
            curso.youtubeVideoId.length shouldBe 11
            curso.puntosClave.shouldNotBeEmpty()
        }
    }

    "las categorías de los cursos son temas del registro de intereses" {
        repository.obtenerCategorias().forEach { categoria ->
            Opciones.temasContenido shouldContain categoria
        }
    }

    "los ids de los cursos no se repiten" {
        val ids = repository.obtenerCursos().map { it.id }
        ids.distinct() shouldHaveSize ids.size
    }

    "buscar por id devuelve el curso correcto" {
        repository.obtenerCursoPorId("helado_avellana")?.categoria shouldBe "Heladería"
    }

    "buscar un id que no existe devuelve null" {
        repository.obtenerCursoPorId("no-existe").shouldBeNull()
    }
})
