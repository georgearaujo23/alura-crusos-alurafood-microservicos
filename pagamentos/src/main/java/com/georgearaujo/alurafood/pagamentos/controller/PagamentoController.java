package com.georgearaujo.alurafood.pagamentos.controller;

import com.georgearaujo.alurafood.pagamentos.dto.PagamentoDto;
import com.georgearaujo.alurafood.pagamentos.service.PagamentoService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    @Autowired
    private PagamentoService pagamentoService;

    @GetMapping
    public Page<PagamentoDto> getAllPagamentos(@PageableDefault(size = 10) Pageable pageable){
        return pagamentoService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagamentoDto> getPagamentoById(@PathVariable @NotNull Long id){
        return ResponseEntity.ok(pagamentoService.findById(id));
    }

    @PostMapping
    public ResponseEntity<PagamentoDto> createPagamento(@Valid @RequestBody PagamentoDto pagamentoDto, UriComponentsBuilder uriBuilder){
        PagamentoDto pagamento = pagamentoService.save(pagamentoDto);
        URI endereco = uriBuilder.path("/pagamentos/{id}").buildAndExpand(pagamento.getId()).toUri();

        return ResponseEntity.created(endereco).body(pagamento);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PagamentoDto> updatePagamento(@PathVariable @NotNull Long id, @Valid @RequestBody PagamentoDto pagamentoDto){
        PagamentoDto atualizado = pagamentoService.update(id, pagamentoDto);
        return ResponseEntity.ok(atualizado);
    }

    @PatchMapping("/{id}/confirmar")
    @CircuitBreaker(name="updatePedido", fallbackMethod = "updateForAutorizacaoComIntegracaoPendente")
    public void confirmPayment(@PathVariable @NotNull Long id){
        pagamentoService.confirmPayment(id);
    }

    public void updateForAutorizacaoComIntegracaoPendente(Long id, Throwable t){
        pagamentoService.updateStatusForConfirmadoSemIntegracao(id);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<PagamentoDto> deletePagamento(@PathVariable @NotNull Long id){
        pagamentoService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
