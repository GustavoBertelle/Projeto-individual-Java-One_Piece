package school.sptech.exceptions;

public class BancoDadosException extends RuntimeException {
    public BancoDadosException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
