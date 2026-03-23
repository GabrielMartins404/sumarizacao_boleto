package com.bolto.bolto.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bolto.bolto.domain.beneficiario.Beneficiario;
import com.bolto.bolto.domain.beneficiario.RequestBeneficiarioDTO;
import com.bolto.bolto.domain.beneficiario.ResponseBeneficiarioDTO;
import com.bolto.bolto.domain.boleto.ResponseIABoletoDTO;
import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.repositories.BeneficiarioRepository;

import com.bolto.bolto.services.exceptions.ResourceNotFoundException;
import com.bolto.bolto.services.interfaces.IBeneficiarioServices;
import com.bolto.bolto.services.interfaces.IUsuarioServices;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BeneficiarioServices implements IBeneficiarioServices {
    private final BeneficiarioRepository beneficiarioRepository;
    private final IUsuarioServices usuarioServices;

    @Override
    @Transactional(readOnly = true)
    public Beneficiario buscarBeneficiarioPorId(@NonNull Long id) {
        Optional<Beneficiario> beneficiario = this.beneficiarioRepository.findById(id);
        return beneficiario
                .orElseThrow(
                        () -> new ResourceNotFoundException("O Beneficiario com id: " + id + " não foi localizado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResponseBeneficiarioDTO> buscarBeneficiariosPorUsuario(Pageable pageable) {
        Usuario usuario = this.usuarioServices.buscarUsuarioLogado();

        Page<Beneficiario> beneficiariosPage = this.beneficiarioRepository.findByUsuario(usuario, pageable);

        return beneficiariosPage
                .map(beneficiario -> ResponseBeneficiarioDTO.fromEntity(beneficiario))
                .getContent();
    }

    @Override
    @Transactional
    public Beneficiario cadastrarCasoNaoExista(ResponseIABoletoDTO dto, Usuario usuario) {
        if (this.beneficiarioRepository.existsByCpfCnpjAndUsuario(dto.cpfCnpjBeneficiario(), usuario)) {
            return this.beneficiarioRepository.findByCpfCnpjAndUsuario(dto.cpfCnpjBeneficiario(), usuario);
        }
        Beneficiario beneficiario = new Beneficiario();
        beneficiario.configurarCadastroBeneficiario(RequestBeneficiarioDTO.fromResponseBoletoIADTO(dto), usuario);
        return this.beneficiarioRepository.save(beneficiario);
    }

    @Override
    @Transactional
    public void cadastrarBeneficiario(RequestBeneficiarioDTO dto) {
        Usuario usuario = this.usuarioServices.buscarUsuarioLogado();

        Beneficiario beneficiario = new Beneficiario();
        beneficiario.configurarCadastroBeneficiario(dto, usuario);
        this.beneficiarioRepository.save(beneficiario);
    }

    @Override
    @Transactional
    public void atualizarBeneficiario(Long id, RequestBeneficiarioDTO dto) {
        Beneficiario beneficiario = this.buscarBeneficiarioPorId(id);
        beneficiario.configurarCadastroBeneficiario(dto, beneficiario.getUsuario());
        this.beneficiarioRepository.save(beneficiario);
    }

    @Override
    @Transactional
    public void deletarBeneficiario(Long id) {
        Beneficiario beneficiario = this.buscarBeneficiarioPorId(id);
        this.beneficiarioRepository.delete(beneficiario);
    }
}
