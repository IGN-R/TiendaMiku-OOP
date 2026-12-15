package io.miku01.deluxe.model;

import java.util.Objects;

/** Empresa que fabrica o distribuye los productos. */
public class Proveedor {

    private final int id;
    private String nombre;
    private String pais;
    private String contacto;

    public Proveedor(int id, String nombre, String pais, String contacto) {
        if (id <= 0) {
            throw new io.miku01.deluxe.exception.ValidacionException("El id del proveedor debe ser positivo.");
        }
        this.id = id;
        this.nombre = Validar.texto(nombre, "nombre del proveedor");
        this.pais = Validar.texto(pais, "país");
        this.contacto = Validar.texto(contacto, "contacto");
    }

    /** Sobrecarga: proveedor sin contacto registrado. */
    public Proveedor(int id, String nombre, String pais) {
        this(id, nombre, pais, "Sin contacto registrado");
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validar.texto(nombre, "nombre del proveedor");
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = Validar.texto(pais, "país");
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = Validar.texto(contacto, "contacto");
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) return true;
        if (!(otro instanceof Proveedor)) return false;
        return id == ((Proveedor) otro).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
