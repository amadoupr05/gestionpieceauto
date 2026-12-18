package ci.globux.pieces.commun;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;

/**
 * Générateur de QR codes (norme ISO/IEC 18004), sans dépendance externe.
 * Mode octet (UTF-8), niveau de correction d'erreur M (≈ 15 %), versions 1 à 40, choix automatique du masque.
 * Sorties : matrice de modules, SVG (impression nette à toute taille) ou PNG.
 */
public final class QrCode {

    /** Codewords de correction par bloc, niveau M, versions 1 à 40. */
    private static final int[] ECC_PAR_BLOC = {10, 16, 26, 18, 24, 16, 18, 22, 22, 26, 30, 22, 22, 24, 24, 28, 28, 26, 26,
            26, 26, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28};
    /** Nombre de blocs de correction, niveau M, versions 1 à 40. */
    private static final int[] NB_BLOCS = {1, 1, 1, 2, 2, 4, 4, 4, 5, 5, 5, 8, 9, 9, 10, 10, 11, 13, 14, 16, 17, 17, 18,
            20, 21, 23, 25, 26, 28, 29, 31, 33, 35, 37, 38, 40, 43, 45, 47, 49};
    private static final int BITS_FORMAT_M = 0;

    private final int version;
    private final int taille;
    private final boolean[][] modules;     // [y][x], vrai = module noir
    private final boolean[][] fonction;    // modules réservés (repères, synchronisation, format…)

    private QrCode(int version) {
        this.version = version;
        this.taille = version * 4 + 17;
        this.modules = new boolean[taille][taille];
        this.fonction = new boolean[taille][taille];
    }

    // ================================================================== API

    /** Encode le texte (UTF-8) dans le plus petit QR code possible. */
    public static QrCode encoder(String texte) {
        byte[] donnees = texte.getBytes(StandardCharsets.UTF_8);
        int version = 1;
        while (true) {
            int capaciteBits = codewordsDonnees(version) * 8;
            int bitsNecessaires = 4 + (version <= 9 ? 8 : 16) + donnees.length * 8;
            if (bitsNecessaires <= capaciteBits) {
                break;
            }
            if (++version > 40) {
                throw new IllegalArgumentException("Texte trop long pour un QR code (" + donnees.length + " octets).");
            }
        }
        QrCode qr = new QrCode(version);
        qr.dessinerMotifsFixes();
        qr.placerDonnees(qr.ajouterCorrection(qr.flux(donnees)));
        qr.appliquerMeilleurMasque();
        return qr;
    }

    public int getTaille() {
        return taille;
    }

    public int getVersion() {
        return version;
    }

    public boolean noir(int x, int y) {
        return x >= 0 && y >= 0 && x < taille && y < taille && modules[y][x];
    }

    /** SVG carré (marge de 4 modules) ; taillePx = côté affiché en pixels. */
    public String svg(int taillePx) {
        int bord = 4;
        int cote = taille + 2 * bord;
        StringBuilder chemin = new StringBuilder();
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                if (modules[y][x]) {
                    chemin.append('M').append(x + bord).append(',').append(y + bord).append("h1v1h-1z");
                }
            }
        }
        return "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 " + cote + " " + cote + "\" width=\"" + taillePx
                + "\" height=\"" + taillePx + "\" shape-rendering=\"crispEdges\" role=\"img\" aria-label=\"QR code\">"
                + "<rect width=\"100%\" height=\"100%\" fill=\"#fff\"/><path fill=\"#000\" d=\"" + chemin + "\"/></svg>";
    }

    /** Image PNG (marge de 4 modules), échelle = pixels par module. */
    public byte[] png(int echelle) throws IOException {
        int bord = 4;
        int cote = (taille + 2 * bord) * echelle;
        BufferedImage img = new BufferedImage(cote, cote, BufferedImage.TYPE_BYTE_BINARY);
        for (int y = 0; y < cote; y++) {
            for (int x = 0; x < cote; x++) {
                boolean n = noir(x / echelle - bord, y / echelle - bord);
                img.setRGB(x, y, n ? 0xFF000000 : 0xFFFFFFFF);
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    // ================================================================== motifs fixes

    private void poser(int x, int y, boolean noir) {
        modules[y][x] = noir;
        fonction[y][x] = true;
    }

    private void dessinerMotifsFixes() {
        for (int i = 0; i < taille; i++) {           // lignes de synchronisation
            poser(6, i, i % 2 == 0);
            poser(i, 6, i % 2 == 0);
        }
        reperePosition(3, 3);
        reperePosition(taille - 4, 3);
        reperePosition(3, taille - 4);
        int[] pos = positionsAlignement();
        int n = pos.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                boolean coin = (i == 0 && j == 0) || (i == 0 && j == n - 1) || (i == n - 1 && j == 0);
                if (!coin) {
                    repereAlignement(pos[i], pos[j]);
                }
            }
        }
        dessinerFormat(0);        // réserve les zones de format (valeur définitive après le choix du masque)
        dessinerVersion();
    }

    private void reperePosition(int cx, int cy) {
        for (int dy = -4; dy <= 4; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                int d = Math.max(Math.abs(dx), Math.abs(dy));
                int x = cx + dx;
                int y = cy + dy;
                if (x >= 0 && x < taille && y >= 0 && y < taille) {
                    poser(x, y, d != 2 && d != 4);
                }
            }
        }
    }

    private void repereAlignement(int cx, int cy) {
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                poser(cx + dx, cy + dy, Math.max(Math.abs(dx), Math.abs(dy)) != 1);
            }
        }
    }

    private int[] positionsAlignement() {
        if (version == 1) {
            return new int[0];
        }
        int nb = version / 7 + 2;
        int pas = version == 32 ? 26 : (version * 4 + nb * 2 + 1) / (nb * 2 - 2) * 2;
        int[] r = new int[nb];
        r[0] = 6;
        for (int i = nb - 1, p = taille - 7; i >= 1; i--, p -= pas) {
            r[i] = p;
        }
        return r;
    }

    private static boolean bit(int v, int i) {
        return ((v >>> i) & 1) != 0;
    }

    private void dessinerFormat(int masque) {
        int donnees = BITS_FORMAT_M << 3 | masque;
        int reste = donnees;
        for (int i = 0; i < 10; i++) {
            reste = (reste << 1) ^ ((reste >>> 9) * 0x537);
        }
        int bits = (donnees << 10 | reste) ^ 0x5412;
        for (int i = 0; i <= 5; i++) {
            poser(8, i, bit(bits, i));
        }
        poser(8, 7, bit(bits, 6));
        poser(8, 8, bit(bits, 7));
        poser(7, 8, bit(bits, 8));
        for (int i = 9; i < 15; i++) {
            poser(14 - i, 8, bit(bits, i));
        }
        for (int i = 0; i < 8; i++) {
            poser(taille - 1 - i, 8, bit(bits, i));
        }
        for (int i = 8; i < 15; i++) {
            poser(8, taille - 15 + i, bit(bits, i));
        }
        poser(8, taille - 8, true);   // module noir obligatoire
    }

    private void dessinerVersion() {
        if (version < 7) {
            return;
        }
        int reste = version;
        for (int i = 0; i < 12; i++) {
            reste = (reste << 1) ^ ((reste >>> 11) * 0x1F25);
        }
        int bits = version << 12 | reste;
        for (int i = 0; i < 18; i++) {
            boolean b = bit(bits, i);
            int a = taille - 11 + i % 3;
            int c = i / 3;
            poser(a, c, b);
            poser(c, a, b);
        }
    }

    // ================================================================== données

    private static int modulesDonneesBruts(int v) {
        int r = (16 * v + 128) * v + 64;
        if (v >= 2) {
            int nb = v / 7 + 2;
            r -= (25 * nb - 10) * nb - 55;
            if (v >= 7) {
                r -= 36;
            }
        }
        return r;
    }

    private static int codewordsDonnees(int v) {
        return modulesDonneesBruts(v) / 8 - ECC_PAR_BLOC[v - 1] * NB_BLOCS[v - 1];
    }

    /** Flux de bits : mode octet, longueur, données, terminateur, octets de remplissage. */
    private byte[] flux(byte[] donnees) {
        int capacite = codewordsDonnees(version);
        BitBuffer bb = new BitBuffer(capacite * 8);
        bb.ajouter(0b0100, 4);
        bb.ajouter(donnees.length, version <= 9 ? 8 : 16);
        for (byte b : donnees) {
            bb.ajouter(b & 0xFF, 8);
        }
        bb.ajouter(0, Math.min(4, capacite * 8 - bb.longueur));
        bb.ajouter(0, (8 - bb.longueur % 8) % 8);
        for (int pad = 0xEC; bb.longueur < capacite * 8; pad ^= 0xEC ^ 0x11) {
            bb.ajouter(pad, 8);
        }
        return bb.octets();
    }

    private static final class BitBuffer {
        private final byte[] tampon;
        private int longueur;

        BitBuffer(int capaciteBits) {
            tampon = new byte[(capaciteBits + 7) / 8];
        }

        void ajouter(int valeur, int nbBits) {
            for (int i = nbBits - 1; i >= 0; i--, longueur++) {
                if (((valeur >>> i) & 1) != 0) {
                    tampon[longueur >>> 3] |= (byte) (0x80 >>> (longueur & 7));
                }
            }
        }

        byte[] octets() {
            return tampon;
        }
    }

    /** Découpe en blocs, ajoute la correction Reed-Solomon et entrelace. */
    private byte[] ajouterCorrection(byte[] donnees) {
        int nbBlocs = NB_BLOCS[version - 1];
        int eccLong = ECC_PAR_BLOC[version - 1];
        int bruts = modulesDonneesBruts(version) / 8;
        int nbCourts = nbBlocs - bruts % nbBlocs;
        int longCourt = bruts / nbBlocs;
        byte[] diviseur = rsDiviseur(eccLong);
        byte[][] blocs = new byte[nbBlocs][];
        for (int i = 0, k = 0; i < nbBlocs; i++) {
            int lgDonnees = longCourt - eccLong + (i < nbCourts ? 0 : 1);
            byte[] dat = java.util.Arrays.copyOfRange(donnees, k, k + lgDonnees);
            k += lgDonnees;
            byte[] ecc = rsReste(dat, diviseur);
            byte[] bloc = new byte[longCourt + 1];
            System.arraycopy(dat, 0, bloc, 0, dat.length);
            System.arraycopy(ecc, 0, bloc, bloc.length - eccLong, eccLong);
            blocs[i] = bloc;
        }
        byte[] resultat = new byte[bruts];
        for (int i = 0, k = 0; i < blocs[0].length; i++) {
            for (int j = 0; j < blocs.length; j++) {
                if (i != longCourt - eccLong || j >= nbCourts) {
                    resultat[k++] = blocs[j][i];
                }
            }
        }
        return resultat;
    }

    private static byte[] rsDiviseur(int degre) {
        byte[] r = new byte[degre];
        r[degre - 1] = 1;
        int racine = 1;
        for (int i = 0; i < degre; i++) {
            for (int j = 0; j < r.length; j++) {
                r[j] = (byte) gfMul(r[j] & 0xFF, racine);
                if (j + 1 < r.length) {
                    r[j] ^= r[j + 1];
                }
            }
            racine = gfMul(racine, 0x02);
        }
        return r;
    }

    private static byte[] rsReste(byte[] donnees, byte[] diviseur) {
        byte[] r = new byte[diviseur.length];
        for (byte b : donnees) {
            int facteur = (b ^ r[0]) & 0xFF;
            System.arraycopy(r, 1, r, 0, r.length - 1);
            r[r.length - 1] = 0;
            for (int i = 0; i < r.length; i++) {
                r[i] ^= (byte) gfMul(diviseur[i] & 0xFF, facteur);
            }
        }
        return r;
    }

    private static int gfMul(int x, int y) {
        int z = 0;
        for (int i = 7; i >= 0; i--) {
            z = (z << 1) ^ ((z >>> 7) * 0x11D);
            z ^= ((y >>> i) & 1) * x;
        }
        return z & 0xFF;
    }

    /** Place les codewords en zigzag dans les modules libres. */
    private void placerDonnees(byte[] donnees) {
        int i = 0;
        for (int droite = taille - 1; droite >= 1; droite -= 2) {
            if (droite == 6) {
                droite = 5;
            }
            for (int vert = 0; vert < taille; vert++) {
                for (int j = 0; j < 2; j++) {
                    int x = droite - j;
                    boolean montant = ((droite + 1) & 2) == 0;
                    int y = montant ? taille - 1 - vert : vert;
                    if (!fonction[y][x] && i < donnees.length * 8) {
                        modules[y][x] = bit(donnees[i >>> 3], 7 - (i & 7));
                        i++;
                    }
                }
            }
        }
    }

    // ================================================================== masques

    private static boolean masque(int m, int x, int y) {
        switch (m) {
            case 0: return (x + y) % 2 == 0;
            case 1: return y % 2 == 0;
            case 2: return x % 3 == 0;
            case 3: return (x + y) % 3 == 0;
            case 4: return (x / 3 + y / 2) % 2 == 0;
            case 5: return x * y % 2 + x * y % 3 == 0;
            case 6: return (x * y % 2 + x * y % 3) % 2 == 0;
            default: return ((x + y) % 2 + x * y % 3) % 2 == 0;
        }
    }

    private void inverserMasque(int m) {
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                if (!fonction[y][x] && masque(m, x, y)) {
                    modules[y][x] = !modules[y][x];
                }
            }
        }
    }

    private void appliquerMeilleurMasque() {
        int meilleur = 0;
        long minPenalite = Long.MAX_VALUE;
        for (int m = 0; m < 8; m++) {
            inverserMasque(m);
            dessinerFormat(m);
            long p = penalite();
            if (p < minPenalite) {
                minPenalite = p;
                meilleur = m;
            }
            inverserMasque(m);   // XOR : réappliquer annule
        }
        inverserMasque(meilleur);
        dessinerFormat(meilleur);
    }

    /** Pénalités de la norme : séries de même couleur, blocs 2×2, motifs de type repère, équilibre noir/blanc. */
    private long penalite() {
        long r = 0;
        for (int sens = 0; sens < 2; sens++) {
            for (int a = 0; a < taille; a++) {
                int serie = 1;
                for (int b = 1; b < taille; b++) {
                    boolean prec = sens == 0 ? modules[a][b - 1] : modules[b - 1][a];
                    boolean cour = sens == 0 ? modules[a][b] : modules[b][a];
                    if (cour == prec) {
                        serie++;
                        if (serie == 5) {
                            r += 3;
                        } else if (serie > 5) {
                            r++;
                        }
                    } else {
                        serie = 1;
                    }
                }
                for (int b = 0; b + 10 < taille; b++) {
                    if (motifRepere(sens, a, b)) {
                        r += 40;
                    }
                }
            }
        }
        for (int y = 0; y < taille - 1; y++) {
            for (int x = 0; x < taille - 1; x++) {
                boolean c = modules[y][x];
                if (c == modules[y][x + 1] && c == modules[y + 1][x] && c == modules[y + 1][x + 1]) {
                    r += 3;
                }
            }
        }
        int noirs = 0;
        for (boolean[] ligne : modules) {
            for (boolean m : ligne) {
                if (m) {
                    noirs++;
                }
            }
        }
        int total = taille * taille;
        int k = (Math.abs(noirs * 20 - total * 10) + total - 1) / total - 1;
        return r + Math.max(0, k) * 10L;
    }

    private static final boolean[] MOTIF_A = {true, false, true, true, true, false, true, false, false, false, false};
    private static final boolean[] MOTIF_B = {false, false, false, false, true, false, true, true, true, false, true};

    private boolean motifRepere(int sens, int a, int debut) {
        boolean okA = true;
        boolean okB = true;
        for (int i = 0; i < 11; i++) {
            boolean v = sens == 0 ? modules[a][debut + i] : modules[debut + i][a];
            okA &= v == MOTIF_A[i];
            okB &= v == MOTIF_B[i];
        }
        return okA || okB;
    }
}
