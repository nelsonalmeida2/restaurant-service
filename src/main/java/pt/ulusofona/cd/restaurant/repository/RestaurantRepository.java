package pt.ulusofona.cd.restaurant.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ulusofona.cd.restaurant.model.Restaurant;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, UUID> {

    // 1. Para evitar duplicados no cadastro (Validation)
    boolean existsByEmail(String email);

    // 2. Para a barra de pesquisa (ex: usuário digita "Sushi")
    // O Pageable permite paginação (página 1, 2, etc.)
    Page<Restaurant> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // 3. Filtrar restaurantes por cidade/país
    Page<Restaurant> findByCityIgnoreCase(String city, Pageable pageable);
    Page<Restaurant> findByCountryIgnoreCase(String country, Pageable pageable);

    // 4. Busca combinada (Nome e Cidade)
    Page<Restaurant> findByNameContainingIgnoreCaseAndCityIgnoreCase(String name, String city, Pageable pageable);
}