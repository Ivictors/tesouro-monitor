package br.com.tesouromonitor.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.tesouromonitor.domain.AtivoCarteira;
import br.com.tesouromonitor.domain.CotacaoDiaria;
import br.com.tesouromonitor.repository.AlertaMonitoramentoRepository;
import br.com.tesouromonitor.repository.AtivoCarteiraRepository;
import br.com.tesouromonitor.repository.CotacaoDiariaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "tesouro.monitoramento.limite-agio-percentual=7.25")
@AutoConfigureMockMvc
class ResumoCarteiraLimiteCustomizadoControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AtivoCarteiraRepository ativoRepository;
    @Autowired
    private CotacaoDiariaRepository cotacaoRepository;
    @Autowired
    private AlertaMonitoramentoRepository alertaRepository;

    @BeforeEach
    void prepararCarteira() {
        alertaRepository.deleteAll();
        cotacaoRepository.deleteAll();
        ativoRepository.deleteAll();
        AtivoCarteira ativo = ativoRepository.save(new AtivoCarteira(null, "Tesouro Selic - 2031-03-01",
                LocalDate.of(2026, 1, 10), new BigDecimal("0.10"),
                new BigDecimal("100.00"), new BigDecimal("2.00")));
        cotacaoRepository.save(new CotacaoDiaria(null, ativo.getNomeTitulo(), LocalDate.of(2026, 10, 2),
                new BigDecimal("0.10"), new BigDecimal("104.00"), new BigDecimal("105.00")));
    }

    @Test
    void informaLimiteConfiguradoEDeixaPosicaoAbaixoDele() throws Exception {
        mockMvc.perform(get("/api/ativos/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posicoes[0].variacaoPercentual").value(5.00))
                .andExpect(jsonPath("$.posicoes[0].limitePercentual").value(7.25))
                .andExpect(jsonPath("$.posicoes[0].situacaoMonitoramento").value("ABAIXO_LIMITE"));
    }
}
