package com.example.ordermanagement.repo;

import com.example.ordermanagement.model.OrderFinalizationJob;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderFinalizationJobRepository extends JpaRepository<OrderFinalizationJob, Long> {
  List<OrderFinalizationJob> findByProcessedFalse();
}
