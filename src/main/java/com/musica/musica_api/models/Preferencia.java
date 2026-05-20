package com.musica.musica_api.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "preferencias")
public class Preferencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "idioma")
    private String idioma;
    
    @Column(name = "tema")
    private String tema;
    
    public Preferencia(Integer idUsuario, String idioma) {
        this.idUsuario = idUsuario;
        this.idioma = idioma;
        this.tema = "claro";
    }
}