package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.TokenGenerado;
import com.bancoestudio.domain.model.Usuario;

public interface TokenProviderPort {

    TokenGenerado generarToken(Usuario usuario);
}
