package chatsytem;

import chatsytem.Controller.ChatSystemController;

/**
 * Point d'entrée (launcher) de l'application ChatSystem.
 *
 * Responsabilités :
 * - Lire les arguments de la ligne de commande
 * - Appliquer une valeur par défaut si l'argument est absent ou invalide
 * - Démarrer le contrôleur principal
 *

 */
public final class App {

  /**
   * Port TCP par défaut.
   *
   * utilisée au démarrage, partagée par toutes les exécutions de {@code main}.
   */
  private static final int DEFAULT_TCP_PORT = 5002;

  /**
   * Démarre l'application.
   *
   * Attendu :
   * - args[0] (optionnel) : port TCP sur lequel le serveur local écoutera
   *
   * Stratégie de validation :
   * - si l'argument est absent : utilisation du port par défaut
   * - si l'argument n'est pas un entier : fallback sur le port par défaut
   *

   * @param args arguments de la ligne de commande
   */
  public static void main(String[] args) {
    int tcpPort = parseTcpPortOrDefault(args, DEFAULT_TCP_PORT);
    new ChatSystemController(tcpPort).start();
  }

  /**
   * Extrait le port TCP depuis les arguments, sinon retourne une valeur par défaut.
   *

   * @param args arguments CLI
   * @param defaultPort port par défaut si args est vide ou invalide
   * @return un port TCP valide (ou le port par défaut)
   */
  private static int parseTcpPortOrDefault(String[] args, int defaultPort) {
    if (args == null || args.length < 1) return defaultPort;

    try {
      return Integer.parseInt(args[0]);
    } catch (NumberFormatException e) {
      System.out.println("Invalid TCP port, using default " + defaultPort);
      return defaultPort;
    }
  }

  /**
   * Constructeur privé pour empêcher l'instanciation.
   *
   
   */
  private App() {
  }
}

