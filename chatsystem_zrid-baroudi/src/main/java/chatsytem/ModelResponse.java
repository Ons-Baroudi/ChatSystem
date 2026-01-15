package chatsytem;

public class ModelResponse {
    private final boolean success;
    private final String message ;

    public ModelResponse (boolean success, String message  ){
        this.message = message;
        this.success= success ;
    }

    public boolean isSuccess() {
        return success;
    }
    public String getMessage( ) {
        return  message;
    }

}
