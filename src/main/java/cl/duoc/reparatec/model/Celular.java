package cl.duoc.reparatec.model;

import java.util.List;

/**
 * MODEL — Celular: $25.000; +$30.000 si la pantalla está trizada; +$8.000 si se pide respaldo.
 */
public class Celular extends Equipo implements Respaldable {

    public static final String TIPO = "Celular";
    public static final List<Integer> ALMACENAMIENTOS_GB = List.of(32, 64, 128, 256, 512, 1024);

    private static final int COSTO_BASE = 25000;
    private static final int RECARGO_PANTALLA_TRIZADA = 30000;

    private int almacenamientoGb;
    private boolean pantallaTrizada;
    private boolean respaldoSolicitado;

    public Celular(String numeroOrden, String marca, String modelo, int anioFabricacion, Dueno dueno,
                   String estado, int almacenamientoGb, boolean pantallaTrizada, boolean respaldoSolicitado) {
        super(numeroOrden, marca, modelo, anioFabricacion, dueno, estado);
        setAlmacenamientoGb(almacenamientoGb);
        this.pantallaTrizada = pantallaTrizada;
        this.respaldoSolicitado = respaldoSolicitado;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularCosto() {
        int costo = COSTO_BASE;
        if (pantallaTrizada) {
            costo += RECARGO_PANTALLA_TRIZADA;
        }
        if (respaldoSolicitado) {
            costo += COSTO_RESPALDO;                 // constante de la interfaz Respaldable
        }
        return costo;
    }

    @Override
    public String getDetalle() {
        String almacenamiento = (almacenamientoGb == 1024) ? "1 TB" : almacenamientoGb + " GB";
        return almacenamiento
                + (pantallaTrizada ? ", pantalla trizada" : "")
                + (respaldoSolicitado ? ", con respaldo" : "");
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    public void setAlmacenamientoGb(int almacenamientoGb) {
        if (!ALMACENAMIENTOS_GB.contains(almacenamientoGb)) {
            throw new IllegalArgumentException("Almacenamiento: debe ser 32, 64, 128, 256, 512 o 1024 GB.");
        }
        this.almacenamientoGb = almacenamientoGb;
    }

    public boolean isPantallaTrizada() {
        return pantallaTrizada;
    }

    public void setPantallaTrizada(boolean pantallaTrizada) {
        this.pantallaTrizada = pantallaTrizada;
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
