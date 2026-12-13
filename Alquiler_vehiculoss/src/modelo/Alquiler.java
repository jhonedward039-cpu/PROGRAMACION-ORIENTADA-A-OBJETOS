package modelo;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;


public class Alquiler {

    private static final SimpleDateFormat FORMATO_FECHA = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    private int idAlquiler;
    private Vehiculo vehiculo;
    private Cliente clienteAlquiler;
    private int dias;
    private Date fechaInicio;
    private Date fechaFin;
    private double costoTotal;
    private boolean activo;

    public Alquiler(int idAlquiler, Vehiculo vehiculo, Cliente clienteAlquiler, int dias) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("Debe seleccionar un vehículo válido.");
        }
        if (!vehiculo.estaDisponible()) {
            throw new IllegalStateException("El vehículo " + vehiculo.getPlaca() + " no está disponible.");
        }
        if (clienteAlquiler == null) {
            throw new IllegalArgumentException("Debe indicar un cliente válido.");
        }
        if (dias <= 0) {
            throw new IllegalArgumentException("El número de días debe ser mayor a 0.");
        }

        this.idAlquiler = idAlquiler;
        this.vehiculo = vehiculo;
        this.clienteAlquiler = clienteAlquiler;
        this.dias = dias;
        this.fechaInicio = new Date();
        this.fechaFin = calcularFechaFin(this.fechaInicio, dias);
        this.activo = true;
        this.vehiculo.marcarAlquilado();
        this.costoTotal = this.vehiculo.calcularCosto(this.dias);
    }

    private Date calcularFechaFin(Date inicio, int cantidadDias) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(inicio);
        cal.add(Calendar.DAY_OF_MONTH, cantidadDias);
        return cal.getTime();
    }

    public double calcularCostoTotal() {
        this.costoTotal = vehiculo.calcularCosto(dias);
        return this.costoTotal;
    }

    public void finalizar() {
        if (!this.activo) {
            throw new IllegalStateException("El alquiler #" + idAlquiler + " ya se encuentra finalizado.");
        }
        this.activo = false;
        this.fechaFin = new Date();
        this.vehiculo.marcarDisponible();
    }

    public void actualizarDatos(int nuevosDias, Cliente nuevoCliente) {
        if (!this.activo) {
            throw new IllegalStateException("No se puede modificar un alquiler finalizado.");
        }
        if (nuevosDias <= 0) {
            throw new IllegalArgumentException("El número de días debe ser mayor a 0.");
        }
        if (nuevoCliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        this.dias = nuevosDias;
        this.clienteAlquiler = nuevoCliente;
        this.fechaFin = calcularFechaFin(this.fechaInicio, nuevosDias);
        calcularCostoTotal();
    }

    public void mostrarInfo() {
        System.out.println(obtenerInfo());
    }

    public String obtenerInfo() {
        return String.format(
                "Alquiler #%d | %s | Vehículo: %s (%s %s - %s) | Días: %d | Inicio: %s | Fin: %s | Total: $%,.2f | Estado: %s",
                idAlquiler,
                clienteAlquiler.obtenerInfo(),
                vehiculo.getPlaca(),
                vehiculo.getMarca(),
                vehiculo.getModelo(),
                vehiculo.getTipo(),
                dias,
                getFechaInicioFormateada(),
                getFechaFinFormateada(),
                costoTotal,
                activo ? "ACTIVO" : "FINALIZADO"
        );
    }

    public String getFechaInicioFormateada() {
        return FORMATO_FECHA.format(fechaInicio);
    }

    public String getFechaFinFormateada() {
        return FORMATO_FECHA.format(fechaFin);
    }

    public int getIdAlquiler() {
        return idAlquiler;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public Cliente getClienteAlquiler() {
        return clienteAlquiler;
    }

    public void setClienteAlquiler(Cliente clienteAlquiler) {
        this.clienteAlquiler = clienteAlquiler;
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("El número de días debe ser mayor a 0.");
        }
        this.dias = dias;
        this.fechaFin = calcularFechaFin(this.fechaInicio, dias);
        calcularCostoTotal();
    }

    public Date getFechaInicio() {
        return new Date(fechaInicio.getTime());
    }

    public Date getFechaFin() {
        return new Date(fechaFin.getTime());
    }

    public double getCostoTotal() {
        return costoTotal;
    }

    public boolean isActivo() {
        return activo;
    }
}
