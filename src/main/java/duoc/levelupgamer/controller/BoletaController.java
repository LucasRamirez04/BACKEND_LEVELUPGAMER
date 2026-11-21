package duoc.levelupgamer.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import duoc.levelupgamer.models.entities.BoletaModel;
import duoc.levelupgamer.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas", description = "Gestion de boletas emitidas por ventas")
public class BoletaController {

    @Autowired
    private BoletaService boletaService;

    @Operation(summary = "Listar todas las boletas")
    @GetMapping("/listar")
    public ResponseEntity<List<BoletaModel>> listarBoletas() {
        return ResponseEntity.ok(boletaService.listarTodos());
    }

    @Operation(summary = "Buscar una boleta por su id")
    @GetMapping("/{id}")
    public ResponseEntity<BoletaModel> buscarPorId(@PathVariable Integer id) {
        BoletaModel boleta = boletaService.buscarPorId(id);
        if (boleta == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(boleta);
    }

    @Operation(summary = "Emitir una nueva boleta")
    @PostMapping
    public ResponseEntity<BoletaModel> guardar(@RequestBody BoletaModel boleta) {
        BoletaModel boletaGuardada = boletaService.guardar(boleta);
        if (boletaGuardada == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(boletaGuardada);
    }

    @Operation(summary = "Actualizar una boleta")
    @PutMapping("/{id}")
    public ResponseEntity<BoletaModel> actualizar(@PathVariable Integer id,
                                                  @RequestBody BoletaModel boleta) {
        BoletaModel actualizada = boletaService.actualizar(id, boleta);
        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizada);
    }

    @Operation(summary = "Eliminar una boleta")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!boletaService.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}