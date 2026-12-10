package com.seuprojeto.project.repository;

import com.seuprojeto.project.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {

    @Query("SELECT o.customer.customerState, COUNT(o) FROM Order o GROUP BY o.customer.customerState ORDER BY COUNT(o) DESC")
    List<Object[]> contarPedidosPorEstado();

    @Query("SELECT o.orderStatus, COUNT(o) FROM Order o GROUP BY o.orderStatus")
    List<Object[]> contarPedidosPorStatus();
}