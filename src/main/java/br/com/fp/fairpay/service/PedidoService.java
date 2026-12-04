/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.fp.fairpay.service;

/**
 *
 * @author sesi3dib
 */
import br.com.fp.fairpay.dto.ConfirmacaoPedidoDTO;
import br.com.fp.fairpay.dto.PedidoCreateDTO;
import br.com.fp.fairpay.dto.PedidoDTO;
import br.com.fp.fairpay.exception.RecursoNaoEncontradoException;
import br.com.fp.fairpay.exception.RegraNegocioException;
import br.com.fp.fairpay.model.EmpresaContratante;
import br.com.fp.fairpay.model.Pedido;
import br.com.fp.fairpay.model.StatusPedido;
import br.com.fp.fairpay.model.Usuario;
import br.com.fp.fairpay.repository.EmpresaContratanteRepository;
import br.com.fp.fairpay.repository.PedidoRepository;
import br.com.fp.fairpay.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PedidoService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmpresaContratanteRepository empresaRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         UsuarioRepository usuarioRepository,
                         EmpresaContratanteRepository empresaRepository) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.empresaRepository = empresaRepository;
    }

    @Transactional(readOnly = true)
    public List<PedidoDTO> listarTodos() {
        return pedidoRepository.findAll()
                .stream()
                .map(pedido -> toDTO(pedido, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PedidoDTO buscarPorId(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado com o ID: " + id));
        return toDTO(pedido, false);
    }

    @Transactional(readOnly = true)
    public List<PedidoDTO> listarPorUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado com o ID: " + usuarioId);
        }
        return pedidoRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(pedido -> toDTO(pedido, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PedidoDTO> listarPorEmpresa(Long empresaId) {
        if (!empresaRepository.existsById(empresaId)) {
            throw new RecursoNaoEncontradoException("Empresa contratante não encontrada com o ID: " + empresaId);
        }
        return pedidoRepository.findByEmpresaContratanteId(empresaId)
                .stream()
                .map(pedido -> toDTO(pedido, false))
                .collect(Collectors.toList());
    }

    @Transactional
    public PedidoDTO criarPedido(PedidoCreateDTO dto) {
        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuário não encontrado com o ID: " + dto.getUsuarioId()));

        EmpresaContratante empresa = empresaRepository.findById(dto.getEmpresaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Empresa contratante não encontrada com o ID: " + dto.getEmpresaId()));

        Pedido pedido = new Pedido();
        pedido.setItens(dto.getItens());
        pedido.setPreco(dto.getPreco());
        pedido.setCodigoConfirmacao(String.format("%06d", RANDOM.nextInt(1000000)));
        pedido.setStatus(StatusPedido.PENDENTE);
        pedido.setUsuario(usuario);
        pedido.setEmpresaContratante(empresa);

        Pedido salvo = pedidoRepository.save(pedido);
        return toDTO(salvo, true);
    }

    @Transactional
    public boolean validarEFinalizarEntrega(Long pedidoId, ConfirmacaoPedidoDTO dto) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado com o ID: " + pedidoId));

        if (pedido.getStatus() == StatusPedido.ENTREGUE) {
            throw new RegraNegocioException("Este pedido já foi finalizado!");
        }

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RegraNegocioException("Não é possível confirmar um pedido cancelado!");
        }

        if (pedido.getCodigoConfirmacao() != null && pedido.getCodigoConfirmacao().equals(dto.getCodigo())) {
            pedido.setStatus(StatusPedido.ENTREGUE);
            pedidoRepository.save(pedido);
            return true;
        }

        return false;
    }

    @Transactional
    public PedidoDTO cancelarPedido(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado com o ID: " + pedidoId));

        if (pedido.getStatus() == StatusPedido.ENTREGUE) {
            throw new RegraNegocioException("Não é possível cancelar um pedido que já foi entregue!");
        }

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RegraNegocioException("Este pedido já está cancelado!");
        }

        pedido.setStatus(StatusPedido.CANCELADO);
        Pedido atualizado = pedidoRepository.save(pedido);
        return toDTO(atualizado, false);
    }

    private PedidoDTO toDTO(Pedido pedido, boolean exibirPin) {
        Long usuarioId = (pedido.getUsuario() != null) ? pedido.getUsuario().getId() : null;
        String nomeUsuario = (pedido.getUsuario() != null) ? pedido.getUsuario().getNome() : null;
        Long empresaId = (pedido.getEmpresaContratante() != null) ? pedido.getEmpresaContratante().getId() : null;
        String pin = exibirPin ? pedido.getCodigoConfirmacao() : "******";

        return new PedidoDTO(
                pedido.getId(),
                pedido.getItens(),
                pedido.getPreco(),
                pin,
                pedido.getStatus(),
                usuarioId,
                nomeUsuario,
                empresaId
        );
    }
}