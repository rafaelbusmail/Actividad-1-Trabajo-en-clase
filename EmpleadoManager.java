package empleado;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Calendar;
import java.util.Date;

    
    public class EmpleadoManager {
   /* Formato:
        1- File Codigos.emp;
        int code -> 4 bytes Mantener
        2- File Empleados.emp;
        int code
        String name
        double salary
        long fechaContratacion
        long fechaDespido
       */
        
        private RandomAccessFile rcode, remps;
        public EmpleadoManager() {
        File mf=new File("company");
        mf.mkdir();
        try {
        
        rcode = new RandomAccessFile("company/codigos.emp", "rw");
        remps=new RandomAccessFile("company/empleados.emp","rw");
        
        //Inicializar un dato para el archivo de codigo
        initCode();
        
        }catch (IOException e) {
            System.out.println("Error: ");
        }
    }
        
        private void initCode() throws IOException {
              if (rcode.length()==0)
                  rcode.writeInt(1);
        }
        
        private int getCode() throws IOException {
            rcode.seek(0);
            int code =rcode.readInt();
            rcode.seek(0);
            rcode.writeInt(code+1);
            
            return code;
        }
        public void addEmployee(String name, double salary) throws IOException {
            remps.seek(remps.length());
            int code=getCode();
            remps.writeInt(code);
            remps.writeUTF(name);
            remps.writeDouble(salary);
            remps.writeLong(Calendar.getInstance().getTimeInMillis());
            remps.writeLong(0);
            //Crear Folder del Empleado
            createEmployeeFolders(code);
        }
        
        private String employeeFolder(int code) {
            return "company/empleado"+code;
            
        }
        
        private RandomAccessFile salesFileFor (int code) throws IOException {
            String dirPadre=employeeFolder(code);
            int year = Calendar.getInstance().get(Calendar.YEAR);
            String dir=dirPadre+"/ventas"+year+".emp";
            
            return new RandomAccessFile(dir, "rw"); 
         
        }
        
        /*
        
        Formato VentasYear.emp
        double saldo
        boolean estadoPago
        
        */
        
        private void createYearSaleFileFor(int code) throws IOException {
            RandomAccessFile rventa = salesFileFor(code);
            if (rventa.length() == 0) {
                for (int mes =0; mes<12; mes++) {
                    rventa.writeDouble(0);
                    rventa.writeBoolean(false);
                }
            } 
        }
        
        private void createEmployeeFolders(int code) throws IOException {
           File dir = new File(employeeFolder(code));
           dir.mkdir();
           
           createYearSaleFileFor(code);
        }
        
        public void employeeList() throws IOException {
            remps.seek(0);
            while (remps.getFilePointer() < remps.length()) {
                int code=remps.readInt();
                String name =remps.readUTF();
                double salary=remps.readDouble();
                Date date=new Date (remps.readLong());
                
                if (remps.readLong()==0)
                    System.out.println(" - "+code+" - "+name+" - "+salary+"$" + date);
            }
            
        }
        
        private boolean isEmployeeActive(int code) throws IOException {
            remps.seek(0);
            while (remps.getFilePointer() < remps.length()) {
                int cod = remps.readInt();
                long pos = remps.getFilePointer();
                remps.readUTF();
                remps.skipBytes(16);
                if (remps.readLong() == 0 && cod == code ) {
                    remps.seek(pos);
                    return true;
                }
            }
       return false;
        } 
        
        public boolean fireEmployee(int code) throws IOException {
            if (isEmployeeActive(code)) {
                   String name = remps.readUTF();
                   remps.skipBytes(16);
                   remps.writeLong(new Date().getTime());
                   System.out.println("Despidiendo a: "+name);
                   return true;
        }
            return false;
    }
    
        public void addSaleTo(int code, double ven) throws IOException {
            if (isEmployeeActive(code)) {
                RandomAccessFile sales = salesFileFor(code);
                int pos = Calendar.getInstance().get(Calendar.MONTH)*9;
                sales.seek(pos);
                double monto = sales.readDouble();
                sales.seek(pos);
                sales.writeDouble(monto + ven);
                return;
            }
            return;
        }
        
        private RandomAccessFile billsFilefor(int code) throws IOException {
            String dirPadre = employeeFolder(code);
            String dir = dirPadre + "/recibos.emp";
            return new RandomAccessFile(dir, "rw");
        }
        
        private boolean isEmployeePayed(int code) throws IOException {
            RandomAccessFile sales = salesFileFor(code);
            int mes = Calendar.getInstance().get(Calendar.MONTH);
            int pos = mes * 9;
            sales.seek(pos);
            sales.skipBytes(8);
            return sales.readBoolean();
        }
        
        
        
        public void payEmployee(int code) throws IOException {
            if (!isEmployeeActive(code) || isEmployeePayed(code)) {
                System.out.println("No se pudo pagar");
                return;       
            }
            
            int year = Calendar.getInstance().get(Calendar.YEAR);
            int mes = Calendar.getInstance().get(Calendar.MONTH);
            
            
            remps.seek(0);
            while (remps.getFilePointer() < remps.length()) {
                int cod = remps.readInt();
                if (cod == code) {
                    String name = remps.readUTF();
                    double salary = remps.readDouble();

                    RandomAccessFile sales = salesFileFor(code);
                    int pos = mes * 9;
                    sales.seek(pos);
                    double ventas = sales.readDouble();

                    double sueldo = salary + (ventas * 0.10);
                    double deduccion = sueldo * 0.035;
                    double total = sueldo - deduccion;

                    RandomAccessFile recibos = billsFilefor(code);
                    recibos.seek(recibos.length());
                    recibos.writeLong(new Date().getTime());
                    recibos.writeDouble(sueldo);
                    recibos.writeDouble(deduccion);
                    recibos.writeInt(year);
                    recibos.writeInt(mes);

                    sales.seek(pos + 8);
                    sales.writeBoolean(true);

                    System.out.println("Empleado " + name + " se le pago Lps. " + total);
                    return;
               
                } else {
                    remps.readUTF();
                    remps.skipBytes(24);
                }
            }
            System.out.println("No se pudo pagar");
        }
        
        public void printEmployee(int code) throws IOException {
            if (!isEmployeeActive(code)) {
                System.out.println("Empleado no existe o no esta activo");
                return;
            }

            remps.seek(0);
            while (remps.getFilePointer() < remps.length()) {
                int cod = remps.readInt();
                if (cod == code) {
                    String name = remps.readUTF();
                    double salary = remps.readDouble();
                    Date fechaContratacion = new Date(remps.readLong());

                    System.out.println("Codigo: " + code);
                    System.out.println("Nombre: " + name);
                    System.out.println("Salario: " + salary);
                    System.out.println("Fecha de contratacion: " + fechaContratacion);

                    break;
                } else {
                    remps.readUTF();
                    remps.skipBytes(24);
                }
            }

            RandomAccessFile sales = salesFileFor(code);
            double totalVentas = 0;

            for (int mes = 0; mes < 12; mes++) {
                sales.seek(mes * 9);
                double ventaMes = sales.readDouble();
                System.out.println("Mes " + (mes + 1) + " : " + ventaMes);
                totalVentas += ventaMes;
            }

            System.out.println("Total de ventas del año: " + totalVentas);

            RandomAccessFile recibos = billsFilefor(code);
            int cantidadRecibos = 0;

            while (recibos.getFilePointer() < recibos.length()) {
                recibos.skipBytes(32); 
                cantidadRecibos++;
            }

            System.out.println("Total de pagos realizados: " + cantidadRecibos);
        }
        
        
    }
        
    
        
        