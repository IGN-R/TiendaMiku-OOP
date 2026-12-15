package io.miku01.deluxe.model;

import io.miku01.deluxe.exception.ValidacionException;

import java.util.List;

/** Utilidades de validación compartidas por el modelo. */
final class Validar {

    static final int OFERTA_MAXIMA = 90;

    private Validar() {
    }

    static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo " + campo + " no puede estar vacío.");
        }
        return valor.trim();
    }

    static double precio(double valor) {
        if (Double.isNaN(valor) || valor <= 0) {
            throw new ValidacionException("El precio base debe ser mayor que 0.");
        }
        return valor;
    }

    static int stock(int valor) {
        if (valor < 0) {
            throw new ValidacionException("El stock no puede ser negativo.");
        }
        return valor;
    }

    /** Un descuento de 0 significa sin oferta. */
    static int oferta(int valor) {
        if (valor < 0 || valor > OFERTA_MAXIMA) {
            throw new ValidacionException("El descuento debe estar entre 0% y " + OFERTA_MAXIMA + "%.");
        }
        return valor;
    }

    static String enLista(String valor, List<String> opciones, String campo) {
        if (valor == null || !opciones.contains(valor)) {
            throw new ValidacionException(campo + " no es una opción válida. Opciones: "
                    + String.join(", ", opciones) + ".");
        }
        return valor;
    }
}
