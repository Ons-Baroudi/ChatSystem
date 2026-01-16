package chatsytem.Network;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

/**
 * Utilitaires réseau (helpers statiques).
 *
 * Pourquoi une classe utilitaire ?
 * - Aucun état à stocker : on expose des méthodes réutilisables.
 * - Méthode {@code static} : pas besoin d'instancier {@code NetworkUtils}.
 *
 * Cette classe aide notamment à déterminer l'adresse IP locale "réelle"
 * (c.-à-d. non-loopback) de la machine, utile pour l'affichage, la découverte
 * sur le réseau, ou l'initialisation de services.
 */
public class NetworkUtils {

    /**
     * Renvoie une adresse IPv4 locale "utilisable" (non loopback) si possible.
     *
     * Logique :
     * - Parcourt les interfaces réseau disponibles.
     * - Ignore les interfaces down (pas actives) et loopback.
     * - Dans chaque interface, choisit la première adresse IPv4 trouvée.
     *
     *  à connaître :
     * - Si plusieurs interfaces sont actives (Wi-Fi + Ethernet + VPN), cette méthode
     *   renvoie la première IPv4 rencontrée (ce n'est pas forcément "la bonne" selon le cas).
     * - Ignore volontairement IPv6.
     * - Sur certaines machines, l'ordre des interfaces peut varier.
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
