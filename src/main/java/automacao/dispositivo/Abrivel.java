package automacao.dispositivo;

public interface Abrivel extends Controlavel {

    void abrir();

    void fechar();

    boolean isAberto();
}
