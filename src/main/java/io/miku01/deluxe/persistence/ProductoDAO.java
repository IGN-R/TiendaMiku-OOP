package io.miku01.deluxe.persistence;

import io.miku01.deluxe.model.ProductoMiku;

import java.util.List;
import java.util.Optional;

/** Contrato de acceso a datos de productos. */
public interface ProductoDAO {

    List<ProductoMiku> listarTodos();

    Optional<ProductoMiku> buscarPorCodigo(String codigo);

    /** Mayor número usado con ese prefijo (por ejemplo "MKU-FIG-" -> 3), o 0 si no hay ninguno. */
    int maxNumeroPorPrefijo(String prefijo);

    void insertar(ProductoMiku producto);

    void actualizar(ProductoMiku producto);

    void eliminar(String codigo);
}
