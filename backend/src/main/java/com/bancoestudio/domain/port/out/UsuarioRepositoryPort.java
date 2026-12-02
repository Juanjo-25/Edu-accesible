package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.model.Usuario;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepositoryPort {

    Usuario guardar(Usuario usuario);

    Optional<Usuario> buscarPorId(Long id);

    Optional<Usuario> buscarPorEmail(String email);

    boolean existePorEmail(String email);

    List<Usuario> buscarPorIds(Collection<Long> ids);

    /** Búsqueda por nombre o correo (texto puede ser null) filtrando opcionalmente por rol. */
    List<Usuario> buscar(String texto, Rol rol, int limite);

    long contar();
}
