package modelo;

public class Camioneta extends Vehiculo {

    private double capacidadCarga;

    public Camioneta(String placa, String marca, String modelo, double tarifaBaseDia, double capacidadCarga) {
        super(placa, marca, modelo, tarifaBaseDia);
        if (capacidadCarga <= 0) {
            throw new IllegalArgumentException("La capacidad de carga debe ser mayor a 0 kg.");
        }
        this.capacidadCarga = capacidadCarga;
    }

   
    @Override
    public double getRecargo() {
        double porcentaje = (capacidadCarga > 1000.0) ? 0.20 : 0.10;
        return getTarifaBaseDia() * porcentaje;
    }

    @Override
    public double calcularCosto(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("La cantidad de días debe ser mayor a 0.");
        }
        return (getTarifaBaseDia() + getRecargo()) * dias;
    }

    @Override
    public String getTipo() {
        return "Camioneta";
    }

    @Override
    public String getDetalleEspecifico() {
        return String.format("%,.1f kg", capacidadCarga);
    }

    public double getCapacidadCarga() {
        return capacidadCarga;
    }

    public void setCapacidadCarga(double capacidadCarga) {
        if (capacidadCarga <= 0) {
            throw new IllegalArgumentException("La capacidad de carga debe ser mayor a 0 kg.");
        }
        this.capacidadCarga = capacidadCarga;
    }
}
