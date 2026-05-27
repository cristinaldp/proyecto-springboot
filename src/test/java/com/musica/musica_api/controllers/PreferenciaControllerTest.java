package com.musica.musica_api.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.musica.musica_api.models.Preferencia;
import com.musica.musica_api.repositories.PreferenciaRepo;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PreferenciaController.class)

class PreferenciaControllerTest {
	
	@Autowired
    private MockMvc mockMvc;

	@MockitoBean
	private PreferenciaRepo preferenciaRepo;

	private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Test
    void obtenerPreferenciasExistentes() throws Exception {

        Preferencia preferencia = new Preferencia();
        preferencia.setId(1);
        preferencia.setIdUsuario(1);
        preferencia.setIdioma("es");
        preferencia.setTema("claro");

        Mockito.when(preferenciaRepo.findByIdUsuario(1))
                .thenReturn(Optional.of(preferencia));

        mockMvc.perform(get("/api/preferencias/usuario/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUsuario").value(1))
                .andExpect(jsonPath("$.idioma").value("es"))
                .andExpect(jsonPath("$.tema").value("claro"));
    }
    
    @Test
    void CrearPreferenciasPorDefecto() throws Exception {

        Mockito.when(preferenciaRepo.findByIdUsuario(1))
                .thenReturn(Optional.empty());

        Mockito.when(preferenciaRepo.save(any(Preferencia.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(get("/api/preferencias/usuario/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUsuario").value(1))
                .andExpect(jsonPath("$.idioma").value("es"))
                .andExpect(jsonPath("$.tema").value("claro"));
    }
    
    @Test
    void actualizarPreferencias() throws Exception {

        Preferencia preferencia = new Preferencia();
        preferencia.setId(1);
        preferencia.setIdUsuario(1);
        preferencia.setIdioma("es");
        preferencia.setTema("claro");

        Mockito.when(preferenciaRepo.findByIdUsuario(1))
                .thenReturn(Optional.of(preferencia));

        Mockito.when(preferenciaRepo.save(any(Preferencia.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Map<String, String> body = Map.of(
                "idioma", "en",
                "tema", "oscuro"
        );

        mockMvc.perform(put("/api/preferencias/usuario/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUsuario").value(1))
                .andExpect(jsonPath("$.idioma").value("en"))
                .andExpect(jsonPath("$.tema").value("oscuro"));
    }

}
