package br.com.transcarga.persistencia;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Frete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String origem; // Novo campo
    private String destino;
    private double peso;
    private String dimensoes; // Novo campo
    private String descricaoCarga; // Novo campo
    private String transportadora;

    // Status possíveis: PENDENTE, ACEITO, RECUSADO, EM_TRANSITO, SAINDO_ENTREGA, ENTREGUE, CANCELADO
    private String status = "PENDENTE";

    private String clienteUsername; // Para vincular ao Cliente que solicitou
    private String motivoRecusa; // Preenchido se status for RECUSADO
    private Double valor; // Faturamento

    private LocalDate dataSolicitacao;
    private LocalDate dataPrevisaoChegada;

    // Construtor
    public Frete() {
        this.dataSolicitacao = LocalDate.now();
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrigem() { return origem; }
    public void setOrigem(String origem) { this.origem = origem; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }
    public String getDimensoes() { return dimensoes; }
    public void setDimensoes(String dimensoes) { this.dimensoes = dimensoes; }
    public String getDescricaoCarga() { return descricaoCarga; }
    public void setDescricaoCarga(String descricaoCarga) { this.descricaoCarga = descricaoCarga; }
    public String getTransportadora() { return transportadora; }
    public void setTransportadora(String transportadora) { this.transportadora = transportadora; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getClienteUsername() { return clienteUsername; }
    public void setClienteUsername(String clienteUsername) { this.clienteUsername = clienteUsername; }
    public String getMotivoRecusa() { return motivoRecusa; }
    public void setMotivoRecusa(String motivoRecusa) { this.motivoRecusa = motivoRecusa; }
    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }
    public LocalDate getDataSolicitacao() { return dataSolicitacao; }
    public void setDataSolicitacao(LocalDate dataSolicitacao) { this.dataSolicitacao = dataSolicitacao; }
    public LocalDate getDataPrevisaoChegada() { return dataPrevisaoChegada; }
    public void setDataPrevisaoChegada(LocalDate dataPrevisaoChegada) { this.dataPrevisaoChegada = dataPrevisaoChegada; }
}