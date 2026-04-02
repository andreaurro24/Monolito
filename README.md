# Sistema Integral Universitario — Monolito Modular

Proyecto educativo que implementa el patrón **Modular Monolith** en Java con Spring Boot 3.  
Dominio: sistema universitario con 3 módulos independientes: **Estudiantes**, **Matrículas** y **Notas**.

## Propósito

Demostrar el camino intermedio entre un monolito acoplado y microservicios, siguiendo la estrategia *MonolithFirst* de Martin Fowler:

> Si puedo extraer un módulo y desplegarlo como servicio independiente cambiando solo la comunicación (de llamada a método a llamada HTTP), el monolito está bien modularizado.

---

## Stack

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.2 |
| Base de datos | H2 en memoria |
| ORM | Spring Data JPA |
| Build | Maven 3.x |
| Testing | JUnit 5 + Mockito |
| Puerto | 8080 |

---

## Arquitectura de Módulos

```
┌─────────────────────────────────────────────────────────┐
│                MONOLITO MODULAR (un solo JAR)           │
│                                                         │
│  ┌──────────────────┐      ┌──────────────────┐         │
│  │  ESTUDIANTES     │◄─────│  MATRÍCULAS      │         │
│  │                  │      │                  │         │
│  │  api/            │      │  api/            │         │
│  │  EstudianteApi   │      │  MatriculaApi    │         │
│  │  internal/       │      │  internal/       │         │
│  │  est_estudiantes │      │  mat_matriculas  │         │
│  └────────┬─────────┘      └────────┬─────────┘         │
│           │                         │                   │
│           └──────────┬──────────────┘                   │
│                      ▼                                  │
│           ┌──────────────────┐                          │
│           │  NOTAS           │                          │
│           │                  │                          │
│           │  api/            │                          │
│           │  NotaApi         │                          │
│           │  internal/       │                          │
│           │  not_notas       │                          │
│           └──────────────────┘                          │
│                                                         │
│  ┌──────────────────┐                                   │
│  │  shared/         │  excepciones + DTOs genéricos     │
│  └──────────────────┘                                   │
└─────────────────────────────────────────────────────────┘
```

### Flujo de dependencias

```
Notas → (EstudianteModuloApi, MatriculaModuloApi)
Matrículas → (EstudianteModuloApi)
Estudiantes → (ningún módulo)
```

### Regla de aislamiento

```java
// CORRECTO: depender de la interfaz pública
private final EstudianteModuloApi estudianteApi;

// PROHIBIDO: cruzar a internal/ de otro módulo
private final EstudianteService estudianteService;   // ❌
private final EstudianteRepository estudianteRepo;   // ❌
```

---

## Estructura de Paquetes

```
src/main/java/com/universidad/sistema/
│
├── SistemaApplication.java               ← Main (paquete raíz)
│
├── estudiantes/
│   ├── api/
│   │   ├── EstudianteModuloApi.java      ← Interfaz pública
│   │   └── dto/EstudianteInfo.java       ← DTO público (record)
│   ├── internal/
│   │   ├── model/Estudiante.java         ← Entidad JPA (est_estudiantes)
│   │   ├── repository/
│   │   ├── service/EstudianteService.java
│   │   ├── controller/EstudianteController.java
│   │   └── EstudianteDataLoader.java
│   └── EstudiantesModulo.java            ← Fachada (implementa la API)
│
├── matriculas/
│   ├── api/
│   │   ├── MatriculaModuloApi.java
│   │   └── dto/MatriculaInfo.java
│   ├── internal/
│   │   ├── model/  Matricula, Materia, Periodo
│   │   ├── repository/
│   │   ├── service/MatriculaService.java ← usa EstudianteModuloApi
│   │   ├── controller/MatriculaController.java
│   │   └── MatriculaDataLoader.java
│   └── MatriculasModulo.java
│
├── notas/
│   ├── api/
│   │   ├── NotaModuloApi.java
│   │   └── dto/  NotaInfo, PromedioInfo
│   ├── internal/
│   │   ├── model/Nota.java               ← estudianteId y materiaId como Long
│   │   ├── repository/
│   │   ├── service/NotaService.java      ← usa EstudianteModuloApi + MatriculaModuloApi
│   │   ├── controller/NotaController.java
│   │   └── NotaDataLoader.java
│   └── NotasModulo.java
│
└── shared/
    ├── exception/  ReglaNegocioException, RecursoNoEncontradoException,
    │               GlobalExceptionHandler
    └── dto/ErrorResponse.java
```

---

## Ejecutar el Proyecto

### Con Maven

```bash
./mvnw spring-boot:run
```

### Con Docker

```bash
docker build -t sistema-universitario .
docker run -p 8080:8080 sistema-universitario
```

### Con Docker Compose

```bash
docker compose up
```

---

## Endpoints REST

### Estudiantes — `/api/estudiantes`

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/estudiantes` | Listar todos |
| GET | `/api/estudiantes/{id}` | Buscar por ID |
| GET | `/api/estudiantes/codigo/{codigo}` | Buscar por código |
| POST | `/api/estudiantes` | Crear estudiante |
| PUT | `/api/estudiantes/{id}` | Actualizar nombre/email |

**Crear estudiante:**
```json
POST /api/estudiantes
{
  "nombre": "Ana García López",
  "codigo": "EST-006",
  "email": "ana.garcia@unisabana.edu.co"
}
```

---

### Matrículas — `/api/matriculas` y `/api/materias`

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/matriculas` | Matricular estudiante |
| GET | `/api/matriculas/estudiante/{id}` | Matrículas de un estudiante |
| GET | `/api/matriculas/verificar?estudianteId=1&materiaId=1` | Verificar si está matriculado |
| GET | `/api/materias` | Listar materias |
| POST | `/api/materias` | Crear materia |

**Matricular:**
```json
POST /api/matriculas
{
  "estudianteId": 1,
  "materiaId": 1,
  "periodoId": 1
}
```

---

### Notas — `/api/notas`

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/notas` | Registrar nota |
| GET | `/api/notas/estudiante/{id}` | Todas las notas de un estudiante |
| GET | `/api/notas/estudiante/{id}/materia/{id}` | Notas por materia |
| GET | `/api/notas/estudiante/{id}/materia/{id}/promedio` | Promedio ponderado |

**Registrar nota:**
```json
POST /api/notas
{
  "estudianteId": 1,
  "materiaId": 1,
  "corte": 1,
  "valor": 4.5
}
```

**Respuesta de promedio:**
```json
{
  "estudianteId": 1,
  "nombreEstudiante": "Ana García López",
  "materiaId": 1,
  "nombreMateria": "Arquitectura de Software",
  "notaCorte1": 4.0,
  "notaCorte2": 3.8,
  "notaCorte3": 4.2,
  "promedioPonderado": 4.02,
  "aprobado": true
}
```

---

## Reglas de Negocio

### Módulo Estudiantes
- Código de estudiante único en el sistema.
- Email obligatorio con dominio `@unisabana.edu.co`.

### Módulo Matrículas
- El estudiante debe existir (validado via `EstudianteModuloApi`).
- Máximo **7 materias** por periodo.
- No se permite duplicar matrícula (mismo estudiante + materia + periodo).

### Módulo Notas
- El estudiante debe estar **matriculado** en la materia (validado via `MatriculaModuloApi`).
- Nota entre **0.0 y 5.0**.
- Cortes: **1, 2 o 3** (no duplicables).
- Promedio ponderado: corte 1 (30%) + corte 2 (30%) + corte 3 (40%).
- **Aprobado** si promedio ≥ 3.0.

---

## Tablas en Base de Datos

Las tablas usan prefijo por módulo para visualizar el aislamiento en H2 Console:

| Tabla | Módulo propietario |
|---|---|
| `est_estudiantes` | Estudiantes |
| `mat_materias` | Matrículas |
| `mat_periodos` | Matrículas |
| `mat_matriculas` | Matrículas |
| `not_notas` | Notas |

**H2 Console:** `http://localhost:8080/h2-console`  
**JDBC URL:** `jdbc:h2:mem:universidaddb`  
**Usuario:** `sa` / **Contraseña:** *(vacía)*

> No hay JOINs entre tablas de diferentes módulos. Si Notas necesita el nombre de un estudiante, lo pide a `EstudianteModuloApi`, no con un JOIN a `est_estudiantes`.

---

## Tests

```bash
./mvnw test
```

Los tests unitarios demuestran el aislamiento modular: cada módulo se testea mockeando las APIs de los otros.

```
NotaServiceTest
  ✓ debe lanzar excepción cuando el estudiante no existe
  ✓ debe lanzar excepción cuando no está matriculado
  ✓ debe lanzar excepción cuando la nota está fuera de rango
  ✓ debe lanzar excepción cuando la nota es duplicada
  ✓ debe registrar la nota exitosamente con todas las validaciones
  ✓ debe calcular promedio ponderado correctamente (30-30-40)
  ✓ debe marcar como reprobado cuando promedio < 3.0
  ✓ debe retornar Optional.empty() si no hay notas

MatriculaServiceTest
  ✓ debe lanzar excepción cuando el estudiante no existe
  ✓ debe lanzar excepción cuando se supera el límite de 7 materias
  ✓ debe lanzar excepción cuando la matrícula es duplicada
  ✓ debe lanzar excepción cuando la materia no existe
  ✓ debe matricular exitosamente con todas las validaciones
```

---

## Datos de Ejemplo (cargados al iniciar)

**Estudiantes:** Ana García, Carlos Martínez, Laura Rodríguez, Andrés Pérez, Valentina Torres  
**Materias:** Arquitectura de Software, Bases de Datos, Programación Orientada a Objetos  
**Periodo activo:** 2026-1  
**Matrículas:** 9 registros distribuidos entre los estudiantes  
**Notas:** 16 notas de ejemplo con diferentes cortes

---

## Atributos de Calidad

| Atributo | Cómo lo favorece este diseño |
|---|---|
| **Modificabilidad** | Cambiar internos de un módulo no afecta a otros si la API no cambia |
| **Testabilidad** | Cada módulo se testea aislado mockeando las interfaces públicas |
| **Desplegabilidad** | Un solo artefacto, sin overhead de distribución |
| **Rendimiento** | Comunicación entre módulos = llamada a método en memoria |
| **Escalabilidad futura** | Estructura lista para extraer módulos como microservicios |

---

## Camino a Microservicios

Si en el futuro se decide extraer, por ejemplo, el módulo Estudiantes como microservicio:

1. Se crea una implementación HTTP de `EstudianteModuloApi`:
```java
@Component
@Profile("microservicios")
public class EstudiantesHttpClient implements EstudianteModuloApi {
    // Llama a http://estudiantes-service/api/...
}
```

2. `MatriculaService` y `NotaService` **no cambian**. Ya dependen de la interfaz.

Eso es la Regla de Oro del Monolito Modular cumplida.
