/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.fp.fairpay.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ConfirmacaoPedidoDTO {

    @NotBlank(message = "O código de confirmação é obrigatório")
    @Pattern(regexp = "\\d{6}", message = "O código deve conter exatamente 6 dígitos numéricos")
    private String codigo;

    public ConfirmacaoPedidoDTO() {
    }

    public ConfirmacaoPedidoDTO(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
}