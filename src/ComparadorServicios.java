import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Scanner;

public class ComparadorServicios {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Introduce la primera URL (ej. https://www.google.com): ");
        String url1 = sc.nextLine().trim();
        System.out.print("Introduce la segunda URL (ej. https://www.bing.com): ");
        String url2 = sc.nextLine().trim();
        HttpClient cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        long[] resultado1 = medirWeb(cliente, url1);
        long[] resultado2 = medirWeb(cliente, url2);
        boolean ok1 = resultado1 != null;
        boolean ok2 = resultado2 != null;
        if (!ok1 && !ok2) {
            System.out.println("Ninguna de las dos webs ha respondido");
        } else if (ok1 && !ok2) {
            System.out.println("Solo respondio " + url1 + ". No se tiene en cuenta " + url2 + ".");
            System.out.println("La web mas rapida ha sido: " + url1 + " con una media de " + resultado1[0] + " ms");
            System.out.println("La web con mas contenido ha sido: " + url1 + " con " + resultado1[1] + " caracteres");
        } else if (!ok1 && ok2) {
            System.out.println("Solo respondia " + url2 + ". No se tiene en cuenta " + url1 + ".");
            System.out.println("La web mas rapida ha sido: " + url2 + " con una media de " + resultado2[0] + " ms");
            System.out.println("La web con mas contenido ha sido: " + url2 + " con " + resultado2[1] + " caracteres");
        } else {
            if (resultado1[0] <= resultado2[0]) {
                System.out.println("La web mas rapida ha sido: " + url1 + " con una media de " + resultado1[0] + " ms");
            } else {
                System.out.println("La web mas rápida ha sido: " + url2 + " con una media de " + resultado2[0] + " ms");
            }

            if (resultado1[1] >= resultado2[1]) {
                System.out.println("La web con más contenido ha sido: " + url1 + " con " + resultado1[1] + " caracteres");
            } else {
                System.out.println("La web con más contenido ha sido: " + url2 + " con " + resultado2[1] + " caracteres");
            }
        }

        sc.close();
    }
    private static long[] medirWeb(HttpClient cliente, String url) {
        System.out.println("\nProbando " + url + "...");
        long sumaMs = 0;
        int ultimoTamano = 0;

        for (int i = 1; i <= 3; i++) {
            try {
                HttpRequest peticion = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(4))
                        .GET()
                        .build();

                long inicio = System.nanoTime();
                HttpResponse<String> r = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
                long fin = System.nanoTime();

                long ms = (fin - inicio) / 1_000_000;
                ultimoTamano = r.body().length();
                sumaMs += ms;

                System.out.println("  Peticion " + i + ": " + r.statusCode() + " en " + ms + " ms, " + ultimoTamano + " caracteres");

            } catch (IllegalArgumentException e) {
                System.out.println("  No se pudo analizar " + url + ": URL mal escrita.");
                return null;
            } catch (HttpConnectTimeoutException e) {
                System.out.println("  " + url + " no responde (tiempo de conexion agotado).");
                return null;
            } catch (HttpTimeoutException e) {
                System.out.println("  " + url + " tarda demasiado en responder");
                return null;
            } catch (ConnectException e) {
                System.out.println("  No se pudo conectar con " + url + ".");
                return null;
            } catch (IOException e) {
                System.out.println("  Error de red con " + url + ": " + e.getMessage());
                return null;
            } catch (InterruptedException e) {
                System.out.println("  Peticioin interrumpida para " + url + ".");
                return null;
            }
        }

        long mediaMs = sumaMs / 3;
        return new long[]{mediaMs, ultimoTamano};
    }
}