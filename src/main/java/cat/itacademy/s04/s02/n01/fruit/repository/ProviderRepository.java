package cat.itacademy.s04.s02.n01.fruit.repository;

import cat.itacademy.s04.s02.n01.fruit.model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProviderRepository extends JpaRepository<Provider, Long> {

    Optional<Provider> findByName(String name);

    boolean existsByName(String name);

    List<Provider> findByCountry(String country);

    @Query("SELECT COUNT(f) FROM Fruit f WHERE f.provider.id = :providerId")
    long countFruitsByProviderId(@Param("providerId") Long providerId);


}
