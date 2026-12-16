package io.miku01.deluxe.persistence;

import io.miku01.deluxe.model.Proveedor;

import java.util.List;

/** Contrato de acceso a datos de proveedores. */
public interface ProveedorDAO {

    List<Proveedor> listarTodos();

    /** Siguiente id disponible (máximo actual + 1). */
    int siguienteId();

    void insertar(Proveedor proveedor);
}
