package com.georgearaujo.alurafood.pedidos.controller;

import com.georgearaujo.alurafood.pedidos.dto.PedidoDto;
import com.georgearaujo.alurafood.pedidos.dto.StatusDto;
import com.georgearaujo.alurafood.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

        @Autowired
        private PedidoService pedidoService;

        @GetMapping()
        public List<PedidoDto> getAll() {
            return pedidoService.findAll();
        }

        @GetMapping("/{id}")
        public ResponseEntity<PedidoDto> getById(@PathVariable @NotNull Long id) {
            PedidoDto dto = pedidoService.findById(id);

            return  ResponseEntity.ok(dto);
        }

        @GetMapping("/porta")
        public String porta(@Value("${local.server.port}") String porta) {
            return String.format("Resposta pela instância executando na porta %s", porta);
        }

        @PostMapping()
        public ResponseEntity<PedidoDto> create(@RequestBody @Valid PedidoDto dto, UriComponentsBuilder uriBuilder) {
            PedidoDto pedidoRealizado = pedidoService.createPedido(dto);

            URI endereco = uriBuilder.path("/pedidos/{id}").buildAndExpand(pedidoRealizado.getId()).toUri();

            return ResponseEntity.created(endereco).body(pedidoRealizado);

        }

        @PutMapping("/{id}/status")
        public ResponseEntity<PedidoDto> updateStatus(@PathVariable Long id, @RequestBody StatusDto status){
           PedidoDto dto = pedidoService.updateStatus(id, status);

            return ResponseEntity.ok(dto);
        }


        @PutMapping("/{id}/pago")
        public ResponseEntity<Void> approvePayment(@PathVariable @NotNull Long id) {
            pedidoService.approvePayment(id);

            return ResponseEntity.ok().build();

        }
}
