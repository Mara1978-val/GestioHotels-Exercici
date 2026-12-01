package gestiohotels_exerciciavaluable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * EXERCICI: Gestió de Reserves d'Hotel (Mòdul de Programació — DAM)
 *
 * Implementació de la gestió de reserves d'hotel en Java (menú per consola).
 */
public class GestioReservesHotel {

    static final int CAPACITAT_ESTANDARD = 30;
    static final int CAPACITAT_SUITE = 20;
    static final int CAPACITAT_DELUXE = 10;
    static final double IVA = 0.21;

    static final String[] NOM_HABITACIONS = {"", "Estàndard", "Suite", "Deluxe"};
    static final int[] PREU_HABITACIONS = {0, 50, 100, 150};
    static final String[] NOM_SERVEIS = {"", "Esmorzar", "Gimnàs", "Spa", "Piscina"};
    static final int[] PREU_SERVEIS = {0, 10, 15, 20, 25};

    static final BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

    static int seguidCodi = 100;
    static final List<Reserva> reserves = new ArrayList<>();

    static class Reserva {
        final int codi;
        final int tipus;
        final double total;
        final List<Integer> serveis;
        Reserva(int codi, int tipus, double total, List<Integer> serveis) {
            this.codi = codi;
            this.tipus = tipus;
            this.total = total;
            this.serveis = serveis;
        }
    }

    public static void main(String[] args) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            int op = llegirEnter(trimmed);
            imprimirMenu();
            if (op == 6) break;
            if (op == 1) accioReservar();
            else if (op == 2) accioAlliberar();
            else if (op == 3) accioDisponibilitat();
            else if (op == 4) accioConsultarReserva();
            else if (op == 5) accioConsultarTipus();
            else System.out.println("Opció no vàlida.");
        }
    }

    static void imprimirMenu() {
        System.out.println("=== Gestió de Reserves d'Hotel ===");
        System.out.println("Menú:");
        System.out.println("1. Reservar una habitació");
        System.out.println("2. Alliberar una habitació");
        System.out.println("3. Consultar disponibilitat");
        System.out.println("4. Consultar dades d'una reserva");
        System.out.println("5. Consultar reserves per tipus");
        System.out.println("6. Sortir");
        System.out.println("Selecciona una opció:");
    }

    static String llegeix() throws IOException {
        return br.readLine();
    }

    static int llegirEnter(String linia) {
        try {
            return Integer.parseInt(linia.trim());
        } catch (Exception e) {
            return -1;
        }
    }

    static String formatPreu(double total) {
        return String.format(Locale.FRENCH, "%.2f", total);
    }

    static int capacitat(int tipus) {
        if (tipus == 1) return CAPACITAT_ESTANDARD;
        if (tipus == 2) return CAPACITAT_SUITE;
        if (tipus == 3) return CAPACITAT_DELUXE;
        return 0;
    }

    static int calcularOcupades(int tipus) {
        int occ = 0;
        for (Reserva r : reserves) {
            if (r.tipus == tipus) occ++;
        }
        return occ;
    }

    static Reserva trobarReserva(int codi) {
        for (Reserva r : reserves) {
            if (r.codi == codi) return r;
        }
        return null;
    }

    static void accioReservar() throws IOException {
        System.out.println("Opció 1: Reservar una habitació");
        for (int t = 1; t <= 3; t++) {
            int occ = calcularOcupades(t);
            System.out.println("  Habitació " + NOM_HABITACIONS[t] + ": " + (capacitat(t) - occ) + " lliures / " + occ + " ocupades · " + PREU_HABITACIONS[t] + " € per nit");
        }
        int tipus = llegirEnter(llegeix());
        if (tipus < 1 || tipus > 3) {
            System.out.println("Tipus d'habitació no vàlid.");
            return;
        }
        if (calcularOcupades(tipus) >= capacitat(tipus)) {
            System.out.println("No queden habitacions disponibles");
            return;
        }
        List<Integer> serveis = new ArrayList<>();
        System.out.println("Servei (1 = Esmorzar, 2 = Gimnàs, 3 = Spa, 4 = Piscina, 0 = finalitzar):");
        while (true) {
            int s = llegirEnter(llegeix());
            if (s == 0) break;
            if (s >= 1 && s <= 4 && !serveis.contains(s)) serveis.add(s);
        }
        double base = PREU_HABITACIONS[tipus];
        for (int s : serveis) base += PREU_SERVEIS[s];
        double total = base * (1 + IVA);
        Reserva r = new Reserva(seguidCodi++, tipus, total, serveis);
        reserves.add(r);
        System.out.println("Reserva creada");
        System.out.println("Codi de reserva: " + String.format("%03d", r.codi));
        System.out.println("Preu total: " + formatPreu(r.total) + " €");
    }

    static void accioAlliberar() throws IOException {
        System.out.println("Opció 2: Alliberar una habitació");
        int codi = llegirEnter(llegeix());
        Reserva r = trobarReserva(codi);
        if (r == null) {
            System.out.println("Codi de reserva no trobat.");
            return;
        }
        reserves.remove(r);
        System.out.println("Reserva alliberada");
    }

    static void accioDisponibilitat() throws IOException {
        System.out.println("Opció 3: Consultar disponibilitat");
        for (int t = 1; t <= 3; t++) {
            int occ = calcularOcupades(t);
            System.out.println("Habitació " + NOM_HABITACIONS[t] + ": " + (capacitat(t) - occ) + " lliures / " + occ + " ocupades");
        }
    }

    static void accioConsultarReserva() throws IOException {
        System.out.println("Opció 4: Consultar dades d'una reserva");
        int codi = llegirEnter(llegeix());
        Reserva r = trobarReserva(codi);
        if (r == null) {
            System.out.println("Codi de reserva no trobat.");
            return;
        }
        System.out.println("Codi de reserva: " + String.format("%03d", r.codi));
        System.out.println("Tipus: " + NOM_HABITACIONS[r.tipus]);
        System.out.println("Preu total: " + formatPreu(r.total) + " €");
        StringBuilder sb = new StringBuilder("Serveis:");
        for (int s : r.serveis) sb.append(" ").append(NOM_SERVEIS[s]);
        System.out.println(sb);
    }

    static void accioConsultarTipus() throws IOException {
        System.out.println("Opció 5: Consultar reserves per tipus");
        int tipus = llegirEnter(llegeix());
        boolean trobat = false;
        for (Reserva r : reserves) {
            if (r.tipus == tipus) {
                trobat = true;
                System.out.println("Codi de reserva: " + String.format("%03d", r.codi));
                System.out.println("Tipus: " + NOM_HABITACIONS[r.tipus]);
                System.out.println("Preu total: " + formatPreu(r.total) + " €");
            }
        }
        if (!trobat) System.out.println("No hi ha reserves del tipus indicat.");
    }
}
