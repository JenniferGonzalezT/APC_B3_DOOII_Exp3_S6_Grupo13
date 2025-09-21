package com.cine.model;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Clase modelo que representa una película en la cartelera
 */
public class Cartelera {
    private Integer id;
    private String titulo;
    private String director;
    private Integer anio;
    private Integer duracion; // en minutos
    private Genero genero;
    private Timestamp fechaRegistro;
    private Timestamp fechaActualizacion;

    // Constructor vacío
    public Cartelera() {
    }

    // Constructor sin ID (para insertar nuevos registros)
    public Cartelera(String titulo, String director, Integer anio, Integer duracion, Genero genero) {
        this.titulo = titulo;
        this.director = director;
        this.anio = anio;
        this.duracion = duracion;
        this.genero = genero;
    }

    // Constructor completo
    public Cartelera(Integer id, String titulo, String director, Integer anio, Integer duracion,
            Genero genero, Timestamp fechaRegistro, Timestamp fechaActualizacion) {
        this.id = id;
        this.titulo = titulo;
        this.director = director;
        this.anio = anio;
        this.duracion = duracion;
        this.genero = genero;
        this.fechaRegistro = fechaRegistro;
        this.fechaActualizacion = fechaActualizacion;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public Integer getDuracion() {
        return duracion;
    }

    public void setDuracion(Integer duracion) {
        this.duracion = duracion;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public Timestamp getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Timestamp fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Timestamp getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Timestamp fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    /**
     * Valida que todos los campos obligatorios estén presentes
     * 
     * @return un mensaje de error si hay campos inválidos, null si todo está bien
     */
    public String validar() {
        StringBuilder errores = new StringBuilder();

        if (titulo == null || titulo.trim().isEmpty()) {
            errores.append("- El título es obligatorio\n");
        } else if (titulo.length() > 150) {
            errores.append("- El título no puede tener más de 150 caracteres\n");
        }

        if (director == null || director.trim().isEmpty()) {
            errores.append("- El director es obligatorio\n");
        } else if (director.length() > 50) {
            errores.append("- El director no puede tener más de 50 caracteres\n");
        }

        if (anio == null) {
            errores.append("- El año es obligatorio\n");
        } else if (anio < 1888 || anio > LocalDateTime.now().getYear() + 5) {
            errores.append("- El año debe estar entre 1888 y " + (LocalDateTime.now().getYear() + 5) + "\n");
        }

        if (duracion == null) {
            errores.append("- La duración es obligatoria\n");
        } else if (duracion <= 0 || duracion > 600) {
            errores.append("- La duración debe estar entre 1 y 600 minutos\n");
        }

        if (genero == null) {
            errores.append("- El género es obligatorio\n");
        }

        return errores.length() > 0 ? errores.toString() : null;
    }

    /**
     * Formatea la duración en horas y minutos
     * 
     * @return la duración formateada (ej: "2h 30min")
     */
    public String getDuracionFormateada() {
        if (duracion == null)
            return "";

        int horas = duracion / 60;
        int minutos = duracion % 60;

        if (horas > 0 && minutos > 0) {
            return String.format("%dh %dmin", horas, minutos);
        } else if (horas > 0) {
            return String.format("%dh", horas);
        } else {
            return String.format("%dmin", minutos);
        }
    }

    @Override
    public String toString() {
        return String.format("%s (%d) - %s - %s",
                titulo, anio, director, getDuracionFormateada());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;

        Cartelera cartelera = (Cartelera) obj;
        return id != null && id.equals(cartelera.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}