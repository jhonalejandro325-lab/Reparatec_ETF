package cl.duoc.reparatec.model;

/**
 * MODEL — Interfaz (contrato común) para los equipos que guardan datos personales del cliente
 * y que, antes de repararse, pueden respaldarse. La implementan Celular y Notebook; Consola no.
 */
public interface Respaldable {

    /** Recargo por respaldar los datos antes de la reparación. */
    int COSTO_RESPALDO = 8000;

    boolean isRespaldoSolicitado();

    void setRespaldoSolicitado(boolean respaldoSolicitado);
}
