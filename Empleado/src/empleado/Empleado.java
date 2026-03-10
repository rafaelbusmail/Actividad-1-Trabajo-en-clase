package empleado;

import java.io.IOException;
import java.util.Scanner;

public class Empleado {

    public static void main(String[] args) {
        //Code here   
        Scanner lea = new Scanner(System.in);
        EmpleadoManager manager = new EmpleadoManager();
        int opcion = 0;

        while (opcion != 6) {
            System.out.println("*******  MENU PRINCIPAL ********");
            System.out.println("1 - Agregar Empleado");
            System.out.println("2 - Listar Empleado NO Despedido");
            System.out.println("3 - Agregar Venta a Empleado");
            System.out.println("4 - Pagar Empleado");
            System.out.println("5 - Despedir Empleado");
            System.out.println("6 - Salir");
            System.out.print("Escoja una opcion: ");
            opcion = lea.nextInt();

            try {
                switch (opcion) {
                    case 1:
                        System.out.print("Ingrese el nombre del empleado: ");
                        lea.nextLine(); // Limpiar buffer
                        String nombre = lea.nextLine();
                        System.out.print("Ingrese el salario: ");
                        double salario = lea.nextDouble();
                        manager.addEmployee(nombre, salario);
                        System.out.println("Empleado agregado exitosamente!");
                        break;

                    case 2:
                        System.out.println("\n--- EMPLEADOS ACTIVOS ---");
                        manager.employeeList();
                        break;

                    case 3:
                        System.out.print("Ingrese el codigo del empleado: ");
                        int codigoVenta = lea.nextInt();
                        System.out.print("Ingrese el monto de la venta: ");
                        double montoVenta = lea.nextDouble();
                        manager.addSaleTo(codigoVenta, montoVenta);
                        System.out.println("Venta agregada exitosamente!");
                        break;

                    case 4:
                        System.out.print("Ingrese el codigo del empleado a pagar: ");
                        int codigoPagar = lea.nextInt();
                        manager.payEmployee(codigoPagar);
                        break;

                    case 5:
                        System.out.print("Ingrese el codigo del empleado a despedir: ");
                        int codigoDespedir = lea.nextInt();
                        if (!manager.fireEmployee(codigoDespedir)) {
                            System.out.println("No se pudo despedir al empleado");
                        }
                        break;

                    case 6:
                        System.out.println("Saliendo del sistema...");
                        break;

                    default:
                        System.out.println("Opcion invalida!");
                        break;
                }
            } catch (IOException e) {
                System.out.println("Error en la operacion: " + e.getMessage());
            }

            System.out.println();
        }

        lea.close();
    }
}
