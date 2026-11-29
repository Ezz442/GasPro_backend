package cl.gaspro.gaspro_backend.service;

import cl.gaspro.gaspro_backend.dto.CategoriaRequest;
import cl.gaspro.gaspro_backend.exception.RecursoNoEncontradoException;
import cl.gaspro.gaspro_backend.exception.ReglaNegocioException;
import cl.gaspro.gaspro_backend.model.Categoria;
import cl.gaspro.gaspro_backend.repository.CategoriaRepository;
import cl.gaspro.gaspro_backend.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria obtener(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrada: " + id));
    }

    @Transactional
    public Categoria crear(CategoriaRequest datos) {
        if (categoriaRepository.existsByNombre(datos.nombre())) {
            throw new ReglaNegocioException("Ya existe una categoria con ese nombre");
        }
        Categoria categoria = new Categoria();
        copiar(datos, categoria);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria actualizar(Long id, CategoriaRequest datos) {
        Categoria categoria = obtener(id);
        boolean cambioNombre = !categoria.getNombre().equals(datos.nombre());
        if (cambioNombre && categoriaRepository.existsByNombre(datos.nombre())) {
            throw new ReglaNegocioException("Ya existe una categoria con ese nombre");
        }
        copiar(datos, categoria);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = obtener(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: hay productos en esta categoria");
        }
        categoriaRepository.delete(categoria);
    }

    private void copiar(CategoriaRequest datos, Categoria categoria) {
        categoria.setNombre(datos.nombre());
        categoria.setDescripcion(datos.descripcion());
        categoria.setIcono(datos.icono());
    }
}