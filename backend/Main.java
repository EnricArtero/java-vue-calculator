package backend;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Calculadora calculadora = new Calculadora();
        Menu menu = new Menu(sc);
        Historial historial = new Historial();
        
        float result, lastresult = 0;
        boolean salir = false;
        String a, b;

        while (salir == false) {
            String operacionElegida = menu.showOptions();
            if (operacionElegida.equals("salir")){
                salir = true;
            }
            else if (operacionElegida.equals("ver historial")) {
                historial.verHistorial();
            }
            else if (operacionElegida.equals("borrar historial")){
                historial.borrarHistorial();
            }
            else if (operacionElegida.equals("ultimo resultado")){
                System.out.println("El ultimo resultado: " + lastresult);
            }
            else {
                do {
                    System.out.println("Introduce el primer valor:");
                    a = sc.nextLine();
                    System.out.println("Introduce el segundo valor:");
                    b = sc.nextLine();
                } while (!(a.matches("-?\\d+(\\.\\d+)?") && b.matches("-?\\d+(\\.\\d+)?")));
            
                float x = Float.parseFloat(a);
                float y = Float.parseFloat(b);

                System.out.println("Calculando...");

                if (operacionElegida.equals("sumar")){
                    result = calculadora.sumar(x, y);
                    System.out.println("El resultado de la suma es: " + result);
                    historial.agregarOperacion(operacionElegida, x, y, result);
                    lastresult = result;
                }
                else if (operacionElegida.equals("restar")){
                    result = calculadora.restar(x, y);
                    System.out.println("El resultado de la resta es: " + result);
                    historial.agregarOperacion(operacionElegida, x, y, result);
                    lastresult = result;
                }
                else if (operacionElegida.equals("multiplicar")){
                    result = calculadora.multiplicar(x, y);
                    System.out.println("El resultado de la multiplicacion es: " + result);
                    historial.agregarOperacion(operacionElegida, x, y, result);
                    lastresult = result;
                }
                else if (operacionElegida.equals("dividir")){
                    if (y == 0) {
                        System.out.println("No se puede dividir entre cero!");
                    } else {
                        result = calculadora.dividir(x, y);
                        System.out.println("El resultado de la devision es: " + result);
                        historial.agregarOperacion(operacionElegida, x, y, result);
                        lastresult = result;
                    }
                }
                else{
                    System.out.println("Algo ha ido mal... no ha habido ninguna opcion seleccionada");
                }
            }
        }
        
        sc.close();
    }
}
