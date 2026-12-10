package com.seuprojeto.project.repository;

import com.seuprojeto.project.model.OrderPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OrderPaymentRepository extends JpaRepository<OrderPayment, Long> {

    @Query("SELECT p.paymentType, SUM(p.paymentValue) FROM OrderPayment p GROUP BY p.paymentType ORDER BY SUM(p.paymentValue) DESC")
    List<Object[]> somarFaturamentoPorTipoPagamento();

    @Query("SELECT COALESCE(SUM(p.paymentValue), 0) FROM OrderPayment p")
    Double calcularFaturamentoTotal();
}