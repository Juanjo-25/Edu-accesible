package com.bancoestudio.infrastructure.config;

import com.bancoestudio.application.service.AdministracionService;
import com.bancoestudio.application.service.AsesorService;
import com.bancoestudio.application.service.AutenticacionService;
import com.bancoestudio.application.service.CatalogoService;
import com.bancoestudio.application.service.EstadisticasService;
import com.bancoestudio.application.service.MaterialService;
import com.bancoestudio.application.service.ModeracionService;
import com.bancoestudio.application.service.QuizService;
import com.bancoestudio.domain.port.out.AlmacenamientoArchivosPort;
import com.bancoestudio.domain.port.out.ExtractorTextoPort;
import com.bancoestudio.domain.port.out.FacultadRepositoryPort;
import com.bancoestudio.domain.port.out.GeneradorQuizPort;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.MaterialRepositoryPort;
import com.bancoestudio.domain.port.out.PasswordEncoderPort;
import com.bancoestudio.domain.port.out.PerfilAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.SolicitudAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.TokenProviderPort;
import com.bancoestudio.domain.port.out.UniversidadRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Composición de la arquitectura hexagonal: conecta los casos de uso (application) con los
 * adaptadores de salida (infrastructure). La capa de aplicación no usa @Service ni @Autowired.
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public AutenticacionService autenticacionService(UsuarioRepositoryPort usuarios,
                                                     UniversidadRepositoryPort universidades,
                                                     PasswordEncoderPort passwordEncoder,
                                                     TokenProviderPort tokenProvider) {
        return new AutenticacionService(usuarios, universidades, passwordEncoder, tokenProvider);
    }

    @Bean
    public CatalogoService catalogoService(UniversidadRepositoryPort universidades,
                                           FacultadRepositoryPort facultades,
                                           MateriaRepositoryPort materias,
                                           MaterialRepositoryPort materiales,
                                           PerfilAsesorRepositoryPort perfiles) {
        return new CatalogoService(universidades, facultades, materias, materiales, perfiles);
    }

    @Bean
    public MaterialService materialService(MateriaRepositoryPort materias,
                                           MaterialRepositoryPort materiales,
                                           UsuarioRepositoryPort usuarios,
                                           AlmacenamientoArchivosPort almacenamiento,
                                           ExtractorTextoPort extractorTexto,
                                           MaterialesProperties propiedades) {
        return new MaterialService(materias, materiales, usuarios, almacenamiento, extractorTexto,
                propiedades.maxFileSizeBytes(), propiedades.maxTextoCaracteres());
    }

    @Bean
    public ModeracionService moderacionService(MaterialRepositoryPort materiales,
                                               UsuarioRepositoryPort usuarios,
                                               MateriaRepositoryPort materias) {
        return new ModeracionService(materiales, usuarios, materias);
    }

    @Bean
    public QuizService quizService(MateriaRepositoryPort materias,
                                   MaterialRepositoryPort materiales,
                                   GeneradorQuizPort generadorQuiz,
                                   AiProperties aiProperties) {
        return new QuizService(materias, materiales, generadorQuiz, aiProperties.maxContextChars());
    }

    @Bean
    public AsesorService asesorService(UsuarioRepositoryPort usuarios,
                                       SolicitudAsesorRepositoryPort solicitudes,
                                       PerfilAsesorRepositoryPort perfiles,
                                       MateriaRepositoryPort materias) {
        return new AsesorService(usuarios, solicitudes, perfiles, materias);
    }

    @Bean
    public AdministracionService administracionService(UsuarioRepositoryPort usuarios,
                                                       SolicitudAsesorRepositoryPort solicitudes,
                                                       PerfilAsesorRepositoryPort perfiles,
                                                       MateriaRepositoryPort materias) {
        return new AdministracionService(usuarios, solicitudes, perfiles, materias);
    }

    @Bean
    public EstadisticasService estadisticasService(MaterialRepositoryPort materiales,
                                                   MateriaRepositoryPort materias,
                                                   PerfilAsesorRepositoryPort perfiles,
                                                   UniversidadRepositoryPort universidades,
                                                   UsuarioRepositoryPort usuarios) {
        return new EstadisticasService(materiales, materias, perfiles, universidades, usuarios);
    }
}
