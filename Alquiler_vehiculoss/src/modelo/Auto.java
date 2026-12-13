package modelo;


public class Auto extends Vehiculo {

    private int numPuertas;

    public Auto(String placa, String marca, String modelo, double tarifaBaseDia, int numPuertas) {
        super(placa, marca, modelo, tarifaBaseDia);
        if (numPuertas < 2 || numPuertas > 6) {
            throw new IllegalArgumentException("El número de puertas debe estar entre 2 y 6.");
        }
        this.numPuertas = numPuertas;
    }

    
    @Override
    public double getRecargo() {
        double porcentaje = (numPuertas > 4) ? 0.10 : 0.05;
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
        return "Auto";
    }

    @Override
    public String getDetalleEspecifico() {
        return numPuertas + " puertas";
    }

    public int getNumPuertas() {
        return numPuertas;
    }

    public void setNumPuertas(int numPuertas) {
        if (numPuertas < 2 || numPuertas > 6) {
            throw new IllegalArgumentException("El número de puertas debe estar entre 2 y 6.");
        }
        this.numPuertas = numPuertas;
    }
}
