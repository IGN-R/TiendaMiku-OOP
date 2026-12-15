package io.miku01.deluxe.model;

import io.miku01.deluxe.exception.ValidacionException;

/** Estados en orden secuencial estricto. Solo se puede avanzar, nunca retroceder. */
public enum EstadoProducto {
    INGRESADO("Ingresado"),
    EN_EXHIBICION("En Exhibición"),
    DISPONIBLE("Disponible"),
    VENDIDO("Vendido");

    private final String etiqueta;

    EstadoProducto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esFinal() {
        return this == VENDIDO;
    }

    public EstadoProducto siguiente() {
        if (esFinal()) {
            throw new ValidacionException("El estado 'Vendido' es final y no puede avanzar.");
        }
        return values()[ordinal() + 1];
    }

    public static EstadoProducto desdeEtiqueta(String etiqueta) {
        for (EstadoProducto estado : values()) {
            if (estado.etiqueta.equals(etiqueta)) {
                return estado;
            }
        }
        throw new ValidacionException("Estado desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
