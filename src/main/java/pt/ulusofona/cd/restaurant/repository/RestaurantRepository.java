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
    Page<Restaurant> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Restaurant> findByCityIgnoreCase(String city, Pageable pageable);
    Page<Restaurant> findByCountryIgnoreCase(String country, Pageable pageable);
    Page<Restaurant> findByNameContainingIgnoreCaseAndCityIgnoreCase(String name, String city, Pageable pageable);
}