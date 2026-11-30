package automacao.mediator;

import automacao.comando.Comando;
import automacao.comando.ComandoAtivar;
import automacao.comando.ComandoDesligar;
import automacao.comando.ComandoLigar;
import automacao.dispositivo.ArCondicionado;
import automacao.dispositivo.Camera;
import automacao.dispositivo.Dispositivo;
import automacao.dispositivo.Lampada;
import automacao.dispositivo.Portao;
import automacao.visitor.DispositivoVisitor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

public class CentralAutomacao implements MediadorAutomacao {

    private final List<Dispositivo> dispositivos = new ArrayList<>();
    private final Deque<List<Comando>> registros = new ArrayDeque<>();
    private boolean silenciada;

    @Override
    public void registrar(Dispositivo dispositivo) {
        dispositivos.add(dispositivo);
        dispositivo.conectar(this);
    }

    @Override
    public void notificar(Dispositivo origem, Evento evento) {
        if (silenciada) {
            return;
        }
        if (origem instanceof Portao portao) {
            reagirAoPortao(portao, evento);
        } else if (origem instanceof Camera camera) {
            reagirACamera(camera, evento);
        } else if (origem instanceof ArCondicionado ar) {
            reagirAoArCondicionado(ar, evento);
        }
    }

    @Override
    public Reversao registrarReacoes(Runnable acao) {
        List<Comando> reacoes = new ArrayList<>();
        registros.push(reacoes);
        try {
            acao.run();
        } finally {
            registros.pop();
        }
        return inversa -> semReagir(() -> {
            for (int i = reacoes.size() - 1; i >= 0; i--) {
                reacoes.get(i).desfazer();
            }
            inversa.run();
        });
    }

    private void reagir(Comando comando) {
        comando.executar();
        if (!registros.isEmpty()) {
            registros.peek().add(comando);
        }
    }

    private void semReagir(Runnable acao) {
        boolean anterior = silenciada;
        silenciada = true;
        try {
            acao.run();
        } finally {
            silenciada = anterior;
        }
    }

    private void reagirAoPortao(Portao portao, Evento evento) {
        String comodo = portao.getComodo();
        if (evento == Evento.ABERTO) {
            log("portão da " + comodo + " aberto: ativando câmeras e acendendo luzes do local");
            buscarTodos(Camera.class, comodo).forEach(camera -> reagir(new ComandoAtivar(camera)));
            buscarTodos(Lampada.class, comodo).forEach(lampada -> reagir(new ComandoLigar(lampada)));
        } else if (evento == Evento.FECHADO) {
            log("portão da " + comodo + " fechado: apagando luzes do local");
            buscarTodos(Lampada.class, comodo).forEach(lampada -> reagir(new ComandoDesligar(lampada)));
        }
    }

    private void reagirACamera(Camera camera, Evento evento) {
        if (evento == Evento.MOVIMENTO_DETECTADO) {
            String comodo = camera.getComodo();
            log("movimento detectado na " + comodo + ": acendendo luzes do local");
            buscarTodos(Lampada.class, comodo).forEach(lampada -> reagir(new ComandoLigar(lampada)));
        }
    }

    private void reagirAoArCondicionado(ArCondicionado ar, Evento evento) {
        if (evento == Evento.LIGADO) {
            buscarTodos(Portao.class).stream()
                    .filter(Portao::isAberto)
                    .forEach(portao -> log("aviso: " + ar.getIdentificacao()
                            + " ligado com " + portao.getIdentificacao() + " aberto"));
        }
    }

    public <V extends DispositivoVisitor> V aplicar(V visitor) {
        dispositivos.forEach(dispositivo -> dispositivo.aceitar(visitor));
        return visitor;
    }

    public List<Dispositivo> getDispositivos() {
        return Collections.unmodifiableList(dispositivos);
    }

    public <T extends Dispositivo> List<T> buscarTodos(Class<T> tipo) {
        return dispositivos.stream()
                .filter(tipo::isInstance)
                .map(tipo::cast)
                .toList();
    }

    public <T extends Dispositivo> List<T> buscarTodos(Class<T> tipo, String comodo) {
        return buscarTodos(tipo).stream()
                .filter(d -> d.getComodo().equalsIgnoreCase(comodo))
                .toList();
    }

    public <T extends Dispositivo> Optional<T> buscar(Class<T> tipo, String comodo) {
        return buscarTodos(tipo, comodo).stream().findFirst();
    }

    private void log(String mensagem) {
        System.out.println("[Central] " + mensagem);
    }
}
