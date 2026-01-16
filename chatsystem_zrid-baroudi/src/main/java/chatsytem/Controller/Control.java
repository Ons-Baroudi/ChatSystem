package chatsytem.Controller;

import chatsytem.Service.ContactList;
import chatsytem.Model.User;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Couche "métier" qui valide les logins et délègue les opérations à ContactList.
 *
 * Règles actuelles :
 * - Taille du login entre MIN_SIZE_LOGIN et MAX_SIZE_LOGIN
 * - Unicité du login (pas déjà pris dans ContactList)
 *
 * Remarques :
 * - Cette classe écrit encore des messages sur la console (comme ton code original).
 * - J'ai ajouté des garde-fous (null/trim) pour éviter les NPE et les logins vides "  ".
 */
public class Control {

    /** Taille minimale autorisée pour un login. */
    private static final int MIN_SIZE_LOGIN = 3;

    /** Taille maximale autorisée pour un login. */
    private static final int MAX_SIZE_LOGIN = 16;

    /**
     * Vérifie si la taille du login est valide.
     *
     * @param login login à vérifier (supposé non-null)
     * @return true si la taille est entre MIN_SIZE_LOGIN et MAX_SIZE_LOGIN, sinon false
     */
    private boolean is_size_valid(String login) {
        if (login.length() > MAX_SIZE_LOGIN) {
            System.out.println("Login: " + login + " is too long, choose a login shorter than " + MAX_SIZE_LOGIN + "\n");
            return false;
        } else if (login.length() < MIN_SIZE_LOGIN) {
            System.out.println("Login: " + login + " is too short, choose a login longer than " + MIN_SIZE_LOGIN + "\n");
            return false;
        } else {
            return true;
        }
    }

    /**
     * Accès à la liste des contacts (Singleton).
     *
     * @return instance unique de ContactList
     */
    public ContactList getContactList() {
        return ContactList.getInstance();
    }

    /**
     * Helper pour tests unitaires : valide uniquement la taille (pas l'unicité).
     *
     * @param s login à vérifier
     * @return true si la taille est valide
     */
    public boolean validateName(String s) {
        if (s == null) return false;
        return is_size_valid(s.trim());
    }

    /**
     * Vérifie si le login est unique dans la liste des utilisateurs connectés.
     *
     * @param login login (supposé non-null)
     * @return true si le login n'existe pas déjà, sinon false
     */
    private boolean is_unique_in_List(String login) {
        if (ContactList.getInstance().exists(login)) {
            System.out.println("Please choose another login, the login: " + login + " is already taken!\n");
            return false;
        } else {
            System.out.println("Welcome " + login + " ! Login is available :)\n");
            return true;
        }
    }

    /**
     * Vérifie si un login est valide (taille + unicité).
     *
     * @param login login à valider
     * @return true si valide, sinon false
     */
    public boolean is_valid(String login) {
        if (login == null) return false;

        String normalized = login.trim();
        if (normalized.isEmpty()) return false;

        return is_size_valid(normalized) && is_unique_in_List(normalized);
    }

    /**
     * Crée/enregistre un login (si valide) dans ContactList.
     *
     * @param login login souhaité
     * @param userIPadress IP de l'utilisateur
     * @return true si l'utilisateur a été enregistré, sinon false
     */
    public boolean create_login(String login, InetAddress userIPadress) {
        if (userIPadress == null) return false;

        if (is_valid(login)) {
            String normalized = login.trim();

            // NOTE: garde le nom addnewUser pour matcher ton ContactList actuel.
            // Si tu as renommé en addNewUser, remplace la ligne ci-dessous.
            ContactList.getInstance().addnewUser(new User(normalized, userIPadress));

            return true;
        }
        return false;
    }

    /**
     * Met à jour (rename) un login existant.
     *
     * Important : dans ton code original, update_login appelle is_valid(newLogin),
     * ce qui refuse si le newLogin est déjà pris (normal), mais refuse aussi si
     * newLogin == lastLogin (cas no-op). Ici on autorise le no-op.
     *
     * @param lastLogin ancien login
     * @param newLogin nouveau login
     * @param userIPaddress IP de l'utilisateur (non utilisé ici, conservé pour compatibilité)
     * @return true si succès (ou no-op), sinon false
     */
    public boolean update_login(String lastLogin, String newLogin, InetAddress userIPaddress) {
        if (lastLogin == null || newLogin == null) return false;

        String oldL = lastLogin.trim();
        String newL = newLogin.trim();

        if (oldL.isEmpty() || newL.isEmpty()) return false;

        // ✅ Autoriser le no-op (même login)
        if (oldL.equals(newL)) {
            return true;
        }

        // Valider taille + unicité du nouveau login
        if (is_valid(newL)) {
            return ContactList.getInstance().rename(oldL, newL);
        }

        return false;
    }

    /**
     * Déconnecte un utilisateur (libère son login dans ContactList).
     *
     * @param login login à déconnecter
     * @throws UnknownHostException selon l'implémentation de ContactList.disconnect
     */
    public void disconnect(String login) throws UnknownHostException {
        ContactList.getInstance().disconnect(login);
    }
}
