package com.musica.musica_api.controllers;

import com.musica.musica_api.models.Cancion;
import com.musica.musica_api.repositories.CancionRepo;
import com.musica.musica_api.services.YoutubeService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CancionController.class)
public class CancionControllerTest {
	
	@Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CancionRepo cancionRepo;

    @MockitoBean
    private YoutubeService youtubeService;
    
    @Test
    void buscarPorId() throws Exception {

        Cancion cancion = new Cancion();
        cancion.setId(1);
        cancion.setTitulo("Houdini");
        cancion.setDuracion("3");
        cancion.setReproducciones(50000L);
        cancion.setUrl("https://www.youtube.com/watch?v=abc123");

        Mockito.when(cancionRepo.findById(1))
                .thenReturn(Optional.of(cancion));

        Mockito.when(youtubeService.obtenerMiniaturaDesdeUrl("https://www.youtube.com/watch?v=abc123"))
                .thenReturn("https://img.youtube.com/vi/abc123/hqdefault.jpg");

        mockMvc.perform(get("/api/canciones/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Houdini"))
                .andExpect(jsonPath("$.duracion").value("3"))
                .andExpect(jsonPath("$.reproducciones").value(50000L))
                .andExpect(jsonPath("$.url").value("https://www.youtube.com/watch?v=abc123"))
                .andExpect(jsonPath("$.miniaturaUrl").value("https://img.youtube.com/vi/abc123/hqdefault.jpg"));
    }

    @Test
    void buscarPorId_siNoExiste_deberiaDevolverNotFound() throws Exception {

        Mockito.when(cancionRepo.findById(99))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/canciones/99"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void listarTopCanciones() throws Exception {

        Cancion cancion = new Cancion();
        cancion.setId(1);
        cancion.setTitulo("7 rings");
        cancion.setDuracion("2");
        cancion.setReproducciones(2100000000L);
        cancion.setUrl("https://www.youtube.com/watch?v=abc123");

        Mockito.when(cancionRepo.findTopByReproducciones(1))
                .thenReturn(List.of(cancion));

        Mockito.when(youtubeService.obtenerMiniaturaDesdeUrl(cancion.getUrl()))
                .thenReturn("https://img.youtube.com/vi/abc123/hqdefault.jpg");

        mockMvc.perform(get("/api/canciones/top")
                        .param("limit", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("7 rings"))
                .andExpect(jsonPath("$[0].reproducciones").value(2100000000L));
    }

    @Test
    void listarCancionesPorArtista() throws Exception {

        Cancion cancion = new Cancion();
        cancion.setId(1);
        cancion.setTitulo("Tití Me Preguntó");
        cancion.setDuracion("4");
        cancion.setReproducciones(1000000000L);
        cancion.setUrl("https://www.youtube.com/watch?v=abc123");

        Mockito.when(cancionRepo.findByArtistaOrderByReproduccionesDesc(1))
                .thenReturn(List.of(cancion));

        Mockito.when(youtubeService.obtenerMiniaturaDesdeUrl(cancion.getUrl()))
                .thenReturn("https://img.youtube.com/vi/abc123/hqdefault.jpg");

        mockMvc.perform(get("/api/canciones/artista/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Tití Me Preguntó"));
    }
}
