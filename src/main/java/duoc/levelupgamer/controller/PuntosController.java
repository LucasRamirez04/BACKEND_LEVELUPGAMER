package duoc.levelupgamer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import duoc.levelupgamer.service.PuntosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/puntos")
@Tag(name = "Puntos LevelUp", description = "Puntos del usuario logueado")
public class PuntosController {

    @Autowired
    private PuntosService puntosService;

    @Operation(summary = "Sumar puntos por inscribirse a un evento")
    @PostMapping("/sumar")
    public ResponseEntity<Integer> sumarPuntos(Authentication authentication) {
        Integer total = puntosService.sumarPuntos(authentication.getName());
        if (total == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(total);
    }
}