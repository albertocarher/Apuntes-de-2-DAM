package ies.puesto.talleres.controller;

import ies.puesto.talleres.api.TallerRequest;
import ies.puesto.talleres.api.TallerResponse;
import ies.puesto.talleres.mapper.TallerApiMapper;
import ies.puesto.talleres.model.Taller;
import ies.puesto.talleres.service.ITallerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/talleres")
public class TallerJpaController {

    private final ITallerService service;

    public TallerJpaController(ITallerService service) {
        this.service = service;
    }

    @Operation(summary = "Listar talleres", description = "Devuelve todos los talleres ordenados por ID ascendente")
    @ApiResponse(responseCode = "200", description = "Lista de talleres, vacía si no hay ninguno")
    @GetMapping
    public List<TallerResponse> listar() {
        List<TallerResponse> respuesta = new ArrayList<>();
        for (Taller taller : service.listar()) {
            respuesta.add(TallerApiMapper.toApi(taller));
        }
        return respuesta;
    }

    @Operation(summary = "Consultar un taller", description = "Devuelve el taller con el ID indicado")
    @ApiResponse(responseCode = "200", description = "Taller encontrado",
            content = @Content(schema = @Schema(implementation = TallerResponse.class)))
    @ApiResponse(responseCode = "400", description = "ID inválido", content = @Content)
    @ApiResponse(responseCode = "404", description = "El taller no existe", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @Parameter(description = "ID positivo del taller") @PathVariable("id") @Positive long id) {
        Optional<Taller> taller = service.buscarPorId(id);
        if (taller.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(TallerApiMapper.toApi(taller.get()));
    }

    @Operation(summary = "Crear un taller", description = "Da de alta un taller y devuelve su ID generado")
    @ApiResponse(responseCode = "201", description = "Taller creado")
    @ApiResponse(responseCode = "400", description = "Cuerpo inválido", content = @Content)
    @PostMapping
    public ResponseEntity<TallerResponse> crear(@Valid @RequestBody TallerRequest request) {
        if (request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }
        Taller taller = service.crear(TallerApiMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(TallerApiMapper.toApi(taller));
    }

    @Operation(summary = "Actualizar un taller", description = "Sustituye los seis datos del taller conservando su ID")
    @ApiResponse(responseCode = "200", description = "Taller actualizado",
            content = @Content(schema = @Schema(implementation = TallerResponse.class)))
    @ApiResponse(responseCode = "400", description = "ID o cuerpo inválidos", content = @Content)
    @ApiResponse(responseCode = "404", description = "El taller no existe", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @Parameter(description = "ID positivo del taller") @PathVariable("id") @Positive long id,
            @Valid @RequestBody TallerRequest request) {
        if (request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }
        Optional<Taller> taller = service.actualizar(id, TallerApiMapper.toDomain(request));
        if (taller.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(TallerApiMapper.toApi(taller.get()));
    }

    @Operation(summary = "Borrar un taller", description = "Elimina el taller con el ID indicado")
    @ApiResponse(responseCode = "204", description = "Taller eliminado", content = @Content)
    @ApiResponse(responseCode = "400", description = "ID inválido", content = @Content)
    @ApiResponse(responseCode = "404", description = "El taller no existe", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(
            @Parameter(description = "ID positivo del taller") @PathVariable("id") @Positive long id) {
        if (!service.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Buscar por nombre", description = "Talleres cuyo nombre contiene el texto, ordenados por ID")
    @ApiResponse(responseCode = "200", description = "Coincidencias, o lista vacía")
    @ApiResponse(responseCode = "400", description = "Filtro ausente o inválido", content = @Content)
    @GetMapping("/busquedas/nombre")
    public List<TallerResponse> buscarPorNombre(
            @Parameter(description = "Fragmento literal del nombre; distingue mayúsculas y tildes")
            @RequestParam("texto") @NotBlank @Size(max = 120) String texto) {
        List<TallerResponse> respuesta = new ArrayList<>();
        for (Taller taller : service.buscarPorNombre(texto)) {
            respuesta.add(TallerApiMapper.toApi(taller));
        }
        return respuesta;
    }

    @Operation(summary = "Buscar por categoría y duración",
            description = "Talleres de una categoría con duración máxima, ordenados por duración e ID")
    @ApiResponse(responseCode = "200", description = "Coincidencias, o lista vacía")
    @ApiResponse(responseCode = "400", description = "Filtro ausente o inválido", content = @Content)
    @GetMapping("/busquedas/categoria-y-duracion")
    public List<TallerResponse> buscarPorCategoriaYDuracion(
            @Parameter(description = "Categoría exacta")
            @RequestParam("categoria") @NotBlank @Size(max = 60) String categoria,
            @Parameter(description = "Duración máxima en minutos, de 1 a 600")
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        List<TallerResponse> respuesta = new ArrayList<>();
        for (Taller taller : service.buscarPorCategoriaYDuracion(categoria, maxMinutos)) {
            respuesta.add(TallerApiMapper.toApi(taller));
        }
        return respuesta;
    }

    @Operation(summary = "Taller más barato para un grupo",
            description = "El más barato que admite al grupo y cabe en el tiempo; en empate, el de menor ID")
    @ApiResponse(responseCode = "200", description = "Taller elegido",
            content = @Content(schema = @Schema(implementation = TallerResponse.class)))
    @ApiResponse(responseCode = "400", description = "Filtro ausente o inválido", content = @Content)
    @ApiResponse(responseCode = "404", description = "Ningún taller cumple los filtros", content = @Content)
    @GetMapping("/busquedas/mas-barato-para-grupo")
    public ResponseEntity<?> buscarMasBaratoParaGrupo(
            @Parameter(description = "Personas del grupo, de 1 a 20")
            @RequestParam("participantes") @Min(1) @Max(20) int participantes,
            @Parameter(description = "Duración máxima en minutos, de 1 a 600")
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        Optional<Taller> taller = service.buscarMasBaratoParaGrupo(participantes, maxMinutos);
        if (taller.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(TallerApiMapper.toApi(taller.get()));
    }
}
