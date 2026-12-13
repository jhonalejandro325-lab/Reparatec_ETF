package cl.duoc.reparatec.model;

import java.util.List;

/**
 * MODEL — Notebook: $40.000; +$10.000 si es macOS; +$8.000 si se pide respaldo.
 */
public class Notebook extends Equipo implements Respaldable {

    public static final String TIPO = "Notebook";
    public static final List<Integer> RAMS_GB = List.of(4, 8, 16, 32, 64);
    public static final List<String> SISTEMAS_OPERATIVOS = List.of("Windows", "Linux", "macOS");

    private static final int COSTO_BASE = 40000;
    private static final int RECARGO_MACOS = 10000;

    private int ramGb;
    private String sistemaOperativo;
    private boolean respaldoSolicitado;

    public Notebook(String numeroOrden, String marca, String modelo, int anioFabricacion, Dueno dueno,
                    String estado, int ramGb, String sistemaOperativo, boolean respaldoSolicitado) {
        super(numeroOrden, marca, modelo, anioFabricacion, dueno, estado);
        setRamGb(ramGb);
        setSistemaOperativo(sistemaOperativo);
        this.respaldoSolicitado = respaldoSolicitado;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularCosto() {
        int costo = COSTO_BASE;
        if ("macOS".equals(sistemaOperativo)) {
            costo += RECARGO_MACOS;
        }
        if (respaldoSolicitado) {
            costo += COSTO_RESPALDO;
        }
        return costo;
    }

    @Override
    public String getDetalle() {
        return ramGb + " GB RAM, " + sistemaOperativo + (respaldoSolicitado ? ", con respaldo" : "");
    }

    public int getRamGb() {
        return ramGb;
    }

    public void setRamGb(int ramGb) {
        if (!RAMS_GB.contains(ramGb)) {
            throw new IllegalArgumentException("Memoria RAM: debe ser 4, 8, 16, 32 o 64 GB.");
        }
        this.ramGb = ramGb;
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    public void setSistemaOperativo(String sistemaOperativo) {
        if (sistemaOperativo == null || !SISTEMAS_OPERATIVOS.contains(sistemaOperativo)) {
            throw new IllegalArgumentException("Sistema operativo: debe elegir Windows, Linux o macOS.");
        }
        this.sistemaOperativo = sistemaOperativo;
    }

    @Override
    public boolean isRespaldoSolicitado() {
        return respaldoSolicitado;
    }

    @Override
    public void setRespaldoSolicitado(boolean respaldoSolicitado) {
        this.respaldoSolicitado = respaldoSolicitado;
    }
}
