package com.georgearaujo.alurafood.pagamentos.service;

import com.georgearaujo.alurafood.pagamentos.dto.PagamentoDto;
import com.georgearaujo.alurafood.pagamentos.httpClient.PedidoClient;
import com.georgearaujo.alurafood.pagamentos.model.Pagamento;
import com.georgearaujo.alurafood.pagamentos.model.Status;
import com.georgearaujo.alurafood.pagamentos.repository.PagamentoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PagamentoService {

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PedidoClient pedido;

    public Page<PagamentoDto> findAll(Pageable paginacao){
        return pagamentoRepository.
                findAll(paginacao)
                .map(p -> modelMapper.map(p, PagamentoDto.class));
    }

    public PagamentoDto findById(Long id) {
        Pagamento pagamento = findByIdGeneral(id);
        return modelMapper.map(pagamento, PagamentoDto.class);
    }

    public PagamentoDto save(PagamentoDto pagamentoDto) {
        Pagamento pagamento = modelMapper.map(pagamentoDto, Pagamento.class);
        pagamento.setStatus(Status.CRIADO);
        pagamentoRepository.save(pagamento);
        return modelMapper.map(pagamento, PagamentoDto.class);
    }

    public PagamentoDto update(Long id, PagamentoDto pagamentoDto) {
        Pagamento pagamento = modelMapper.map(pagamentoDto, Pagamento.class);
        pagamento.setId(id);
        pagamento = pagamentoRepository.save(pagamento);
        return modelMapper.map(pagamento, PagamentoDto.class);
    }

    public void delete(Long id) {
        pagamentoRepository.deleteById(id);
    }

    public void confirmPayment(Long id) {
        Pagamento pagamento = findByIdGeneral(id);
        pagamento.setStatus(Status.CONFIRMADO);
        pagamentoRepository.save(pagamento);
        pedido.updatePedido(pagamento.getPedidoId());
    }

    public void updateStatusForConfirmadoSemIntegracao(@NotNull Long id) {
        Pagamento pagamento = findByIdGeneral(id);
        pagamento.setStatus(Status.CONFIRMADO_SEM_INTEGRACAO);
        pagamentoRepository.save(pagamento);
    }

    private Pagamento findByIdGeneral(@NotNull Long id){
        return pagamentoRepository
                .findById(id)
                .orElseThrow(EntityNotFoundException::new);
    }
}
