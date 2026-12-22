package PizzaPazza.repositories;

import PizzaPazza.entities.MessaggioAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessaggioAdminRepository extends JpaRepository<MessaggioAdmin, Long> {
    List<MessaggioAdmin> findAllByOrderByDataInvioDesc();
}
