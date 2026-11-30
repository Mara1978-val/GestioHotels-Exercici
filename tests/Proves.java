import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;
import java.util.stream.Stream;

/**
 * Proves automàtiques de l'exercici de Gestió de Reserves d'Hotel.
 * Ús (des de l'arrel del repositori): java tests/Proves.java
 * Cada prova llança el programa, li envia entrades per stdin i comprova la sortida.
 */
public class Proves {

    static final String CLASSE = "gestiohotels_exerciciavaluable.GestioReservesHotel";
    static final Path CLASS_FILE = Paths.get("gestiohotels_exerciciavaluable", "GestioReservesHotel.class");
    static final long TEMPS_EXECUCIO_MS = 20000;
    static final Object EOF = new Object();

    static int passades = 0;
    static int fallades = 0;
    static String ultimaSortida = "";

    public static void main(String[] args) throws Exception {
        System.out.println("========================================================");
        System.out.println(" Proves automàtiques — Gestió de Reserves d'Hotel");
        System.out.println("========================================================");

        if (!compilar()) {
            System.out.println("\n[FALLA] No s'ha pogut compilar el codi (mira els errors de dalt).");
            System.exit(1);
        }
        if (!Files.exists(CLASS_FILE)) {
            System.out.println("\n[FALLA] No s'ha trobat la classe " + CLASSE);
            System.out.println("        El fitxer ha de ser gestiohotels_exerciciavaluable/GestioReservesHotel.java");
            System.out.println("        amb el paquet gestiohotels_exerciciavaluable i la classe GestioReservesHotel.");
            System.exit(1);
        }

        prova("menu_inicial", () -> {
            R r = executar(Arrays.asList("6"));
            exigir(r.acabat, "el programa no ha acabat (possible bucle infinit)");
            exigir(r.eixida == 0, "codi de sortida " + r.eixida + " (s'esperava 0)");
            exigir(conté(r.sortida, "Reservar"), "el menú ha de contenir el text \"Reservar\"");
            exigir(conté(r.sortida, "Sortir"), "el menú ha de contenir el text \"Sortir\"");
        });

        prova("reserva_estandard_esmorzar", () -> {
            R r = executar(Arrays.asList("1", "1", "1", "0", "6"));
            exigir(r.acabat && r.eixida == 0, "el programa no ha acabat correctament");
            exigir(conté(r.sortida, "Reserva creada"), "falta el text \"Reserva creada\"");
            exigir(cerca(r.sortida, "Codi de reserva:\\s*\\d{3}"), "falta \"Codi de reserva:\" amb un codi de 3 dígits");
            exigir(conté(r.sortida, "Preu total"), "falta el text \"Preu total\"");
            exigir(cerca(r.sortida, "72[.,]60"), "el preu ha de ser 72,60 € ((50+10)·1,21)");
        });

        prova("reserva_suite_tots_serveis", () -> {
            R r = executar(Arrays.asList("1", "2", "1", "2", "3", "4", "0", "6"));
            exigir(r.acabat && r.eixida == 0, "el programa no ha acabat correctament");
            exigir(conté(r.sortida, "Reserva creada"), "falta el text \"Reserva creada\"");
            exigir(cerca(r.sortida, "205[.,]70"), "el preu ha de ser 205,70 € ((100+70)·1,21)");
        });

        prova("reserva_deluxe_sense_serveis", () -> {
            R r = executar(Arrays.asList("1", "3", "0", "6"));
            exigir(r.acabat && r.eixida == 0, "el programa no ha acabat correctament");
            exigir(cerca(r.sortida, "181[.,]50"), "el preu ha de ser 181,50 € (150·1,21)");
        });

        prova("disponibilitat_despres_reserva", () -> {
            R r = executar(Arrays.asList("1", "1", "0", "3", "6"));
            exigir(r.acabat && r.eixida == 0, "el programa no ha acabat correctament");
            exigir(cerca(r.sortida, "29\\s*lliures"), "després de reservar, Estàndard ha de tenir 29 lliures");
            exigir(cerca(r.sortida, "0\\s*ocupades"), "la disponibilitat ha de mostrar les ocupades (0 per a Suite/Deluxe)");
        });

        prova("alliberar_reserva", () -> {
            Sesio s = new Sesio();
            try {
                s.enviar("1"); s.enviar("1"); s.enviar("1"); s.enviar("0");
                String parcial = s.esperar(Pattern.compile("Codi de reserva:\\s*(\\d{3})"), 10000);
                exigir(parcial != null, "no ha mostrat el codi de la reserva creada");
                String codi = extreuCodi(parcial);

                s.enviar("2"); s.enviar(codi);
                String p2 = s.esperar(Pattern.compile("alliberada"), 10000);
                exigir(p2 != null, "en alliberar la reserva " + codi + " falta el text \"alliberada\"");

                s.enviar("3");
                String p3 = s.esperar(Pattern.compile("30\\s*lliures"), 10000);
                exigir(p3 != null, "la disponibilitat no s'ha restaurat a 30 lliures");

                s.enviar("6");
                exigir(s.acabar(10000) == 0, "codi de sortida diferent de 0");
            } finally {
                ultimaSortida = s.sortida();
                s.matar();
            }
        });

        prova("consultar_reserva_per_codi", () -> {
            Sesio s = new Sesio();
            try {
                s.enviar("1"); s.enviar("1"); s.enviar("1"); s.enviar("0");
                String parcial = s.esperar(Pattern.compile("Codi de reserva:\\s*(\\d{3})"), 10000);
                exigir(parcial != null, "no ha creat la reserva");
                String codi = extreuCodi(parcial);

                s.enviar("4"); s.enviar(codi);
                String p2 = s.esperar(Pattern.compile("Codi de reserva:\\s*" + codi), 10000);
                exigir(p2 != null, "la consulta no ha mostrat la reserva " + codi);
                exigir(conté(p2, "Preu total"), "la consulta ha de mostrar el preu total");

                s.enviar("6");
                exigir(s.acabar(10000) == 0, "codi de sortida diferent de 0");
            } finally {
                ultimaSortida = s.sortida();
                s.matar();
            }
        });

        prova("codi_no_trobat", () -> {
            R r = executar(Arrays.asList("2", "888", "4", "777", "6"));
            exigir(r.acabat && r.eixida == 0, "el programa no ha acabat correctament");
            int n = comptar(r.sortida, "no trobat");
            exigir(n >= 2, "han de sortir 2 missatges \"no trobat\" (s'han trobat " + n + ")");
        });

        prova("reserves_per_tipus", () -> {
            Sesio s = new Sesio();
            try {
                s.enviar("1"); s.enviar("1"); s.enviar("1"); s.enviar("0");
                String parcial = s.esperar(Pattern.compile("Codi de reserva:\\s*(\\d{3})"), 10000);
                exigir(parcial != null, "no ha creat la reserva");
                String codi = extreuCodi(parcial);

                s.enviar("5"); s.enviar("1");
                String p2 = s.esperar(Pattern.compile("Codi de reserva:\\s*" + codi), 10000);
                exigir(p2 != null, "l'opció 5 no ha llistat la reserva " + codi + " del tipus triat");

                s.enviar("6");
                exigir(s.acabar(10000) == 0, "codi de sortida diferent de 0");
            } finally {
                ultimaSortida = s.sortida();
                s.matar();
            }
        });

        prova("esgotament_estandard", () -> {
            List<String> entrades = new ArrayList<>();
            for (int i = 0; i < 30; i++) { entrades.add("1"); entrades.add("1"); entrades.add("0"); }
            entrades.add("1"); entrades.add("1"); entrades.add("6");
            R r = executar(entrades, 40000);
            exigir(r.acabat, "el programa no ha acabat (possible bucle infinit)");
            exigir(r.eixida == 0, "codi de sortida " + r.eixida + " (s'esperava 0)");
            exigir(conté(r.sortida, "No queden habitacions disponibles"), "falta el missatge \"No queden habitacions disponibles\"");
        });

        System.out.println("\n========================================================");
        System.out.println(" Resultat: " + passades + "/" + (passades + fallades) + " proves superades");
        System.out.println("========================================================");
        System.exit(fallades == 0 ? 0 : 1);
    }

    // ---------- Infraestructura ----------
    interface Prova { void fer() throws Exception; }

    static class ExcepcioProva extends Exception {
        ExcepcioProva(String msg) { super(msg); }
    }

    static void prova(String nom, Prova p) {
        ultimaSortida = "";
        try {
            p.fer();
            passades++;
            System.out.println("  [OK]    " + nom);
        } catch (ExcepcioProva e) {
            fallades++;
            System.out.println("  [FALLA] " + nom + " — " + e.getMessage());
            mostrarSortida();
        } catch (Exception e) {
            fallades++;
            System.out.println("  [FALLA] " + nom + " — error inesperat: " + e);
            mostrarSortida();
        }
    }

    static void exigir(boolean condicio, String missatge) throws ExcepcioProva {
        if (!condicio) throw new ExcepcioProva(missatge);
    }

    static void mostrarSortida() {
        if (ultimaSortida == null || ultimaSortida.isEmpty()) return;
        String s = ultimaSortida.trim();
        if (s.length() > 700) s = "..." + s.substring(s.length() - 700);
        System.out.println("        --- últimes línies de la sortida ---");
        for (String linia : s.split("\n")) System.out.println("        | " + linia);
        System.out.println("        -------------------------------------");
    }

    static boolean conté(String text, String sub) { return text != null && text.contains(sub); }

    static boolean cerca(String text, String regex) {
        return text != null && Pattern.compile(regex, Pattern.MULTILINE).matcher(text).find();
    }

    static int comptar(String text, String sub) {
        if (text == null) return 0;
        int n = 0, idx = 0;
        while ((idx = text.indexOf(sub, idx)) != -1) { n++; idx += sub.length(); }
        return n;
    }

    static String extreuCodi(String text) throws ExcepcioProva {
        Matcher m = Pattern.compile("Codi de reserva:\\s*(\\d{3})").matcher(text);
        if (!m.find()) throw new ExcepcioProva("no s'ha trobat cap codi de reserva de 3 dígits");
        return m.group(1);
    }

    // ---------- Compilació ----------
    static boolean compilar() throws Exception {
        List<String> fitxers = new ArrayList<>();
        Path arrel = Paths.get(".").normalize();
        try (Stream<Path> fluxe = Files.walk(arrel)) {
            fluxe.filter(p -> p.toString().endsWith(".java"))
                 .filter(p -> !p.normalize().startsWith(Paths.get("tests")))
                 .forEach(p -> fitxers.add(p.toString()));
        }
        if (fitxers.isEmpty()) {
            System.out.println("[FALLA] No s'ha trobat cap fitxer .java per compilar.");
            return false;
        }
        List<String> comanda = new ArrayList<>(Arrays.asList("javac", "-encoding", "UTF-8", "-d", "."));
        comanda.addAll(fitxers);
        ProcessBuilder pb = new ProcessBuilder(comanda);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String sortida = llegirTot(p);
        boolean acabat = p.waitFor(180, TimeUnit.SECONDS);
        if (!acabat) { p.destroyForcibly(); System.out.println("[FALLA] javac ha trigat massa."); return false; }
        if (p.exitValue() != 0) { System.out.println(sortida); return false; }
        System.out.println("[OK] Compilació correcta (" + fitxers.size() + " fitxers .java)");
        return true;
    }

    static String llegirTot(Process p) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            String linia;
            while ((linia = r.readLine()) != null) sb.append(linia).append('\n');
        }
        return sb.toString();
    }

    // ---------- Execució del programa ----------
    static final class R {
        final String sortida; final int eixida; final boolean acabat;
        R(String sortida, int eixida, boolean acabat) { this.sortida = sortida; this.eixida = eixida; this.acabat = acabat; }
    }

    static R executar(List<String> entrades) throws Exception { return executar(entrades, TEMPS_EXECUCIO_MS); }

    static R executar(List<String> entrades, long tempsMs) throws Exception {
        Sesio s = new Sesio();
        try {
            for (String linia : entrades) s.enviar(linia);
            s.tancarEixida();
            int eixida = s.acabar(tempsMs);
            return new R(s.sortida(), eixida, eixida >= 0);
        } finally {
            ultimaSortida = s.sortida();
            s.matar();
        }
    }

    /** Sessió interactiva: envia entrades i llegeix la sortida del programa. */
    static final class Sesio {
        final Process proc;
        final BufferedWriter eixida;
        final BlockingQueue<Object> cua = new LinkedBlockingQueue<>();
        final StringBuilder tot = new StringBuilder();
        final Thread fil;

        Sesio() throws IOException {
            ProcessBuilder pb = new ProcessBuilder("java", "-cp", ".", CLASSE);
            pb.redirectErrorStream(true);
            proc = pb.start();
            eixida = new BufferedWriter(new OutputStreamWriter(proc.getOutputStream(), StandardCharsets.UTF_8));
            fil = new Thread(() -> {
                try (BufferedReader r = new BufferedReader(new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
                    String linia;
                    while ((linia = r.readLine()) != null) {
                        synchronized (tot) { tot.append(linia).append('\n'); }
                        cua.add(linia);
                    }
                } catch (IOException ignored) { }
                cua.add(EOF);
            });
            fil.setDaemon(true);
            fil.start();
        }

        void enviar(String linia) throws IOException { eixida.write(linia); eixida.newLine(); eixida.flush(); }
        void tancarEixida() throws IOException { eixida.close(); }

        String esperar(Pattern patro, long ms) throws InterruptedException {
            StringBuilder acum = new StringBuilder();
            long limit = System.currentTimeMillis() + ms;
            while (true) {
                long restant = limit - System.currentTimeMillis();
                if (restant <= 0) return null;
                Object o = cua.poll(Math.min(restant, 300), TimeUnit.MILLISECONDS);
                if (o == EOF) return null;
                if (o == null) continue;
                acum.append((String) o).append('\n');
                if (patro.matcher(acum).find()) return acum.toString();
            }
        }

        int acabar(long ms) throws InterruptedException {
            if (proc.waitFor(ms, TimeUnit.MILLISECONDS)) { fil.join(2000); return proc.exitValue(); }
            return -1;
        }

        String sortida() { synchronized (tot) { return tot.toString(); } }

        void matar() {
            try { proc.destroyForcibly(); fil.join(2000); } catch (InterruptedException ignored) { }
        }
    }
}
