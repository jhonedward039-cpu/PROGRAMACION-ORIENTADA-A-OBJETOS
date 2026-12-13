package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;


public class GestorAlquileres {

    private List<Vehiculo> vehiculos;
    private List<Alquiler> alquileres;
    private double gananciasAcumuladas;
    private int siguienteIdAlquiler;

    public GestorAlquileres() {
        this.vehiculos = new ArrayList<>();
        this.alquileres = new ArrayList<>();
        this.gananciasAcumuladas = 0.0;
        this.siguienteIdAlquiler = 1;
    }

   
    public void cargarDatosIniciales() {
        if (!vehiculos.isEmpty()) {
            return;
        }
        registrarVehiculo(new Auto("ABC-123", "Toyota", "Corolla 2024", 120000, 4));
        registrarVehiculo(new Auto("DEF-456", "Mazda", "CX-5 Touring", 160000, 5));
        registrarVehiculo(new Moto("MTO-789", "Yamaha", "FZ 250", 65000, 250));
        registrarVehiculo(new Moto("MTO-990", "Kawasaki", "Ninja 400", 95000, 400));
        registrarVehiculo(new Camioneta("CAM-321", "Ford", "Ranger XLT", 210000, 950));
        registrarVehiculo(new Camioneta("CAM-654", "Toyota", "Hilux 4x4", 250000, 1250));
    }

   
    public void mostrarMenu() {
        Scanner scanner = new Scanner(System.in);
        int opcion;
        do {
            System.out.println("\n=== SISTEMA DE ALQUILER DE VEHÍCULOS ===");
            System.out.println("1. Consultar vehículos");
            System.out.println("2. Registrar alquiler");
            System.out.println("3. Consultar alquileres activos");
            System.out.println("4. Actualizar alquiler");
            System.out.println("5. Finalizar alquiler");
            System.out.println("6. Eliminar alquiler");
            System.out.println("7. Mostrar historial y ganancias");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");

            while (!scanner.hasNextInt()) {
                scanner.next();
                System.out.print("Ingrese un número válido: ");
            }
            opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion) {
                case 1:
                    consultarVehiculos();
                    break;
                case 2:
                    registrarAlquiler();
                    break;
                case 3:
                    consultarAlquileresActivos();
                    break;
                case 4:
                    System.out.print("ID del alquiler a actualizar: ");
                    actualizarAlquiler(scanner.nextInt());
                    scanner.nextLine();
                    break;
                case 5:
                    System.out.print("ID del alquiler a finalizar: ");
                    finalizarAlquiler(scanner.nextInt());
                    scanner.nextLine();
                    break;
                case 6:
                    System.out.print("ID del alquiler a eliminar: ");
                    eliminarAlquiler(scanner.nextInt());
                    scanner.nextLine();
                    break;
                case 7:
                    mostrarHistorialYGanancias();
                    break;
                case 0:
                    System.out.println("Saliendo del sistema...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    public void registrarVehiculo(Vehiculo v) {
        if (v == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }
        if (buscarVehiculoPorPlaca(v.getPlaca()) != null) {
            throw new IllegalArgumentException("Ya existe un vehículo registrado con la placa " + v.getPlaca() + ".");
        }
        vehiculos.add(v);
    }

    public void actualizarVehiculo(String placaOriginal, String nuevaPlaca, String marca, String modelo,
                                   double tarifaBaseDia, double valorEspecifico) {
        Vehiculo v = buscarVehiculoPorPlaca(placaOriginal);
        if (v == null) {
            throw new IllegalArgumentException("No se encontró el vehículo con placa " + placaOriginal + ".");
        }
        if (nuevaPlaca == null || nuevaPlaca.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede estar vacía.");
        }
        String placaNormalizada = nuevaPlaca.trim().toUpperCase();
        Vehiculo existente = buscarVehiculoPorPlaca(placaNormalizada);
        if (existente != null && existente != v) {
            throw new IllegalArgumentException("Ya existe otro vehículo registrado con la placa " + placaNormalizada + ".");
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

        // Validar atributo específico antes de aplicar cambios
        if (v instanceof Auto) {
            int puertas = (int) valorEspecifico;
            if (puertas < 2 || puertas > 6) {
                throw new IllegalArgumentException("El número de puertas debe estar entre 2 y 6.");
            }
        } else if (v instanceof Moto) {
            int cilindraje = (int) valorEspecifico;
            if (cilindraje <= 0) {
                throw new IllegalArgumentException("El cilindraje debe ser mayor a 0 cc.");
            }
        } else if (v instanceof Camioneta) {
            if (valorEspecifico <= 0) {
                throw new IllegalArgumentException("La capacidad de carga debe ser mayor a 0 kg.");
            }
        }

        v.setPlaca(placaNormalizada);
        v.setMarca(marca);
        v.setModelo(modelo);
        v.setTarifaBaseDia(tarifaBaseDia);
        if (v instanceof Auto) {
            ((Auto) v).setNumPuertas((int) valorEspecifico);
        } else if (v instanceof Moto) {
            ((Moto) v).setCilindraje((int) valorEspecifico);
        } else if (v instanceof Camioneta) {
            ((Camioneta) v).setCapacidadCarga(valorEspecifico);
        }

        // Recalcular costo de alquileres activos asociados a este vehículo
        for (Alquiler a : alquileres) {
            if (a.isActivo() && a.getVehiculo() == v) {
                a.calcularCostoTotal();
            }
        }
    }

    public void eliminarVehiculo(String placa) {
        Vehiculo v = buscarVehiculoPorPlaca(placa);
        if (v == null) {
            throw new IllegalArgumentException("No se encontró el vehículo con placa " + placa + ".");
        }
        if (!v.estaDisponible()) {
            throw new IllegalStateException(
                    "No se puede eliminar el vehículo " + v.getPlaca()
                            + " porque tiene un alquiler activo. Finalice o elimine primero el alquiler."
            );
        }
        vehiculos.remove(v);
    }

    
    public void registrarAlquiler() {
        List<Vehiculo> disponibles = getVehiculosDisponibles();
        if (disponibles.isEmpty()) {
            System.out.println("No hay vehículos disponibles para alquilar.");
            return;
        }
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--- Vehículos Disponibles ---");
        for (Vehiculo v : disponibles) {
            v.mostrarInfo();
        }
        System.out.print("Ingrese la placa del vehículo: ");
        String placa = scanner.nextLine().trim();
        Vehiculo vehiculo = buscarVehiculoPorPlaca(placa);
        if (vehiculo == null || !vehiculo.estaDisponible()) {
            System.out.println("Vehículo no encontrado o no disponible.");
            return;
        }
        System.out.print("Documento del cliente: ");
        String documento = scanner.nextLine().trim();
        System.out.print("Nombre del cliente: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Cantidad de días: ");
        int dias = scanner.nextInt();
        scanner.nextLine();

        Alquiler nuevo = registrarAlquiler(vehiculo, new Cliente(documento, nombre), dias);
        System.out.println("Alquiler registrado exitosamente:");
        nuevo.mostrarInfo();
    }

    /**
     * Sobrecarga para uso desde la interfaz gráfica y pruebas.
     */
    public Alquiler registrarAlquiler(Vehiculo vehiculo, Cliente cliente, int dias) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("Debe seleccionar un vehículo.");
        }
        if (!vehiculos.contains(vehiculo)) {
            throw new IllegalArgumentException("El vehículo no pertenece a la flota registrada.");
        }
        if (!vehiculo.estaDisponible()) {
            throw new IllegalStateException("El vehículo " + vehiculo.getPlaca() + " ya se encuentra alquilado.");
        }
        Alquiler alquiler = new Alquiler(siguienteIdAlquiler++, vehiculo, cliente, dias);
        alquileres.add(alquiler);
        return alquiler;
    }

    /**
     * Versión de consola definida en el diagrama UML.
     */
    public void actualizarAlquiler(int id) {
        Alquiler alquiler = buscarAlquilerPorId(id);
        if (alquiler == null) {
            System.out.println("No se encontró el alquiler con ID " + id);
            return;
        }
        if (!alquiler.isActivo()) {
            System.out.println("Solo se pueden actualizar alquileres activos.");
            return;
        }
        Scanner scanner = new Scanner(System.in);
        System.out.print("Nueva cantidad de días (actual " + alquiler.getDias() + "): ");
        int nuevosDias = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Nuevo nombre del cliente (actual " + alquiler.getClienteAlquiler().getNombre() + "): ");
        String nuevoNombre = scanner.nextLine().trim();
        System.out.print("Nuevo documento del cliente (actual " + alquiler.getClienteAlquiler().getDocumento() + "): ");
        String nuevoDocumento = scanner.nextLine().trim();

        actualizarAlquiler(id, nuevosDias, nuevoDocumento, nuevoNombre);
        System.out.println("Alquiler actualizado:");
        alquiler.mostrarInfo();
    }

    /**
     * Sobrecarga para actualizar un alquiler activo desde la interfaz gráfica.
     */
    public void actualizarAlquiler(int id, int nuevosDias, String nuevoDocumento, String nuevoNombre) {
        Alquiler alquiler = buscarAlquilerPorId(id);
        if (alquiler == null) {
            throw new IllegalArgumentException("No existe un alquiler con el ID #" + id + ".");
        }
        alquiler.actualizarDatos(nuevosDias, new Cliente(nuevoDocumento, nuevoNombre));
    }

    public void eliminarAlquiler(int id) {
        Alquiler alquiler = buscarAlquilerPorId(id);
        if (alquiler == null) {
            throw new IllegalArgumentException("No existe un alquiler con el ID #" + id + ".");
        }
        if (alquiler.isActivo()) {
            alquiler.getVehiculo().marcarDisponible();
        } else {
            gananciasAcumuladas = Math.max(0.0, gananciasAcumuladas - alquiler.getCostoTotal());
        }
        alquileres.remove(alquiler);
    }

    public void finalizarAlquiler(int id) {
        Alquiler alquiler = buscarAlquilerPorId(id);
        if (alquiler == null) {
            throw new IllegalArgumentException("No existe un alquiler con el ID #" + id + ".");
        }
        alquiler.finalizar();
        gananciasAcumuladas += alquiler.getCostoTotal();
    }

    public void consultarVehiculos() {
        System.out.println("\n--- LISTA DE VEHÍCULOS ---");
        if (vehiculos.isEmpty()) {
            System.out.println("No hay vehículos registrados.");
            return;
        }
        for (Vehiculo v : vehiculos) {
            v.mostrarInfo();
        }
    }

    public void consultarAlquileresActivos() {
        System.out.println("\n--- ALQUILERES ACTIVOS ---");
        List<Alquiler> activos = getAlquileresActivos();
        if (activos.isEmpty()) {
            System.out.println("No hay alquileres activos.");
            return;
        }
        for (Alquiler a : activos) {
            a.mostrarInfo();
        }
    }

    public void mostrarHistorialYGanancias() {
        System.out.println("\n--- HISTORIAL DE ALQUILERES Y GANANCIAS ---");
        if (alquileres.isEmpty()) {
            System.out.println("No se han registrado alquileres.");
        } else {
            for (Alquiler a : alquileres) {
                a.mostrarInfo();
            }
        }
        System.out.printf("Ganancias acumuladas (alquileres finalizados): $%,.2f%n", gananciasAcumuladas);
    }

    // Métodos auxiliares de consulta para la interfaz gráfica

    public Vehiculo buscarVehiculoPorPlaca(String placa) {
        if (placa == null) {
            return null;
        }
        String buscada = placa.trim().toUpperCase();
        for (Vehiculo v : vehiculos) {
            if (v.getPlaca().equalsIgnoreCase(buscada)) {
                return v;
            }
        }
        return null;
    }

    public Alquiler buscarAlquilerPorId(int id) {
        for (Alquiler a : alquileres) {
            if (a.getIdAlquiler() == id) {
                return a;
            }
        }
        return null;
    }

    public List<Vehiculo> getVehiculos() {
        return Collections.unmodifiableList(vehiculos);
    }

    public List<Vehiculo> getVehiculosDisponibles() {
        List<Vehiculo> disponibles = new ArrayList<>();
        for (Vehiculo v : vehiculos) {
            if (v.estaDisponible()) {
                disponibles.add(v);
            }
        }
        return disponibles;
    }

    public List<Alquiler> getAlquileres() {
        return Collections.unmodifiableList(alquileres);
    }

    public List<Alquiler> getAlquileresActivos() {
        List<Alquiler> activos = new ArrayList<>();
        for (Alquiler a : alquileres) {
            if (a.isActivo()) {
                activos.add(a);
            }
        }
        return activos;
    }

    public List<Alquiler> getAlquileresFinalizados() {
        List<Alquiler> finalizados = new ArrayList<>();
        for (Alquiler a : alquileres) {
            if (!a.isActivo()) {
                finalizados.add(a);
            }
        }
        return finalizados;
    }

    public double getGananciasAcumuladas() {
        return gananciasAcumuladas;
    }

    public double getIngresosActivosProyectados() {
        double total = 0.0;
        for (Alquiler a : alquileres) {
            if (a.isActivo()) {
                total += a.getCostoTotal();
            }
        }
        return total;
    }
}
