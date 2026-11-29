package cl.gaspro.gaspro_backend.repository;

import cl.gaspro.gaspro_backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Producto> findByCategoriaId(Long categoriaId);

    // Productos en oferta
    List<Producto> findByDescuentoGreaterThan(Integer descuento);

    // Productos con stock critico (stock <= stock_critico)
    @Query("SELECT p FROM Producto p WHERE p.stock <= p.stockCritico")
    List<Producto> findCriticos();

    boolean existsByCategoriaId(Long categoriaId);
}