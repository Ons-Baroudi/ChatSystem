package chatsytem.Model;

/**
 * Interface d'écoute (pattern Observer) pour recevoir des retours du modèle.
 *
 * Idée :
 * - Toute classe ( une Vue ou un Contrôleur) qui veut être notifiée par le modèle
 *   doit implémenter cette interface.
 * - Le modèle appelle ensuite callModelResponse(ModelResponse) pour transmettre
 *   un résultat (succès/échec + message).
 */
public interface ModelListener {

    /**
     * Callback appelé par le modèle pour notifier un résultat.
     *
     * @param response objet contenant les informations de retour (ex: succès/échec, message)
     */
    void callModelResponse(ModelResponse response);
}
