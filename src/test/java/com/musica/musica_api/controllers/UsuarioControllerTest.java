package com.musica.musica_api.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.musica.musica_api.models.Usuario;
import com.musica.musica_api.repositories.UsuarioRepo;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
public class UsuarioControllerTest {
	
	@Autowired
    private MockMvc mockMvc;

	@MockitoBean
	private UsuarioRepo usuarioRepo;

	private final ObjectMapper objectMapper = new ObjectMapper();
	
	@Test
	void LoginCorrectoconNickname() throws Exception {

		Usuario usuario = new Usuario();
		usuario.setId(1);
	    usuario.setNickname("test");
	    usuario.setEmail("test");
	    usuario.setContrasena("123456");
	    usuario.setRol("test");

	        Mockito.when(usuarioRepo.findByNicknameAndContrasena("test", "123456"))
	                .thenReturn(Optional.of(usuario));
	        
	        Map<String, String> body = Map.of(
	                "identificador", "test",
	                "contrasena", "123456"
	        );

	        mockMvc.perform(post("/api/usuarios/login")
	        			.contentType(MediaType.APPLICATION_JSON)
	        			.content(objectMapper.writeValueAsString(body)))
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.mensaje").value("Inicio de sesión correcto"))
	                .andExpect(jsonPath("$.id").value(1))
	                .andExpect(jsonPath("$.nickname").value("test"))
	                .andExpect(jsonPath("$.email").value("test"))
	                .andExpect(jsonPath("$.rol").value("test"));
	 }
	
	@Test
	void loginCorrectoConEmail() throws Exception {

	    Usuario usuario = new Usuario();
	    usuario.setId(1);
	    usuario.setNickname("test");
	    usuario.setEmail("test");
	    usuario.setContrasena("123456");
	    usuario.setRol("Usuario");

	    Mockito.when(usuarioRepo.findByNicknameAndContrasena("test", "123456"))
	            .thenReturn(Optional.empty());

	    Mockito.when(usuarioRepo.findByEmailAndContrasena("test", "123456"))
	            .thenReturn(Optional.of(usuario));

	    Map<String, String> body = Map.of(
	            "identificador", "test",
	            "contrasena", "123456"
	    );

	    mockMvc.perform(post("/api/usuarios/login")
	                    .contentType(MediaType.APPLICATION_JSON)
	                    .content(objectMapper.writeValueAsString(body)))
	            .andExpect(status().isOk())
	            .andExpect(jsonPath("$.mensaje").value("Inicio de sesión correcto"))
	            .andExpect(jsonPath("$.id").value(1))
	            .andExpect(jsonPath("$.nickname").value("test"))
	            .andExpect(jsonPath("$.email").value("test"))
	            .andExpect(jsonPath("$.rol").value("Usuario"));
	}
	
	@Test
	void loginIncorrecto() throws Exception {

	    Mockito.when(usuarioRepo.findByNicknameAndContrasena("test", "mal"))
	            .thenReturn(Optional.empty());

	    Mockito.when(usuarioRepo.findByEmailAndContrasena("test", "mal"))
	            .thenReturn(Optional.empty());

	    Map<String, String> body = Map.of(
	            "identificador", "test",
	            "contrasena", "mal"
	    );

	    mockMvc.perform(post("/api/usuarios/login")
	                    .contentType(MediaType.APPLICATION_JSON)
	                    .content(objectMapper.writeValueAsString(body)))
	            .andExpect(status().isUnauthorized())
	            .andExpect(jsonPath("$.mensaje").value("Inicio de sesión no válido"));
	}
	
	@Test
	void registroCorrecto() throws Exception {

	    Mockito.when(usuarioRepo.existsByEmail("nuevo@email.com"))
	            .thenReturn(false);

	    Mockito.when(usuarioRepo.existsByNickname("nuevo"))
	            .thenReturn(false);

	    Mockito.when(usuarioRepo.save(any(Usuario.class)))
	            .thenAnswer(invocation -> {
	                Usuario usuarioGuardado = invocation.getArgument(0);
	                usuarioGuardado.setId(1);
	                return usuarioGuardado;
	            });

	    Map<String, String> body = Map.of(
	            "email", "nuevo@email.com",
	            "nickname", "nuevo",
	            "contrasena", "123456"
	    );

	    mockMvc.perform(post("/api/usuarios/registro")
	                    .contentType(MediaType.APPLICATION_JSON)
	                    .content(objectMapper.writeValueAsString(body)))
	            .andExpect(status().isOk())
	            .andExpect(jsonPath("$.mensaje").value("Usuario registrado correctamente"))
	            .andExpect(jsonPath("$.id").value(1))
	            .andExpect(jsonPath("$.nickname").value("nuevo"))
	            .andExpect(jsonPath("$.email").value("nuevo@email.com"))
	            .andExpect(jsonPath("$.rol").value("Usuario"));
	}
	
	@Test
	void registroConEmailExistente() throws Exception {

	    Mockito.when(usuarioRepo.existsByEmail("nuevo@email.com"))
	            .thenReturn(true);

	    Map<String, String> body = Map.of(
	            "email", "nuevo@email.com",
	            "nickname", "nuevo",
	            "contrasena", "123456"
	    );

	    mockMvc.perform(post("/api/usuarios/registro")
	                    .contentType(MediaType.APPLICATION_JSON)
	                    .content(objectMapper.writeValueAsString(body)))
	            .andExpect(status().isConflict())
	            .andExpect(jsonPath("$.mensaje").value("Ya existe un usuario con ese email"));
	}
	
	@Test
	void registroConNicknameExistente_deberiaDevolverConflict() throws Exception {

	    Mockito.when(usuarioRepo.existsByEmail("nuevo@email.com"))
	            .thenReturn(false);

	    Mockito.when(usuarioRepo.existsByNickname("nuevo"))
	            .thenReturn(true);

	    Map<String, String> body = Map.of(
	            "email", "nuevo@email.com",
	            "nickname", "nuevo",
	            "contrasena", "123456"
	    );

	    mockMvc.perform(post("/api/usuarios/registro")
	                    .contentType(MediaType.APPLICATION_JSON)
	                    .content(objectMapper.writeValueAsString(body)))
	            .andExpect(status().isConflict())
	            .andExpect(jsonPath("$.mensaje").value("Ya existe un usuario con ese nickname"));
	}

}
