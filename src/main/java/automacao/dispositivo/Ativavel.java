package automacao.dispositivo;

public interface Ativavel extends Controlavel {

    void ativar();

    void desativar();

    boolean isAtivo();
}
