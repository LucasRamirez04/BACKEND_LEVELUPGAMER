package duoc.levelupgamer.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import duoc.levelupgamer.models.entities.UsuarioModel;
import duoc.levelupgamer.repository.UsuarioRepository;

@Service
@Transactional
public class PuntosService {

    private static final int PUNTOS_POR_INSCRIPCION = 50;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Suma puntos al usuario del token. Devuelve null si el usuario no existe
    public Integer sumarPuntos(String correo) {
        UsuarioModel usuario = usuarioRepository.findByCorreo(correo).orElse(null);
        if (usuario == null) {
            return null;
        }
        usuario.setPuntos_levelup(usuario.getPuntos_levelup() + PUNTOS_POR_INSCRIPCION);
        usuarioRepository.save(usuario);
        return usuario.getPuntos_levelup();
    }
}