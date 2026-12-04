/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.fp.fairpay.dto;

/**
 *
 * @author sesi3dib
 */
import br.com.fp.fairpay.model.StatusPedido;

public class PedidoDTO {

    private Long id;
    private String itens;
    private String preco;
    private String codigoConfirmacao;
    private StatusPedido status;
    private Long usuarioId;
    private String nomeUsuario;
    private Long empresaId;

    public PedidoDTO() {
    }

    public PedidoDTO(Long id, String itens, String preco, String codigoConfirmacao,
                     StatusPedido status, Long usuarioId, String nomeUsuario, Long empresaId) {
        this.id = id;
        this.itens = itens;
        this.preco = preco;
        this.codigoConfirmacao = codigoConfirmacao;
        this.status = status;
        this.usuarioId = usuarioId;
        this.nomeUsuario = nomeUsuario;
        this.empresaId = empresaId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getItens() {
        return itens;
    }

    public void setItens(String itens) {
        this.itens = itens;
    }

    public String getPreco() {
        return preco;
    }

    public void setPreco(String preco) {
        this.preco = preco;
    }

    public String getCodigoConfirmacao() {
        return codigoConfirmacao;
    }

    public void setCodigoConfirmacao(String codigoConfirmacao) {
        this.codigoConfirmacao = codigoConfirmacao;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public Long getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(Long empresaId) {
        this.empresaId = empresaId;
    }
}