package backend;
import java.util.Scanner;

public class Menu {
    private final Scanner sc;

    public Menu(Scanner sc) {
        this.sc = sc;
    }

    public String showOptions(){
        String op;
        String lowOp;
        do{
            System.out.println("----------------------------");
            System.out.println("Que operacion quieres hacer?");
            System.out.println("Sumar");
            System.out.println("Restar");
            System.out.println("Multiplicar");
            System.out.println("Dividir");
            System.out.println("Salir");
            System.out.println("Ver historial");
            System.out.println("Borrar historial");
            System.out.println("Ultimo resultado");
            System.out.println("----------------------------");

            op = sc.nextLine();
            lowOp = op.toLowerCase();
        } while (!lowOp.equals("sumar") && !lowOp.equals("restar") && !lowOp.equals("multiplicar") && !lowOp.equals("dividir") && !lowOp.equals("salir") && !lowOp.equals("ver historial") && !lowOp.equals("borrar historial") && !lowOp.equals("ultimo resultado"));
        return lowOp;
    }
}
