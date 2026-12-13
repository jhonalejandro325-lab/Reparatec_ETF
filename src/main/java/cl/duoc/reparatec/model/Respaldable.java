package cl.duoc.reparatec.model;


public interface Respaldable {

    int COSTO_RESPALDO = 8000;

    boolean isRespaldoSolicitado();

    void setRespaldoSolicitado(boolean respaldoSolicitado);
}
