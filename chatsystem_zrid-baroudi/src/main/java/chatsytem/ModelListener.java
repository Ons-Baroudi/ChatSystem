package chatsytem;

public interface ModelListener {

    //“Toute classe qui veut être avertie par le modèle
    //DOIT implémenter cette méthode.”
    void callModelResponse(ModelResponse Response);
}