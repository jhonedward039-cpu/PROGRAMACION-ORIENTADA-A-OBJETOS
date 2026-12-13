package modelo;


public class Cliente {

    private String documento;
    private String nombre;

    public Cliente(String documento, String nombre) {
        if (documento == null || documento.trim().isEmpty()) {
            throw new IllegalArgumentException("El documento del cliente no puede estar vacío.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.documento = documento.trim();
        this.nombre = nombre.trim();
    }

    public void mostrarInfo() {
        System.out.println(obtenerInfo());
    }

    public String obtenerInfo() {
        return String.format("Cliente: %s (Doc: %s)", nombre, documento);
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        if (documento == null || documento.trim().isEmpty()) {
            throw new IllegalArgumentException("El documento del cliente no puede estar vacío.");
        }
        this.documento = documento.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre + " (" + documento + ")";
    }
}
