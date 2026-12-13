package cl.duoc.reparatec.model;

import java.util.List;

/**
 * MODEL — Clase abstracta base de todos los equipos que ingresan a reparación.
 * Guarda los datos comunes y valida sus reglas. No sabe nada de JavaFX ni de la base de datos.
 */
public abstract class Equipo {

    // Estados en su orden: un equipo se registra en el primero y solo puede avanzar
    public static final List<String> ESTADOS =
            List.of("Recibido", "En diagnóstico", "En reparación", "Listo", "Entregado");
    public static final int ANIO_MINIMO = 2000;
    public static final int ANIO_MAXIMO = 2026;

    // Número de orden: "OT-" y cinco dígitos (OT-00001)
    private static final String FORMATO_ORDEN = "OT-\\d{5}";

    // Variante R4: con 3 o más equipos del mismo dueño, cada uno tiene 10% de descuento
    private static final int EQUIPOS_PARA_DESCUENTO = 3;
    private static final int PORCENTAJE_DESCUENTO = 10;

    // final: el número de orden se asigna al crear el equipo y ya no puede modificarse
    private final String numeroOrden;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private Dueno dueno;            // colaboración entre objetos: el equipo conoce a su dueño
    private String estado;

    protected Equipo(String numeroOrden, String marca, String modelo, int anioFabricacion,
                     Dueno dueno, String estado) {
        this.numeroOrden = validarNumeroOrden(numeroOrden);
        // Se usan los setters para que las validaciones se apliquen también al crear
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setDueno(dueno);
        setEstado(estado);
    }

    // ---------- Métodos que cada tipo define a su manera (polimorfismo) ----------

    /** "Celular", "Notebook" o "Consola". */
    public abstract String getTipo();

    /** Costo de la reparación según las reglas del tipo, sin descuento. */
    public abstract int calcularCosto();

    /** Texto corto con los datos propios del tipo (se muestra en la tabla). */
    public abstract String getDetalle();

    /**
     * SOBRECARGA de calcularCosto: mismo nombre, otro parámetro.
     * Recibe cuántos equipos tiene el dueño y aplica el descuento de la variante R4.
     */
    public int calcularCosto(int equiposDelDueno) {
        int costo = calcularCosto();                     // la versión del tipo (polimorfismo)
        if (tieneDescuento(equiposDelDueno)) {
            costo = costo * (100 - PORCENTAJE_DESCUENTO) / 100;
        }
        return costo;
    }

    /** true si la cantidad de equipos del dueño alcanza para el descuento R4. */
    public static boolean tieneDescuento(int equiposDelDueno) {
        return equiposDelDueno >= EQUIPOS_PARA_DESCUENTO;
    }

    // ---------- Estado ----------

    /** Estados a los que puede pasar este equipo: el actual y los siguientes (nunca uno anterior). */
    public List<String> getEstadosPermitidos() {
        return ESTADOS.subList(ESTADOS.indexOf(estado), ESTADOS.size());
    }

    /** true si el nuevo estado es el mismo o uno posterior al actual. */
    public boolean puedeCambiarA(String nuevoEstado) {
        return ESTADOS.indexOf(nuevoEstado) >= ESTADOS.indexOf(estado);
    }

    // ---------- Validaciones, getters y setters ----------

    private static String validarNumeroOrden(String numeroOrden) {
        if (numeroOrden == null || numeroOrden.trim().isEmpty()) {
            throw new IllegalArgumentException("Número de orden: no puede estar vacío.");
        }
        String limpio = numeroOrden.trim().toUpperCase();
        if (!limpio.matches(FORMATO_ORDEN)) {
            throw new IllegalArgumentException("Número de orden: debe ser OT- seguido de 5 dígitos (ejemplo: OT-00001).");
        }
        return limpio;
    }

    public String getNumeroOrden() {
        return numeroOrden;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = textoObligatorio(marca, "Marca");
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = textoObligatorio(modelo, "Modelo");
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        if (anioFabricacion < ANIO_MINIMO || anioFabricacion > ANIO_MAXIMO) {
            throw new IllegalArgumentException("Año de fabricación: debe estar entre "
                    + ANIO_MINIMO + " y " + ANIO_MAXIMO + ".");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public Dueno getDueno() {
        return dueno;
    }

    public void setDueno(Dueno dueno) {
        if (dueno == null) {
            throw new IllegalArgumentException("Dueño: debe elegir un dueño registrado o registrar uno nuevo.");
        }
        this.dueno = dueno;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("Estado: debe ser uno de " + ESTADOS + ".");
        }
        this.estado = estado;
    }

    /** Valida un texto obligatorio de hasta 60 caracteres (marca y modelo). */
    private static String textoObligatorio(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + ": no puede estar vacío.");
        }
        if (texto.trim().length() > 60) {
            throw new IllegalArgumentException(campo + ": puede tener como máximo 60 caracteres.");
        }
        return texto.trim();
    }

    @Override
    public String toString() {
        return numeroOrden + " - " + getTipo() + " " + marca + " " + modelo;
    }
}
