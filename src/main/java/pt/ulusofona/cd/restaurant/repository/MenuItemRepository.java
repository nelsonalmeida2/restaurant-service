package pt.ulusofona.cd.restaurant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ulusofona.cd.restaurant.model.MenuItem;

import java.util.List;
import java.util.UUID;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, UUID> {

    // 1. Buscar todo o menu de um restaurante específico
    List<MenuItem> findByRestaurantId(UUID restaurantId);

    // 2. Buscar apenas itens ATIVOS (para mostrar ao cliente final)
    // Ignora itens arquivados/indisponíveis
    List<MenuItem> findByRestaurantIdAndActiveTrue(UUID restaurantId);
}