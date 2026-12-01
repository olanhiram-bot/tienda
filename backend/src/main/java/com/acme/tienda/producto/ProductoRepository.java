package com.acme.tienda.producto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query(value = """
            select p from Producto p
            left join fetch p.categoria
            where (:q is null or lower(p.nombre) like lower(concat('%', :q, '%')))
              and (:categoriaId is null or p.categoria.id = :categoriaId)
              and (:activo is null or p.activo = :activo)
            """,
            countQuery = """
                    select count(p) from Producto p
                    where (:q is null or lower(p.nombre) like lower(concat('%', :q, '%')))
                      and (:categoriaId is null or p.categoria.id = :categoriaId)
                      and (:activo is null or p.activo = :activo)
                    """)
    Page<Producto> buscar(@Param("q") String q,
                          @Param("categoriaId") Long categoriaId,
                          @Param("activo") Boolean activo,
                          Pageable pageable);
}
