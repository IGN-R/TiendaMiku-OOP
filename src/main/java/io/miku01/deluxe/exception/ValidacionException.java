package io.miku01.deluxe.exception;

/** Se lanza cuando un dato de negocio no cumple las reglas de validación. */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
