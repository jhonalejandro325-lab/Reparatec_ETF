package cl.duoc.reparatec.model;

import java.util.List;

/**
 * MODEL — Consola: $30.000 + $5.000 por cada control entregado.
 * No implementa Respaldable: una consola no guarda datos personales del cliente.
 */
public class Consola extends Equipo {

    public static final String TIPO = "Consola";
    public static final List<String> PLATAFORMAS = List.of("Xbox", "PlayStation", "Nintendo");
    public static final int MAXIMO_CONTROLES = 4;

    private static final int COSTO_BASE = 30000;
    private static final int COSTO_POR_CONTROL = 5000;

    private String plataforma;
    private int numeroControles;

    public Consola(String numeroOrden, String marca, String modelo, int anioFabricacion, Dueno dueno,
                   String estado, String plataforma, int numeroControles) {
        super(numeroOrden, marca, modelo, anioFabricacion, dueno, estado);
        setPlataforma(plataforma);
        setNumeroControles(numeroControles);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularCosto() {
        return COSTO_BASE + numeroControles * COSTO_POR_CONTROL;
    }

    @Override
    public String getDetalle() {
        return plataforma + ", " + numeroControles + (numeroControles == 1 ? " control" : " controles");
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        if (plataforma == null || !PLATAFORMAS.contains(plataforma)) {
            throw new IllegalArgumentException("Plataforma: debe elegir Xbox, PlayStation o Nintendo.");
        }
        this.plataforma = plataforma;
    }

    public int getNumeroControles() {
        return numeroControles;
    }

    public void setNumeroControles(int numeroControles) {
        if (numeroControles < 0 || numeroControles > MAXIMO_CONTROLES) {
            throw new IllegalArgumentException("Número de controles: debe ser un número entero entre 0 y "
                    + MAXIMO_CONTROLES + ".");
        }
        this.numeroControles = numeroControles;
    }
}
