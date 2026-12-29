package ventilacion;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ObtenerDatosVentilacion {

    public static void main(String[] args) {
        try {
            String url = "https://api.open-meteo.com/v1/forecast?latitude=40.4168&longitude=-3.7038&daily=wind_speed_10m_mean&wind_speed_unit=kmh&forecast_days=7&timezone=auto";

            HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
            HttpRequest peticion = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30)).build();
            HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() != 200) {
                throw new IllegalStateException("la API respondió con el código HTTP " + respuesta.statusCode() + ": " + respuesta.body());
            }
            String json = respuesta.body();

            String[] dias = sacarLista(json, "time");
            String[] velocidades = sacarLista(json, "wind_speed_10m_mean");

            if (dias.length != velocidades.length) {
                throw new IllegalStateException("la API devolvió " + dias.length + " días y " + velocidades.length + " valores");
            }

            List<String> lineas = new ArrayList<>();
            lineas.add("Día,Velocidad del viento (km/h),Uso estimado de ventilación (kWh)");
            for (int i = 0; i < dias.length; i++) {
                double velocidad;
                try {
                    velocidad = Double.parseDouble(velocidades[i]);
                } catch (NumberFormatException e) {
                    throw new IllegalStateException("valor no válido para el día " + dias[i] + ": " + velocidades[i]);
                }
                lineas.add(dias[i] + "," + velocidad + "," + calcularUso(velocidad));
            }

            Files.write(Paths.get("ventilacion/datos_ventilacion.csv"), lineas);
            System.out.println("CSV generado: datos_ventilacion.csv");
        } catch (IOException e) {
            salirConError("Error de red o al escribir el archivo: " + e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            salirConError("La descarga se ha interrumpido.");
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

    static double calcularUso(double velocidad) {
        if (velocidad <= 10) {
            return Math.round((10 - velocidad) * 50) / 10.0;
        }
        return 0;
    }

    static String[] sacarLista(String json, String clave) {
        String marca = "\"" + clave + "\":[";
        int posicion = json.indexOf(marca);
        int inicio = posicion + marca.length();
        int fin = json.indexOf("]", inicio);
        if (posicion < 0 || fin < 0 || fin == inicio) {
            throw new IllegalStateException("falta la lista \"" + clave + "\" en la respuesta, o está vacía");
        }
        return json.substring(inicio, fin).replace("\"", "").split(",");
    }
}
