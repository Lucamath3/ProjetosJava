package br.uema.locadora.Services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import br.uema.locadora.Enums.FormaPagamento;
import br.uema.locadora.Model.Utils.Pagamento;
import br.uema.locadora.Repository.LocacaoRepository;
import br.uema.locadora.Repository.PagamentoRepository;

/** Coordena o registro e a quitação de pagamentos de locações. */
public class PagamentoService {
    private final LocacaoRepository locacoes;
    private final PagamentoRepository pagamentos;

    public PagamentoService(LocacaoRepository locacoes, PagamentoRepository pagamentos) {
        this.locacoes = Objects.requireNonNull(locacoes);
        this.pagamentos = Objects.requireNonNull(pagamentos);
    }

    public Pagamento registrar(UUID idLocacao, FormaPagamento forma) {
        Objects.requireNonNull(idLocacao, "A locação é obrigatória.");
        if (forma == null) {
            throw new IllegalArgumentException("Informe a forma de pagamento.");
        }
        BigDecimal valor = locacoes.buscarValorFinal(idLocacao)
                .orElseThrow(() -> new IllegalArgumentException("Locação não encontrada."));
        Pagamento pagamento = new Pagamento(idLocacao, valor, forma);
        if (!pagamentos.salvar(pagamento)) {
            throw new IllegalStateException("Esta locação já possui um pagamento.");
        }
        return pagamento;
    }

    public Pagamento quitar(UUID idLocacao, LocalDate data) {
        if (data == null || data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Informe uma data de pagamento válida, sem data futura.");
        }
        Pagamento pagamento = consultar(idLocacao)
                .orElseThrow(() -> new IllegalArgumentException("Pagamento não encontrado."));
        BigDecimal valorFinal = locacoes.buscarValorFinal(idLocacao)
                .orElseThrow(() -> new IllegalArgumentException("Locação não encontrada."));
        if (valorFinal.compareTo(pagamento.getValor()) != 0)
            throw new IllegalStateException("O valor do pagamento difere do valor final da locação.");
        pagamento.quitar(data);
        if (!pagamentos.atualizar(pagamento)) {
            throw new IllegalStateException("Não foi possível quitar o pagamento.");
        }
        return pagamento;
    }

    public Optional<Pagamento> consultar(UUID idLocacao) { 
        return pagamentos.buscarPorLocacao(idLocacao); 
    }

    public List<Pagamento> listar() { 
        return pagamentos.listar(); 
    }
}
