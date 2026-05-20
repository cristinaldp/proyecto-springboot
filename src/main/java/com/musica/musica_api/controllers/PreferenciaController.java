package com.musica.musica_api.controllers;

import com.musica.musica_api.dto.PreferenciaRequest;
import com.musica.musica_api.models.Preferencia;
import com.musica.musica_api.repositories.PreferenciaRepo;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/preferencias")

public class PreferenciaController {
	
	private final PreferenciaRepo preferenciaRepo;

    public PreferenciaController(PreferenciaRepo preferenciaRepo) {
        this.preferenciaRepo = preferenciaRepo;
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<Map<String, Object>> obtenerPreferencias(@PathVariable Integer idUsuario) {

        Optional<Preferencia> preferenciaOptional = preferenciaRepo.findByIdUsuario(idUsuario);

        Preferencia preferencia;

        if (preferenciaOptional.isPresent()) {
        	
            preferencia = preferenciaOptional.get();
            
            if (preferencia.getTema() == null) {
                preferencia.setTema("claro");
                preferenciaRepo.save(preferencia);
            }
            
        } else {
            preferencia = new Preferencia(idUsuario, "es");
            preferenciaRepo.save(preferencia);
        }

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("idUsuario", preferencia.getIdUsuario());
        respuesta.put("idioma", preferencia.getIdioma());
        respuesta.put("tema", preferencia.getTema());

        return ResponseEntity.ok(respuesta);
    }
    
    @PutMapping("/usuario/{idUsuario}")
    public ResponseEntity<Map<String, Object>> actualizarPreferencias(
            @PathVariable Integer idUsuario,
            @RequestBody PreferenciaRequest request) {

        Map<String, Object> respuesta = new HashMap<>();

        String idioma = request.getIdioma();
        String tema = request.getTema();

        if (idioma == null || idioma.isBlank()) {
            respuesta.put("mensaje", "El idioma es obligatorio");
            return ResponseEntity.badRequest().body(respuesta);
        }

        if (!"es".equalsIgnoreCase(idioma) && !"en".equalsIgnoreCase(idioma)) {
            respuesta.put("mensaje", "Idioma no válido");
            return ResponseEntity.badRequest().body(respuesta);
        }

        if (tema == null || tema.isBlank()) {
            tema = "claro";
        }

        if (!"oscuro".equalsIgnoreCase(tema) && !"claro".equalsIgnoreCase(tema)) {
            respuesta.put("mensaje", "Tema no válido");
            return ResponseEntity.badRequest().body(respuesta);
        }

        Optional<Preferencia> preferenciaOptional = preferenciaRepo.findByIdUsuario(idUsuario);

        Preferencia preferencia;

        if (preferenciaOptional.isPresent()) {
            preferencia = preferenciaOptional.get();
        } else {
            preferencia = new Preferencia();
            preferencia.setIdUsuario(idUsuario);
        }

        preferencia.setIdioma(idioma.toLowerCase());
        preferencia.setTema(tema.toLowerCase());

        preferenciaRepo.save(preferencia);

        respuesta.put("mensaje", "Preferencias guardadas correctamente");
        respuesta.put("idUsuario", idUsuario);
        respuesta.put("idioma", preferencia.getIdioma());
        respuesta.put("tema", preferencia.getTema());

        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/usuario/{idUsuario}/idioma")
    public ResponseEntity<Map<String, Object>> actualizarIdioma(
            @PathVariable Integer idUsuario,
            @RequestBody PreferenciaRequest request) {

        Map<String, Object> respuesta = new HashMap<>();

        String idioma = request.getIdioma();

        if (idioma == null || idioma.isBlank()) {
            respuesta.put("mensaje", "El idioma es obligatorio");
            return ResponseEntity.badRequest().body(respuesta);
        }

        if (!"es".equalsIgnoreCase(idioma) && !"en".equalsIgnoreCase(idioma)) {
            respuesta.put("mensaje", "Idioma no válido");
            return ResponseEntity.badRequest().body(respuesta);
        }

        Optional<Preferencia> preferenciaOptional = preferenciaRepo.findByIdUsuario(idUsuario);

        Preferencia preferencia;

        if (preferenciaOptional.isPresent()) {
            preferencia = preferenciaOptional.get();
        } else {
            preferencia = new Preferencia();
            preferencia.setIdUsuario(idUsuario);
        }

        preferencia.setIdioma(idioma.toLowerCase());
        preferenciaRepo.save(preferencia);

        respuesta.put("mensaje", "Preferencias guardadas correctamente");
        respuesta.put("idUsuario", idUsuario);
        respuesta.put("idioma", preferencia.getIdioma());

        return ResponseEntity.ok(respuesta);
    }

}
