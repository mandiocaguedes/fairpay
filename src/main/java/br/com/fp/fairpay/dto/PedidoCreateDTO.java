/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.fp.fairpay.dto;

/**
 *
 * @author sesi3dib
 */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PedidoCreateDTO {

    @NotBlank(message = "Os itens do pedido são obrigatórios")
    @Size(max = 150, message = "A descrição dos itens deve ter no máximo 150 caracteres")
    private String itens;

    @NotBlank(message = "O preço é obrigatório")
    @Size(max = 50, message = "O preço deve ter no máximo 50 caracteres")
    private String preco;

    @NotNull(message = "O ID do usuário é obrigatório")
    private Long usuarioId;

    @NotNull(message = "O ID da empresa contratante é obrigatório")
    private Long empresaId;

    public PedidoCreateDTO() {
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

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(Long empresaId) {
        this.empresaId = empresaId;
    }
}