package ci.globux.pieces.commun;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Écrit un montant en lettres (orthographe traditionnelle), pour les factures :
 * 60 917 500 → « soixante millions neuf cent dix-sept mille cinq cents ».
 */
public final class NombreEnLettres {

    private static final String[] UNITES = {"zéro", "un", "deux", "trois", "quatre", "cinq", "six", "sept", "huit", "neuf",
            "dix", "onze", "douze", "treize", "quatorze", "quinze", "seize"};
    private static final String[] DIZAINES = {"", "dix", "vingt", "trente", "quarante", "cinquante", "soixante"};

    private NombreEnLettres() {
    }

    /** Montant arrondi au franc, suivi de « francs CFA ». */
    public static String francsCfa(BigDecimal montant) {
        if (montant == null) {
            return "";
        }
        long n = montant.setScale(0, RoundingMode.HALF_UP).longValue();
        String lettres = enLettres(Math.abs(n));
        String texte = (n < 0 ? "moins " : "") + lettres + (Math.abs(n) > 1 ? " francs CFA" : " franc CFA");
        return Character.toUpperCase(texte.charAt(0)) + texte.substring(1);
    }

    public static String enLettres(long n) {
        if (n == 0) {
            return "zéro";
        }
        StringBuilder sb = new StringBuilder();
        long milliards = n / 1_000_000_000L;
        long millions = (n / 1_000_000L) % 1000;
        long milliers = (n / 1000) % 1000;
        long reste = n % 1000;
        if (milliards > 0) {
            ajouter(sb, moinsDeMille((int) milliards, true) + (milliards > 1 ? " milliards" : " milliard"));
        }
        if (millions > 0) {
            ajouter(sb, moinsDeMille((int) millions, true) + (millions > 1 ? " millions" : " million"));
        }
        if (milliers > 0) {
            ajouter(sb, milliers == 1 ? "mille" : moinsDeMille((int) milliers, false) + " mille");
        }
        if (reste > 0) {
            ajouter(sb, moinsDeMille((int) reste, true));
        }
        return sb.toString();
    }

    private static void ajouter(StringBuilder sb, String s) {
        if (sb.length() > 0) {
            sb.append(' ');
        }
        sb.append(s);
    }

    /** @param pluriel vrai si « cents » / « quatre-vingts » peuvent prendre un s (fin de nombre, ou devant million). */
    private static String moinsDeMille(int n, boolean pluriel) {
        int centaines = n / 100;
        int reste = n % 100;
        StringBuilder sb = new StringBuilder();
        if (centaines > 0) {
            if (centaines > 1) {
                sb.append(UNITES[centaines]).append(' ');
            }
            sb.append("cent");
            if (centaines > 1 && reste == 0 && pluriel) {
                sb.append('s');
            }
        }
        if (reste > 0) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(moinsDeCent(reste, pluriel));
        }
        return sb.toString();
    }

    private static String moinsDeCent(int n, boolean pluriel) {
        if (n <= 16) {
            return UNITES[n];
        }
        if (n < 20) {
            return "dix-" + UNITES[n - 10];
        }
        int d = n / 10;
        int u = n % 10;
        if (d == 7 || d == 9) {
            String base = d == 7 ? "soixante" : "quatre-vingt";
            int r = 10 + u;
            String suite = r <= 16 ? UNITES[r] : "dix-" + UNITES[r - 10];
            return base + (d == 7 && u == 1 ? " et " : "-") + suite;
        }
        if (d == 8) {
            return u == 0 ? (pluriel ? "quatre-vingts" : "quatre-vingt") : "quatre-vingt-" + UNITES[u];
        }
        if (u == 0) {
            return DIZAINES[d];
        }
        return DIZAINES[d] + (u == 1 ? " et " : "-") + UNITES[u];
    }
}
