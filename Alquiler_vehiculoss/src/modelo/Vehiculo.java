package modelo;


public abstract class Vehiculo {

    public static final String ESTADO_DISPONIBLE = "DISPONIBLE";
    public static final String ESTADO_ALQUILADO = "ALQUILADO";

    private String placa;
    private String marca;
    private String modelo;
    private double tarifaBaseDia;
    private String estado;

    public Vehiculo(String placa, String marca, String modelo, double tarifaBaseDia) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede estar vacía.");
        }
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        if (tarifaBaseDia <= 0) {
            throw new IllegalArgumentException("La tarifa base por día debe ser mayor a 0.");
        }
        this.placa = placa.trim().toUpperCase();
        this.marca = marca.trim();
        this.modelo = modelo.trim();
        this.tarifaBaseDia = tarifaBaseDia;
        this.estado = ESTADO_DISPONIBLE;
    }

    public abstract double calcularCosto(int dias);

    public abstract double getRecargo();

    public abstract String getTipo();

    public abstract String getDetalleEspecifico();

    public void marcarAlquilado() {
        this.estado = ESTADO_ALQUILADO;
    }

    public void marcarDisponible() {
        this.estado = ESTADO_DISPONIBLE;
    }

    public boolean estaDisponible() {
        return ESTADO_DISPONIBLE.equalsIgnoreCase(this.estado);
    }

    public void mostrarInfo() {
        System.out.println(obtenerInfo());
    }

    public String obtenerInfo() {
        return String.format(
                "[%s] Placa: %s | Marca: %s | Modelo: %s | Tarifa/Día: $%,.2f | Recargo/Día: $%,.2f | %s | Estado: %s",
                getTipo(), placa, marca, modelo, tarifaBaseDia, getRecargo(), getDetalleEspecifico(), estado
        );
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede estar vacía.");
        }
        this.placa = placa.trim().toUpperCase();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public double getTarifaBaseDia() {
        return tarifaBaseDia;
    }

    public void setTarifaBaseDia(double tarifaBaseDia) {
        if (tarifaBaseDia <= 0) {
            throw new IllegalArgumentException("La tarifa base por día debe ser mayor a 0.");
        }
        this.tarifaBaseDia = tarifaBaseDia;
    }

    public String getEstado() {
        return estado;
    }

    protected void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return String.format("%s - %s %s (%s) - $%,.2f/día",
                placa, marca, modelo, getTipo(), tarifaBaseDia + getRecargo());
    }
}
