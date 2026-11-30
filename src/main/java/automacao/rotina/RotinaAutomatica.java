package automacao.rotina;

import automacao.comando.Comando;
import automacao.comando.MacroComando;
import automacao.mediator.CentralAutomacao;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class RotinaAutomatica {

    private final String nome;
    protected final CentralAutomacao central;
    private final List<Comando> comandosPlanejados = new ArrayList<>();

    protected RotinaAutomatica(String nome, CentralAutomacao central) {
        this.nome = nome;
        this.central = central;
    }

    public final Optional<Comando> executar() {
        log("iniciando");
        if (!podeExecutar()) {
            log("cancelada");
            return Optional.empty();
        }

        comandosPlanejados.clear();
        prepararAmbiente();
        acionarDispositivos();

        Optional<Comando> execucao = Optional.empty();
        if (comandosPlanejados.isEmpty()) {
            log("nenhum dispositivo para acionar");
        } else {
            Comando macro = new MacroComando(nome, comandosPlanejados);
            macro.executar();
            execucao = Optional.of(macro);
        }

        finalizar();
        return execucao;
    }

    public final void desfazer(Comando execucao) {
        log("desfazendo");
        execucao.desfazer();
    }

    protected boolean podeExecutar() {
        return true;
    }

    protected abstract void prepararAmbiente();

    protected abstract void acionarDispositivos();

    protected void finalizar() {
        log("concluída");
    }

    protected final void adicionar(Comando comando) {
        comandosPlanejados.add(comando);
    }

    public String getNome() {
        return nome;
    }

    protected void log(String mensagem) {
        System.out.println("[Rotina " + nome + "] " + mensagem);
    }
}
