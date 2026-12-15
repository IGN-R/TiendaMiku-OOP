package io.miku01.deluxe.exception;

/** Se lanza cuando falla una operación sobre la base de datos. */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
