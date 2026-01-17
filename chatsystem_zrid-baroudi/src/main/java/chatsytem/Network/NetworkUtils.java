package chatsytem.Network;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

/**
 * Utilitaires réseau (helper statique)
 *
 * On utilise une classe utilitaire comme ça:
 * - Nous n'avons aucun état à stocker : on expose des méthodes réutilisables
 * - On a des méthodes statique donc plus besoin d'instancier la classe
 *
 * Cette classe permet de déterminer l'adresse IP locale "réelle"
 * (c.-à-d. non-loopback) de la machine, utile pour l'affichage, la découverte
 * sur le réseau, ou l'initialisation de services.
 */
public class NetworkUtils {

    /**
     * Renvoie une adresse IPv4 locale "utilisable" (non loopback) si possible.
     *
     * Les différentes étapes suivies sont:
     * - Parcourir des interfaces réseau disponibles.
     * - Ignorer les interfaces down (pas actives) et loopback.
     * - Choisir la première adresse IPv4 trouvée dans chaque interface.
     *
     *
     * @return InetAddress IPv4 non-loopback si trouvée, sinon l'adresse loopback en fallback
     * @throws SocketException si l'énumération des interfaces échoue
     */
    public static InetAddress getRealLocalIP() throws SocketException {
        Enumeration<NetworkInterface> nets = NetworkInterface.getNetworkInterfaces();

        while (nets.hasMoreElements()) {
            NetworkInterface ni = nets.nextElement();
            if (ni.isLoopback() || !ni.isUp()) continue;
            Enumeration<InetAddress> addrs = ni.getInetAddresses();
            while (addrs.hasMoreElements()) {
                InetAddress addr = addrs.nextElement();

                if (addr instanceof Inet4Address) {
                    return addr;
                }
            }
        }
        return InetAddress.getLoopbackAddress();
    }
}
