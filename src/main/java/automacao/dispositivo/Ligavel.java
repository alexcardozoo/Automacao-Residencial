package automacao.dispositivo;

public interface Ligavel extends Controlavel {

    void ligar();

    void desligar();

    boolean isLigado();
}
