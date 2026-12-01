package ies.puesto.juegos.controller;

import ies.puesto.juegos.controller.api.JuegoRequest;
import ies.puesto.juegos.controller.api.JuegoResponse;
import ies.puesto.juegos.controller.api.ResumenCategoriaResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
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
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/juegos")
@Tag(name = "Juegos", description = "Catálogo de juegos de mesa")
public class JuegoJdbcController {

    private final IJuegoService servicio;

    public JuegoJdbcController(IJuegoService servicio) {
        this.servicio = servicio;
    }

    // ---------------------------------------------------------------- CRUD

    @GetMapping
    @Operation(summary = "Lista todos los juegos ordenados por ID ascendente")
    @ApiResponse(responseCode = "200", description = "Array de juegos (puede ser vacío)")
    public List<JuegoResponse> listar() {
        return servicio.listar().stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta un juego por su ID")
    @ApiResponse(responseCode = "200", description = "Juego encontrado")
    @ApiResponse(responseCode = "400", description = "ID no positivo o no numérico")
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese ID")
    public ResponseEntity<?> buscarPorId(@PathVariable @Positive long id) {
        return servicio.buscarPorId(id)
                .<ResponseEntity<?>>map(j -> ResponseEntity.ok(JuegoApiMapper.toApi(j)))
                .orElseGet(() -> noEncontrado("No existe el juego con id " + id));
    }

    @PostMapping
    @Operation(summary = "Crea un juego; el ID lo genera SQLite")
    @ApiResponse(responseCode = "201", description = "Creado; cabecera Location con su URL")
    @ApiResponse(responseCode = "400", description = "Cuerpo inválido")
    public ResponseEntity<JuegoResponse> crear(@Valid @RequestBody JuegoRequest request) {
        validarJugadores(request);
        JuegoResponse creado = JuegoApiMapper.toApi(servicio.crear(JuegoApiMapper.toDomain(request)));
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza el juego con el ID de la URL")
    @ApiResponse(responseCode = "200", description = "Juego actualizado")
    @ApiResponse(responseCode = "400", description = "ID o cuerpo inválidos")
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese ID")
    public ResponseEntity<?> actualizar(@PathVariable @Positive long id,
                                        @Valid @RequestBody JuegoRequest request) {
        validarJugadores(request);
        DatosJuego datos = JuegoApiMapper.toDomain(request);
        return servicio.actualizar(id, datos)
                .<ResponseEntity<?>>map(j -> ResponseEntity.ok(JuegoApiMapper.toApi(j)))
                .orElseGet(() -> noEncontrado("No existe el juego con id " + id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un juego")
    @ApiResponse(responseCode = "204", description = "Eliminado, sin cuerpo")
    @ApiResponse(responseCode = "400", description = "ID no positivo o no numérico")
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese ID")
    public ResponseEntity<?> eliminar(@PathVariable @Positive long id) {
        return servicio.eliminar(id)
                ? ResponseEntity.noContent().build()
                : noEncontrado("No existe el juego con id " + id);
    }

    // ------------------------------------------------------------ Búsquedas

    @GetMapping("/busquedas/por-nombre")
    @Operation(summary = "Busca juegos cuyo nombre contiene el texto (orden: nombre, ID)")
    @ApiResponse(responseCode = "200", description = "Array de juegos; [] si no hay coincidencias")
    @ApiResponse(responseCode = "400", description = "Texto ausente, en blanco, largo o con % o _")
    public List<JuegoResponse> buscarPorNombre(
            @Parameter(description = "Texto a buscar (sin % ni _)", example = "Bruma")
            @RequestParam @NotBlank @Size(max = 120)
            @Pattern(regexp = "[^%_]*", message = "no puede contener % ni _") String texto) {
        return servicio.buscarPorNombre(texto).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/por-precio-y-duracion")
    @Operation(summary = "Juegos con precio en [desde, hasta] y duración <= maxMinutos (orden: precio, ID)")
    @ApiResponse(responseCode = "200", description = "Array de juegos; [] si no hay coincidencias")
    @ApiResponse(responseCode = "400", description = "Parámetros ausentes, fuera de rango o desde > hasta")
    public List<JuegoResponse> buscarPorPrecioYDuracion(
            @Parameter(description = "Precio mínimo en céntimos (0-1000000)", example = "1500")
            @RequestParam @Min(0) @Max(1_000_000) int desde,
            @Parameter(description = "Precio máximo en céntimos (0-1000000)", example = "2900")
            @RequestParam @Min(0) @Max(1_000_000) int hasta,
            @Parameter(description = "Duración máxima en minutos (1-600)", example = "45")
            @RequestParam @Min(1) @Max(600) int maxMinutos) {
        if (desde > hasta) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'desde' no puede ser mayor que 'hasta'");
        }
        return servicio.buscarPorPrecioYDuracion(desde, hasta, maxMinutos)
                .stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/para-grupo")
    @Operation(summary = "Juegos aptos para un grupo (min <= jugadores <= max; orden: duración, ID)")
    @ApiResponse(responseCode = "200", description = "Array de juegos; [] si no hay coincidencias")
    @ApiResponse(responseCode = "400", description = "Parámetro ausente o fuera de rango")
    public List<JuegoResponse> buscarParaGrupo(
            @Parameter(description = "Tamaño del grupo (1-20)", example = "5")
            @RequestParam @Min(1) @Max(20) int jugadores) {
        return servicio.buscarParaGrupo(jugadores).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/mas-corto")
    @Operation(summary = "Juego más corto de una categoría (empate: menor ID)")
    @ApiResponse(responseCode = "200", description = "Juego encontrado")
    @ApiResponse(responseCode = "400", description = "Categoría ausente, en blanco o demasiado larga")
    @ApiResponse(responseCode = "404", description = "No hay juegos en esa categoría")
    public ResponseEntity<?> buscarMasCortoDeCategoria(
            @Parameter(description = "Categoría exacta", example = "Estrategia")
            @RequestParam @NotBlank @Size(max = 60) String categoria) {
        return servicio.buscarMasCortoDeCategoria(categoria)
                .<ResponseEntity<?>>map(j -> ResponseEntity.ok(JuegoApiMapper.toApi(j)))
                .orElseGet(() -> noEncontrado("No hay juegos en la categoría " + categoria));
    }

    @GetMapping("/busquedas/resumen-categorias")
    @Operation(summary = "Categorías con al menos 'minimo' juegos (orden: cantidad desc, categoría asc)")
    @ApiResponse(responseCode = "200", description = "Array de resúmenes; [] si ninguna cumple")
    @ApiResponse(responseCode = "400", description = "Parámetro ausente o menor que 1")
    public List<ResumenCategoriaResponse> buscarCategoriasConMinimoDeJuegos(
            @Parameter(description = "Número mínimo de juegos (>= 1)", example = "2")
            @RequestParam @Min(1) int minimo) {
        return servicio.buscarCategoriasConMinimoDeJuegos(minimo)
                .stream().map(JuegoApiMapper::toApi).toList();
    }

    // -------------------------------------------------------------- Ayudas

    private static void validarJugadores(JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "maxJugadores no puede ser menor que minJugadores");
        }
    }

    private static ResponseEntity<ProblemDetail> noEncontrado(String detalle) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detalle));
    }
}
