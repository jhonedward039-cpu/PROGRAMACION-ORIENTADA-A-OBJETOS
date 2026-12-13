package modelo;


public class Moto extends Vehiculo {

    private int cilindraje;

    public Moto(String placa, String marca, String modelo, double tarifaBaseDia, int cilindraje) {
        super(placa, marca, modelo, tarifaBaseDia);
        if (cilindraje <= 0) {
            throw new IllegalArgumentException("El cilindraje debe ser mayor a 0 cc.");
        }
        this.cilindraje = cilindraje;
    }

    
    @Override
    public double getRecargo() {
        double porcentaje = (cilindraje > 250) ? 0.15 : 0.05;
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
        return "Moto";
    }

    @Override
    public String getDetalleEspecifico() {
        return cilindraje + " cc";
    }

    public int getCilindraje() {
        return cilindraje;
    }

    public void setCilindraje(int cilindraje) {
        if (cilindraje <= 0) {
            throw new IllegalArgumentException("El cilindraje debe ser mayor a 0 cc.");
        }
        this.cilindraje = cilindraje;
    }
}
