package br.com.mge.repository;

import br.com.mge.model.ServiceOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long>,
        JpaSpecificationExecutor<ServiceOrder> {

    List<ServiceOrder> findByStatusOrderByCreatedAtDesc(String status);
}