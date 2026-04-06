package backend;
import java.util.ArrayList;

public class Historial {
    private final ArrayList<String> historial = new ArrayList<>();

    public void agregarOperacion(String op, float x, float y, float result) {
        String sym = "error en symb";

        if (op.equals("sumar")) {
            sym = " + ";
        }
        else if (op.equals("restar")) {
            sym = " - ";
        }
        else if (op.equals("multiplicar")) {
            sym = " * ";
        }
        else if (op.equals("dividir")) {
            sym = " / ";
        }

        String toAdd = op + ": " + x + sym + y + " = " + result;
        historial.add(toAdd);
    }

    public void verHistorial() {
        if (historial.size() == 0) {
            System.out.println("Historial vacio");
        }

        for (int i = 0; i < historial.size(); i++) {
            System.out.println(historial.get(i));
        }
    }

    public void borrarHistorial() {
        historial.clear();
        System.out.println("Historial borrado");
    }
}
