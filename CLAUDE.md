# CLAUDE.md — Proyecto Java: Monolito Modular (Modular Monolith)

## Propósito del Proyecto

Este es un proyecto educativo que implementa un **Monolito Modular**: un sistema que se despliega como una sola unidad pero está organizado internamente en módulos con fronteras claras, APIs internas bien definidas, y datos aislados por módulo.

El objetivo pedagógico es demostrar el **camino intermedio** entre un monolito acoplado y microservicios: obtener los beneficios de modularidad sin pagar el precio de la distribución. Es la estrategia "MonolithFirst" de Martin Fowler llevada a la práctica.

El dominio es un **Sistema Universitario Integral** con 3 módulos: Estudiantes, Notas y Matrículas.

---

## La Regla de Oro

> Si puedo extraer un módulo del monolito y desplegarlo como servicio independiente
> cambiando solo la comunicación (de llamada a método a llamada HTTP),
> entonces el monolito está bien modularizado.

Toda decisión de diseño en este proyecto se evalúa contra esta regla.

---

## Stack Tecnológico

- **Lenguaje:** Java 17+
- **Framework:** Spring Boot 3.x
- **Base de datos:** H2 en memoria (cada módulo con tablas separadas por prefijo)
- **ORM:** Spring Data JPA
- **Build:** Maven
- **Testing:** JUnit 5 + Mockito
- **Puerto:** 8080

---

## Arquitectura

### Diagrama de Módulos

```
┌─────────────────────────────────────────────────────────┐
│                MONOLITO MODULAR                         │
│              (un solo JAR desplegable)                  │
│                                                         │
│  ┌─────────────────┐    ┌─────────────────┐             │
│  │   MÓDULO        │    │   MÓDULO        │             │
│  │  ESTUDIANTES    │◄───│  MATRÍCULAS     │             │
│  │                 │    │                 │             │
│  │  api/           │    │  api/           │             │
│  │    EstudianteApi│    │    MatriculaApi │             │
│  │  internal/      │    │  internal/      │             │
│  │    controller/  │    │    controller/  │             │
│  │    service/     │    │    service/     │             │
│  │    repository/  │    │    repository/  │             │
│  │    model/       │    │    model/       │             │
│  │                 │    │                 │             │
│  │  Tablas:        │    │  Tablas:        │             │
│  │  est_*          │    │  mat_*          │             │
│  └────────┬────────┘    └───────┬─────────┘             │
│           │                     │                       │
│           │    ┌────────────────┘                       │
│           ▼    ▼                                        │
│  ┌─────────────────┐                                    │
│  │   MÓDULO        │                                    │
│  │   NOTAS         │                                    │
│  │                 │                                    │
│  │  api/           │   Depende de EstudianteApi         │
│  │    NotaApi      │   y MatriculaApi (interfaces)      │
│  │  internal/      │   NO de sus clases internas        │
│  │    ...          │                                    │
│  │                 │                                    │
│  │  Tablas:        │                                    │
│  │  not_*          │                                    │
│  └─────────────────┘                                    │
│                                                         │
│  ┌─────────────────┐                                    │
│  │  shared/        │  Código transversal mínimo:        │
│  │                 │  excepciones, DTOs compartidos     │
│  └─────────────────┘                                    │
└─────────────────────────────────────────────────────────┘
```

### Estructura de Paquetes

```
com.universidad.sistema/
├── estudiantes/                      ← MÓDULO ESTUDIANTES
│   ├── api/                          ← API pública (lo que otros módulos pueden usar)
│   │   ├── EstudianteModuloApi.java  ← Interfaz: contrato del módulo
│   │   └── dto/
│   │       └── EstudianteInfo.java   ← DTO público (datos que comparte con otros módulos)
│   └── internal/                     ← PRIVADO (nadie fuera de este módulo lo toca)
│       ├── controller/
│       │   └── EstudianteController.java
│       ├── service/
│       │   └── EstudianteService.java
│       ├── repository/
│       │   └── EstudianteRepository.java
│       └── model/
│           └── Estudiante.java       ← Entidad JPA (tabla: est_estudiantes)
│
├── notas/                            ← MÓDULO NOTAS
│   ├── api/
│   │   ├── NotaModuloApi.java
│   │   └── dto/
│   │       ├── NotaInfo.java
│   │       └── PromedioInfo.java
│   └── internal/
│       ├── controller/
│       │   └── NotaController.java
│       ├── service/
│       │   └── NotaService.java      ← Depende de EstudianteModuloApi (interfaz, NO de internal/)
│       ├── repository/
│       │   └── NotaRepository.java
│       └── model/
│           └── Nota.java             ← Entidad JPA (tabla: not_notas)
│
├── matriculas/                       ← MÓDULO MATRÍCULAS
│   ├── api/
│   │   ├── MatriculaModuloApi.java
│   │   └── dto/
│   │       └── MatriculaInfo.java
│   └── internal/
│       ├── controller/
│       │   └── MatriculaController.java
│       ├── service/
│       │   └── MatriculaService.java
│       ├── repository/
│       │   └── MatriculaRepository.java
│       └── model/
│           ├── Matricula.java        ← Entidad JPA (tabla: mat_matriculas)
│           └── Periodo.java
│
├── shared/                           ← CÓDIGO TRANSVERSAL (mínimo)
│   ├── exception/
│   │   ├── ReglaNegocioException.java
│   │   ├── RecursoNoEncontradoException.java
│   │   └── GlobalExceptionHandler.java
│   └── dto/
│       └── ErrorResponse.java
│
└── config/
    └── SistemaApplication.java       ← Main + configuración
```

---

## Reglas Arquitectónicas OBLIGATORIAS

### Reglas de Módulo (Las más importantes)

1. **Un módulo SOLO accede a otro a través de su API (interfaz):**
   ```java
   // ✅ CORRECTO: NotaService usa la interfaz pública
   private final EstudianteModuloApi estudianteApi;
   
   // ❌ PROHIBIDO: NotaService accede a internal/ de otro módulo
   private final EstudianteRepository estudianteRepo;  // ¡NO!
   private final EstudianteService estudianteService;   // ¡NO!
   ```

2. **Las clases en `internal/` son package-private o solo accesibles dentro del módulo.** Nunca las importa otro módulo.

3. **Cada módulo tiene sus propias tablas con prefijo:**
   - Módulo Estudiantes: `est_estudiantes`
   - Módulo Notas: `not_notas`, `not_materias`
   - Módulo Matrículas: `mat_matriculas`, `mat_periodos`

4. **NO hay JOINs entre tablas de diferentes módulos.** Si notas necesita el nombre del estudiante, lo pide a `EstudianteModuloApi.buscarPorId()`, no hace JOIN con `est_estudiantes`.

5. **Los DTOs de API (`api/dto/`) son los únicos objetos compartidos.** Las entidades JPA (`internal/model/`) nunca salen del módulo.

### Reglas Internas (Dentro de cada módulo)

Dentro de cada módulo se aplica Layered:
- Controller → Service → Repository
- Lógica de negocio en Service
- Inyección por constructor

### La Carpeta `shared/`

- Debe ser **mínima**: solo excepciones comunes y DTOs genéricos.
- Si `shared/` crece mucho, es señal de que los módulos no están bien definidos.
- NUNCA poner lógica de negocio en shared.

---

## Patrones de Código

### API de Módulo (Interfaz Pública)

```java
/**
 * MODULAR MONOLITH: API pública del módulo Estudiantes.
 *
 * Esta interfaz es el CONTRATO que otros módulos usan para
 * acceder a datos de estudiantes. Es el equivalente a un
 * endpoint REST si este módulo fuera un microservicio.
 *
 * REGLA: Otros módulos SOLO conocen esta interfaz.
 * No saben nada del Service, Repository o entidad interna.
 */
public interface EstudianteModuloApi {

    Optional<EstudianteInfo> buscarPorId(Long id);

    Optional<EstudianteInfo> buscarPorCodigo(String codigo);

    List<EstudianteInfo> listarTodos();

    boolean existe(Long id);
}
```

### DTO Público del Módulo

```java
/**
 * MODULAR MONOLITH: DTO público que el módulo Estudiantes
 * comparte con el mundo exterior.
 *
 * Es un subconjunto de la entidad Estudiante: solo los datos
 * que otros módulos necesitan. La entidad completa con sus
 * relaciones JPA NUNCA sale del módulo.
 */
public record EstudianteInfo(
    Long id,
    String nombre,
    String codigo,
    String email
) {
    // Factory method: convierte entidad interna → DTO público
    public static EstudianteInfo fromEntity(Estudiante estudiante) {
        return new EstudianteInfo(
            estudiante.getId(),
            estudiante.getNombre(),
            estudiante.getCodigo(),
            estudiante.getEmail()
        );
    }
}
```

### Implementación de la API del Módulo

```java
/**
 * MODULAR MONOLITH: Implementación de la API del módulo.
 *
 * Esta clase es el PUENTE entre la interfaz pública (api/)
 * y la implementación interna (internal/). Está en el paquete
 * raíz del módulo (no en internal/) para que sea visible.
 */
@Component
@RequiredArgsConstructor
public class EstudiantesModulo implements EstudianteModuloApi {

    // Usa el Service interno (dentro del mismo módulo, esto es válido)
    private final EstudianteService estudianteService;

    @Override
    public Optional<EstudianteInfo> buscarPorId(Long id) {
        return estudianteService.buscarPorId(id)
            .map(EstudianteInfo::fromEntity);
    }

    @Override
    public List<EstudianteInfo> listarTodos() {
        return estudianteService.listarTodos().stream()
            .map(EstudianteInfo::fromEntity)
            .collect(Collectors.toList());
    }

    @Override
    public boolean existe(Long id) {
        return estudianteService.existe(id);
    }
}
```

### Service que Consume API de Otro Módulo

```java
/**
 * MODULAR MONOLITH: NotaService depende de EstudianteModuloApi,
 * no de EstudianteService ni de EstudianteRepository.
 *
 * Si mañana el módulo de estudiantes se extrae como microservicio,
 * solo hay que cambiar la implementación de EstudianteModuloApi
 * (de llamada local a llamada HTTP). NotaService NO cambia.
 */
@Service
@RequiredArgsConstructor
public class NotaService {

    private final NotaRepository notaRepository;

    // MODULAR MONOLITH: depende de la API, no de la implementación
    private final EstudianteModuloApi estudianteApi;
    private final MatriculaModuloApi matriculaApi;

    public NotaInfo registrarNota(RegistrarNotaRequest request) {
        // Verificar que el estudiante existe (via API del módulo)
        EstudianteInfo estudiante = estudianteApi.buscarPorId(request.estudianteId())
            .orElseThrow(() -> new RecursoNoEncontradoException(
                "Estudiante no encontrado: " + request.estudianteId()));

        // Verificar que está matriculado en la materia (via API del módulo)
        if (!matriculaApi.estaMatriculado(request.estudianteId(), request.materiaId())) {
            throw new ReglaNegocioException(
                "El estudiante no está matriculado en esta materia");
        }

        // Reglas de negocio propias del módulo de notas
        validarRangoNota(request.valor());
        validarNotaDuplicada(request);

        // Persistir (usa su propio repository)
        Nota nota = new Nota();
        nota.setEstudianteId(request.estudianteId());  // Solo guarda el ID, no la entidad
        nota.setMateriaId(request.materiaId());
        nota.setCorte(request.corte());
        nota.setValor(request.valor());

        return NotaInfo.fromEntity(notaRepository.save(nota), estudiante.nombre());
    }
}
```

---

## Reglas de Negocio por Módulo

### Módulo Estudiantes
- Código de estudiante único
- Email con formato válido y dominio @unisabana.edu.co
- Nombre obligatorio

### Módulo Notas
- Nota entre 0.0 y 5.0
- 3 cortes por materia
- No duplicar nota (mismo estudiante + materia + corte)
- Promedio ponderado para aprobar >= 3.0
- Solo puede registrar nota si el estudiante está matriculado (consulta al módulo Matrículas)

### Módulo Matrículas
- Un estudiante puede matricularse en máximo 7 materias por periodo
- No duplicar matrícula (mismo estudiante + materia + periodo)
- Solo puede matricularse si el estudiante existe (consulta al módulo Estudiantes)

---

## Atributos de Calidad

| QA | Cómo lo favorece el Monolito Modular |
|---|---|
| **Modificabilidad** | Cambiar un módulo no afecta a otros si la API no cambia. Refactoring interno es libre. |
| **Testabilidad** | Cada módulo se testea aislado mockando las APIs de otros módulos. |
| **Desplegabilidad** | Un solo artefacto (simple), pero preparado para separarse cuando sea necesario. |
| **Rendimiento** | Comunicación entre módulos es llamada a método en memoria (rápido). |
| **Escalabilidad** | Limitada (escala como monolito), pero la estructura modular facilita la futura migración. |

---

## Anti-patrones a EVITAR

1. **Importar clases de `internal/` de otro módulo:** Es la violación más grave. Si necesitas algo de otro módulo, debe estar en su `api/`.
2. **JOIN entre tablas de diferentes módulos:** Si notas necesita el nombre del estudiante, lo pide vía API, no hace JOIN con `est_estudiantes`.
3. **Entidades JPA compartidas:** Cada módulo tiene sus propias entidades. Compartir entidades acopla los módulos.
4. **`shared/` que crece sin control:** Si shared tiene más de 5-6 clases, algo anda mal.
5. **Dependencias circulares:** Si A depende de B y B depende de A, hay un problema de diseño. Extraer la funcionalidad común a un tercer módulo o a shared.

---

## Comandos Útiles

```bash
mvn spring-boot:run
# http://localhost:8080/api/estudiantes
# http://localhost:8080/api/notas
# http://localhost:8080/api/matriculas
# http://localhost:8080/h2-console (JDBC URL: jdbc:h2:mem:universidaddb)
```

---

## Notas para Claude Code

- Cada archivo debe tener un comentario al inicio con el prefijo **"// MODULAR MONOLITH:"** explicando su rol.
- Las APIs de módulo son el corazón del proyecto. Deben estar impecablemente documentadas.
- Usar Java Records para los DTOs públicos de cada módulo.
- Cada módulo carga sus propios datos de ejemplo via un DataLoader propio.
- Los tests de un módulo deben mockear las APIs de otros módulos, demostrando el aislamiento.
- Las tablas usan prefijo por módulo (est_, not_, mat_) para que sea visual en H2 console.
- Nota.java guarda `estudianteId` (Long), NO una referencia @ManyToOne a Estudiante.java de otro módulo. Esto es intencional: cada módulo es dueño de sus propias entidades.
