package cl.duoc.reparatec.model;

/**
 * MODEL — Dueño de uno o varios equipos (entidad relacionada, relación uno a muchos).
 * El RUT es su identificador: no se repite y no cambia una vez registrado.
 */
public class Dueno {

    // Formatos: RUT 12345678-9 (7 u 8 dígitos, guion y dígito verificador 0-9 o K); teléfono de 9 dígitos
    private static final String FORMATO_RUT = "\\d{7,8}-[0-9K]";
    private static final String FORMATO_TELEFONO = "\\d{9}";

    private final String rut;
    private String nombreCompleto;
    private String telefono;

    public Dueno(String rut, String nombreCompleto, String telefono) {
        this.rut = validarRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    /** Revisa el formato del RUT y lo deja con la K en mayúscula. */
    private static String validarRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("RUT: no puede estar vacío.");
        }
        String limpio = rut.trim().toUpperCase();
        if (!limpio.matches(FORMATO_RUT)) {
            throw new IllegalArgumentException("RUT: debe tener el formato 12345678-9 (sin puntos, con guion).");
        }
        return limpio;
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre del dueño: no puede estar vacío.");
        }
        if (nombreCompleto.trim().length() > 100) {
            throw new IllegalArgumentException("Nombre del dueño: puede tener como máximo 100 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches(FORMATO_TELEFONO)) {
            throw new IllegalArgumentException("Teléfono: debe tener exactamente 9 dígitos, sin espacios ni +56.");
        }
        this.telefono = telefono.trim();
    }

    /** Así se ve el dueño en el ComboBox del formulario. */
    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
