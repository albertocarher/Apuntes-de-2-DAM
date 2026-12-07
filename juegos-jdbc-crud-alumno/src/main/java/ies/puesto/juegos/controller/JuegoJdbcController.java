package ies.puesto.juegos.controller;

import ies.puesto.juegos.api.JuegoRequest;
import ies.puesto.juegos.api.JuegoResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/juegos")
@Tag(name = "Juegos", description = "Catálogo de juegos de mesa persistido en SQLite con JDBC")
public class JuegoJdbcController {
    private static final String EJEMPLO_CUERPO = """
            {
              "nombre": "Misión Lunar revisada",
              "categoria": "Cooperativo",
              "precioCentimos": 2950,
              "minJugadores": 1,
              "maxJugadores": 4,
              "duracionMinutos": 50
            }""";

    private final IJuegoService servicio;

    public JuegoJdbcController(IJuegoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar los juegos",
            description = "Devuelve todos los juegos del catálogo ordenados por ID ascendente.")
    @ApiResponse(responseCode = "200",
            description = "Lista de juegos ordenada por ID; es un array vacío si el catálogo está vacío",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = JuegoResponse.class))))
    public List<JuegoResponse> listar() {
        return aRespuestas(servicio.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un juego por ID",
            description = "Devuelve el juego con el identificador indicado.")
    @ApiResponse(responseCode = "200", description = "Juego encontrado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = JuegoResponse.class)))
    @ApiResponse(responseCode = "400", description = "El ID no es un entero positivo",
            content = @Content(mediaType = "application/json"))
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese ID",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> buscarPorId(
            @Parameter(description = "Identificador del juego; entero positivo", example = "3", required = true)
            @PathVariable("id") @Positive long id) {
        return aRespuestaOpcional(servicio.buscarPorId(id), id);
    }

    @PostMapping
    @Operation(summary = "Crear un juego",
            description = "Guarda un juego nuevo. SQLite genera el ID, que se devuelve en el cuerpo "
                    + "y en la cabecera Location.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Los seis campos del juego, todos obligatorios",
                    required = true,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = JuegoRequest.class),
                            examples = @ExampleObject(value = EJEMPLO_CUERPO))))
    @ApiResponse(responseCode = "201", description = "Juego creado con su ID generado",
            headers = @Header(name = "Location", description = "URL del juego creado",
                    schema = @Schema(type = "string")),
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = JuegoResponse.class)))
    @ApiResponse(responseCode = "400",
            description = "Cuerpo inválido: falta algún campo, algún valor está fuera de rango o "
                    + "minJugadores es mayor que maxJugadores",
            content = @Content(mediaType = "application/json"))
    public ResponseEntity<JuegoResponse> crear(@Valid @RequestBody JuegoRequest request) {
        validarJugadores(request);
        Juego creado = servicio.crear(JuegoApiMapper.toDomain(request));
        JuegoResponse respuesta = JuegoApiMapper.toApi(creado);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(respuesta.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(respuesta);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un juego",
            description = "Sustituye los seis valores del juego identificado por el ID de la URL "
                    + "y conserva ese ID.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Los seis campos del juego, todos obligatorios",
                    required = true,
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = JuegoRequest.class),
                            examples = @ExampleObject(value = EJEMPLO_CUERPO))))
    @ApiResponse(responseCode = "200", description = "Juego actualizado con el mismo ID",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = JuegoResponse.class)))
    @ApiResponse(responseCode = "400",
            description = "El ID no es positivo o el cuerpo es inválido (campo ausente, valor fuera "
                    + "de rango o minJugadores mayor que maxJugadores)",
            content = @Content(mediaType = "application/json"))
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese ID",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> actualizar(
            @Parameter(description = "Identificador del juego; entero positivo", example = "3", required = true)
            @PathVariable("id") @Positive long id,
            @Valid @RequestBody JuegoRequest request) {
        validarJugadores(request);
        return aRespuestaOpcional(servicio.actualizar(id, JuegoApiMapper.toDomain(request)), id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un juego",
            description = "Elimina el juego con el identificador indicado.")
    @ApiResponse(responseCode = "204", description = "Juego eliminado; la respuesta no tiene cuerpo",
            content = @Content)
    @ApiResponse(responseCode = "400", description = "El ID no es un entero positivo",
            content = @Content(mediaType = "application/json"))
    @ApiResponse(responseCode = "404", description = "No existe un juego con ese ID",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> eliminar(
            @Parameter(description = "Identificador del juego; entero positivo", example = "3", required = true)
            @PathVariable("id") @Positive long id) {
        if (!servicio.eliminar(id)) {
            return noEncontrado(id);
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/busquedas/nombre")
    @Operation(summary = "Buscar juegos por nombre",
            description = "Devuelve los juegos cuyo nombre contiene el texto como fragmento literal en "
                    + "cualquier posición. Distingue mayúsculas, minúsculas y tildes, y trata % y _ como "
                    + "texto literal. Orden: ID ascendente.")
    @ApiResponse(responseCode = "200",
            description = "Juegos coincidentes ordenados por ID; array vacío si ninguno coincide",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = JuegoResponse.class))))
    @ApiResponse(responseCode = "400",
            description = "El parámetro texto falta, está en blanco o supera los 120 caracteres",
            content = @Content(mediaType = "application/json"))
    public List<JuegoResponse> buscarPorNombre(
            @Parameter(description = "Fragmento literal del nombre; hasta 120 caracteres con al menos "
                    + "uno que no sea espacio en blanco",
                    example = "Bruma", required = true, in = ParameterIn.QUERY)
            @RequestParam("texto") @NotBlank @Size(max = 120) String texto) {
        return aRespuestas(servicio.buscarPorNombre(texto));
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    @Operation(summary = "Buscar juegos por categoría y duración máxima",
            description = "Devuelve los juegos de la categoría exacta cuya duración es menor o igual que "
                    + "el máximo (límite inclusivo). Orden: duración ascendente y, en empate, ID ascendente.")
    @ApiResponse(responseCode = "200",
            description = "Juegos coincidentes en el orden indicado; array vacío si ninguno coincide",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = JuegoResponse.class))))
    @ApiResponse(responseCode = "400",
            description = "Falta algún parámetro, la categoría está en blanco o es demasiado larga, "
                    + "o maxMinutos está fuera de 1 a 600",
            content = @Content(mediaType = "application/json"))
    public List<JuegoResponse> buscarPorCategoriaYDuracion(
            @Parameter(description = "Categoría exacta; hasta 60 caracteres con al menos uno que no sea "
                    + "espacio en blanco",
                    example = "Estrategia", required = true, in = ParameterIn.QUERY)
            @RequestParam("categoria") @NotBlank @Size(max = 60) String categoria,
            @Parameter(description = "Duración máxima en minutos, de 1 a 600, inclusive",
                    example = "75", required = true, in = ParameterIn.QUERY)
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        return aRespuestas(servicio.buscarPorCategoriaYDuracion(categoria, maxMinutos));
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    @Operation(summary = "Buscar el juego más barato para un grupo",
            description = "Entre los juegos que admiten al grupo (minJugadores <= jugadores <= "
                    + "maxJugadores) y duran como máximo el tiempo indicado, devuelve el de menor precio. "
                    + "En empate de precio devuelve el de menor ID.")
    @ApiResponse(responseCode = "200", description = "Juego elegido",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = JuegoResponse.class)))
    @ApiResponse(responseCode = "400",
            description = "Falta algún parámetro o está fuera de rango (jugadores de 1 a 20, "
                    + "maxMinutos de 1 a 600)",
            content = @Content(mediaType = "application/json"))
    @ApiResponse(responseCode = "404", description = "Ningún juego cumple los filtros",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<?> buscarMasBaratoParaGrupo(
            @Parameter(description = "Tamaño del grupo, de 1 a 20",
                    example = "3", required = true, in = ParameterIn.QUERY)
            @RequestParam("jugadores") @Min(1) @Max(20) int jugadores,
            @Parameter(description = "Duración máxima en minutos, de 1 a 600, inclusive",
                    example = "35", required = true, in = ParameterIn.QUERY)
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        Optional<Juego> juego = servicio.buscarMasBaratoParaGrupo(jugadores, maxMinutos);
        if (juego.isEmpty()) {
            ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                    "Ningún juego cumple los filtros");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problema);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    private static List<JuegoResponse> aRespuestas(List<Juego> juegos) {
        List<JuegoResponse> respuestas = new ArrayList<>();
        for (Juego juego : juegos) {
            respuestas.add(JuegoApiMapper.toApi(juego));
        }
        return respuestas;
    }

    private static ResponseEntity<?> aRespuestaOpcional(Optional<Juego> juego, long id) {
        if (juego.isEmpty()) {
            return noEncontrado(id);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    private static ResponseEntity<ProblemDetail> noEncontrado(long id) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "No existe el juego con id " + id);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problema);
    }

    private static void validarJugadores(JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }
}
