package com.georgearaujo.alurafood.pagamentos.repository;

import com.georgearaujo.alurafood.pagamentos.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
}
