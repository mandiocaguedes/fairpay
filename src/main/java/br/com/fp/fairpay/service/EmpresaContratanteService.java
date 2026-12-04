/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.fp.fairpay.service;

/**
 *
 * @author sesi3dib
 */
import br.com.fp.fairpay.dto.EmpresaContratanteCreateDTO;
import br.com.fp.fairpay.dto.EmpresaContratanteDTO;
import br.com.fp.fairpay.exception.RecursoNaoEncontradoException;
import br.com.fp.fairpay.exception.RegraNegocioException;
import br.com.fp.fairpay.model.EmpresaContratante;
import br.com.fp.fairpay.repository.EmpresaContratanteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmpresaContratanteService {

    private final EmpresaContratanteRepository empresaRepository;

    public EmpresaContratanteService(EmpresaContratanteRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @Transactional(readOnly = true)
    public List<EmpresaContratanteDTO> listarTodas() {
        return empresaRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EmpresaContratanteDTO buscarPorId(Long id) {
        EmpresaContratante empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa contratante não encontrada com o ID: " + id));
        return toDTO(empresa);
    }

    @Transactional
    public EmpresaContratanteDTO criar(EmpresaContratanteCreateDTO dto) {
        if (empresaRepository.existsByCnpj(dto.getCnpj())) {
            throw new RegraNegocioException("Já existe uma empresa cadastrada com este CNPJ.");
        }
        if (empresaRepository.existsByEmail(dto.getEmail())) {
            throw new RegraNegocioException("Já existe uma empresa cadastrada com este e-mail.");
        }

        EmpresaContratante empresa = new EmpresaContratante();
        empresa.setRazaoSocial(dto.getRazaoSocial());
        empresa.setCnpj(dto.getCnpj());
        empresa.setEmail(dto.getEmail());
        empresa.setTelefone(dto.getTelefone());

        EmpresaContratante salva = empresaRepository.save(empresa);
        return toDTO(salva);
    }

    @Transactional
    public EmpresaContratanteDTO atualizar(Long id, EmpresaContratanteCreateDTO dto) {
        EmpresaContratante empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa contratante não encontrada com o ID: " + id));

        if (!empresa.getCnpj().equals(dto.getCnpj()) && empresaRepository.existsByCnpj(dto.getCnpj())) {
            throw new RegraNegocioException("Já existe outra empresa cadastrada com este CNPJ.");
        }
        if (!empresa.getEmail().equals(dto.getEmail()) && empresaRepository.existsByEmail(dto.getEmail())) {
            throw new RegraNegocioException("Já existe outra empresa cadastrada com este e-mail.");
        }

        empresa.setRazaoSocial(dto.getRazaoSocial());
        empresa.setCnpj(dto.getCnpj());
        empresa.setEmail(dto.getEmail());
        empresa.setTelefone(dto.getTelefone());

        EmpresaContratante atualizada = empresaRepository.save(empresa);
        return toDTO(atualizada);
    }

    @Transactional
    public void deletar(Long id) {
        EmpresaContratante empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa contratante não encontrada com o ID: " + id));
        empresaRepository.delete(empresa);
    }

    private EmpresaContratanteDTO toDTO(EmpresaContratante empresa) {
        return new EmpresaContratanteDTO(
                empresa.getId(),
                empresa.getRazaoSocial(),
                empresa.getCnpj(),
                empresa.getEmail(),
                empresa.getTelefone()
        );
    }
}