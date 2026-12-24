package com.sydwear.tienda.repository;

import com.sydwear.tienda.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuarioEmailIgnoreCase(String email);

}
