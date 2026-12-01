package exception;

/**
 * Lancee quand un utilisateur essaie d'emprunter un document
 * alors qu'il a deja atteint le nombre maximum d'emprunts simultanes.
 */
public class LimiteEmpruntDepasseeException extends BibliothequeException {
    private final int limite;

    public LimiteEmpruntDepasseeException(int limite) {
        super("Limite de " + limite + " emprunts simultanes atteinte. "
                + "Retournez un document avant d'en emprunter un autre.");
        this.limite = limite;
    }

    public int getLimite() {
        return limite;
    }
}
