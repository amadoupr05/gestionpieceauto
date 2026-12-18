package ci.globux.pieces.commun;

/** Exception levée lorsqu'une règle de gestion n'est pas respectée ; son message est affiché à l'utilisateur. */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
