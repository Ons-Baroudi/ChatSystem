package chatsytem.Model;

/**
 * Objet de retour standard du modèle (pattern MVC/MV*).
 *
 * Utilité :
 * - Transporter un résultat simple d'opération : succès/échec + message explicatif.
 * - Immuable : champs {@code final} initialisés au constructeur, pas de setters.
 *
 * Exemple :
 * - new ModelResponse(true, "Username updated");
 * - new ModelResponse(false, "Username already taken");
 */
public class ModelResponse {

    /** Indique si l'opération demandée s'est terminée avec succès. */
    private final boolean success;

    /** Message explicatif (information, cause d'erreur, etc.). */
    private final String message;

    /**
     * Construit une réponse du modèle.
     *
     * @param success true si succès, false sinon
     * @param message message informatif (peut être utilisé pour l'UI/logs)
     */
    public ModelResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    /**
     * @return true si l'opération a réussi, false sinon
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * @return message associé à la réponse (info ou erreur)
     */
    public String getMessage() {
        return message;
    }
}
