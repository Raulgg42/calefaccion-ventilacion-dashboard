package calefaccion;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class GenerarDatosCalefaccion {

    public static void main(String[] args) {
        try {
            List<String> lineas = Files.readAllLines(Paths.get("calefaccion/datos_calefaccion.csv"));

            if (lineas.size() < 2) {
                throw new IllegalStateException("el CSV está vacío o solo tiene la cabecera");
            }

            List<String> dias = new ArrayList<>();
            List<String> temperaturas = new ArrayList<>();
            List<String> consumos = new ArrayList<>();

            for (int i = 1; i < lineas.size(); i++) {
                String[] columnas = lineas.get(i).split(",");
                if (columnas.length != 3) {
                    throw new IllegalStateException("la línea " + (i + 1) + " no tiene 3 columnas");
                }
                try {
                    LocalDate.parse(columnas[0]);
                    Double.parseDouble(columnas[1]);
                    Double.parseDouble(columnas[2]);
                } catch (DateTimeParseException | NumberFormatException e) {
                    throw new IllegalStateException("la línea " + (i + 1) + " tiene una fecha o un número no válido");
                }
                dias.add(columnas[0]);
                temperaturas.add(columnas[1]);
                consumos.add(columnas[2]);
            }

            String js = "var dias = ['" + String.join("','", dias) + "'];\n"
                    + "var temperaturas = [" + String.join(",", temperaturas) + "];\n"
                    + "var consumos = [" + String.join(",", consumos) + "];\n";

            Files.writeString(Paths.get("calefaccion/datos_calefaccion.js"), js);
            System.out.println("Datos generados: datos_calefaccion.js");
        } catch (NoSuchFileException e) {
            salirConError("No se encuentra " + e.getFile() + ". Ejecuta antes ObtenerDatosCalefaccion desde la carpeta raíz del proyecto.");
        } catch (IOException e) {
            salirConError("Error al leer o escribir los archivos: " + e);
        } catch (IllegalStateException e) {
            salirConError("Datos no válidos: " + e.getMessage());
        } catch (Exception e){
            salirConError("Error");
        }
    }

    static void salirConError(String mensaje) {
        System.err.println(mensaje);
        System.exit(1);
    }
}