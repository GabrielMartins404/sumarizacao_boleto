package com.bolto.bolto.services;

import java.util.Optional;
import java.util.UUID;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bolto.bolto.domain.carteira.Carteira;
import com.bolto.bolto.domain.carteira.RequestAtualizaCarteiraDTO;
import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.domain.transacaoCredito.TransacaoCredito;
import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.repositories.CarteiraRepository;
import com.bolto.bolto.services.exceptions.ResourceNotFoundException;
import com.bolto.bolto.services.interfaces.ICarteiraServices;
import com.bolto.bolto.services.interfaces.ITransacaoCreditoServices;
import com.bolto.bolto.services.interfaces.IUsuarioServices;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CarteiraServices implements ICarteiraServices {
    private final CarteiraRepository carteiraRepository;
    private final IUsuarioServices usuarioServices;
    private final ITransacaoCreditoServices transacaoCreditoServices;

    @Transactional(readOnly = true)
    public Carteira buscarCarteiraPorId(@NonNull Long id) {
        Optional<Carteira> carteira = this.carteiraRepository.findById(id);
        return carteira
                .orElseThrow(() -> new ResourceNotFoundException("A Carteira com id: " + id + " não foi localizada"));
    }

    @Transactional(readOnly = true)
    public Carteira buscarCarteiraDoUsuario(Pageable pageable) {
        Usuario usuario = this.usuarioServices.buscarUsuarioLogado();
        return this.carteiraRepository.findByUsuario(usuario);
    }

    @Transactional
    public void realizarConsumo(Long id, Integer quantidadeTotal, Documento documento, String referencia) {
        Carteira carteira = this.buscarCarteiraPorId(id);
        carteira.debitar(quantidadeTotal);
        carteiraRepository.save(carteira);
        transacaoCreditoServices.registrarConsumo(carteira, quantidadeTotal, documento, referencia);
    }

    @Transactional
    @Override
    public Map<UUID, Long> realizarConsumoEmLote(Long carteiraId, List<Documento> documentos) {
        Carteira carteira = buscarCarteiraPorId(carteiraId);
        int custoTotal = 0;
        for (Documento doc : documentos) {
            custoTotal += doc.getCreditosConsumidos();
        }

        carteira.debitar(custoTotal);
        carteiraRepository.save(carteira);

        String uuidLote = UUID.randomUUID().toString();
        Map<UUID, Long> mapaRetorno = new HashMap<>();

        for (Documento doc : documentos) {
            int custoDoc = doc.getCreditosConsumidos();

            TransacaoCredito transacao = this.transacaoCreditoServices.registrarConsumo(
                    carteira,
                    custoDoc,
                    doc,
                    uuidLote);
            mapaRetorno.put(doc.getId(), transacao.getId());
        }
        return mapaRetorno;
    }

    @Transactional
    public void adicionarCompra(RequestAtualizaCarteiraDTO dto) {
        Carteira carteira = buscarCarteiraPorId(dto.id());
        carteira.creditar(dto.quantidade());
        carteiraRepository.save(carteira);

        transacaoCreditoServices.registrarCompra(carteira, dto.quantidade());
    }

    @Transactional
    public void adicionarBonus(RequestAtualizaCarteiraDTO dto) {
        Carteira carteira = buscarCarteiraPorId(dto.id());
        carteira.creditar(dto.quantidade());
        carteiraRepository.save(carteira);
        this.transacaoCreditoServices.registrarBonus(carteira, dto.quantidade());
    }

    @Transactional
    public void realizarEstorno(Long transacaoId, String motivo) {
        TransacaoCredito transacaoOriginal = this.transacaoCreditoServices.buscarTransacaoCreditoPorId(transacaoId);
        Carteira carteira = transacaoOriginal.getCarteira();
        carteira.creditar(transacaoOriginal.getQuantidade());
        carteiraRepository.save(carteira);

        this.transacaoCreditoServices.registrarEstorno(carteira, transacaoOriginal, motivo);
    }
}
