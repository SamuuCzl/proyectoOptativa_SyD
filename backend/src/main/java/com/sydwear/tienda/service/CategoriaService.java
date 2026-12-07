package com.sydwear.tienda.service;

import com.sydwear.tienda.model.Categoria;
import com.sydwear.tienda.model.Producto;
import com.sydwear.tienda.dto.CategoriaDto;
import com.sydwear.tienda.dto.CategoriaCrearDto;
import com.sydwear.tienda.exception.conflictoException;
import com.sydwear.tienda.exception.noEncontradoException;
import com.sydwear.tienda.exception.peticionIncorrectaException;
import com.sydwear.tienda.repository.CategoriaRepository;
import com.sydwear.tienda.repository.ProductoRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    // Pasamos la categoria al DTO
    private CategoriaDto dto(Categoria categoria) {
        return new CategoriaDto(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion()
        );
    }

    // Buscamos una categoria por su id
    private Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new noEncontradoException("Categoria no encontrada"));
    }

    // Comprobamos el nombre y que no este repetido
    private void validar(CategoriaCrearDto entrada, Long id) {

        if (entrada.getNombre() == null || entrada.getNombre().isBlank()) {
            throw new peticionIncorrectaException("Introduce un nombre");
        }

        for (Categoria categoria : categoriaRepository.findAll()) {

            if (categoria.getNombre().equalsIgnoreCase(entrada.getNombre().trim())
                    && !categoria.getId().equals(id)) {

                throw new conflictoException("Ya existe esa categoria");
            }
        }
    }

    // Mostramos todas las categorias
    public List<CategoriaDto> listar() {

        List<CategoriaDto> lista = new ArrayList<>();

        for (Categoria categoria : categoriaRepository.findAll()) {
            lista.add(dto(categoria));
        }

        return lista;
    }

    // Mostramos una categoria
    public CategoriaDto detalle(Long id) {
        return dto(buscar(id));
    }

    // Creamos una categoria
    public CategoriaDto crear(CategoriaCrearDto entrada) {

        validar(entrada, null);

        Categoria categoria = new Categoria(
                null,
                entrada.getNombre().trim(),
                entrada.getDescripcion()
        );

        categoriaRepository.save(categoria);

        return dto(categoria);
    }

    // Modificamos una categoria
    public CategoriaDto modificar(Long id, CategoriaCrearDto entrada) {

        Categoria categoria = buscar(id);

        validar(entrada, id);

        categoria.setNombre(entrada.getNombre().trim());
        categoria.setDescripcion(entrada.getDescripcion());

        categoriaRepository.save(categoria);

        return dto(categoria);
    }

    // Eliminamos una categoria si no tiene productos
    public void eliminar(Long id) {

        Categoria categoria = buscar(id);

        for (Producto producto : productoRepository.findAll()) {

            if (producto.getCategoria() != null
                    && producto.getCategoria().getId().equals(id)) {

                throw new conflictoException("La categoria tiene productos");
            }
        }

        categoriaRepository.delete(categoria);
    }
}