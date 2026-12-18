package ci.globux.pieces;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Point d'entrée de l'application de gestion des magasins de pièces automobiles. */
@SpringBootApplication
public class GestionPiecesApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionPiecesApplication.class, args);
    }
}
