# 🎓 CIPEL — Control de Actividad Investigativa y de Posgrado

![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white) ![Swing](https://img.shields.io/badge/GUI-Java%20Swing-06B6D4?style=for-the-badge) ![Arquitectura](https://img.shields.io/badge/Arquitectura-En%20Capas-10B981?style=for-the-badge) ![Estado](https://img.shields.io/badge/Estado-Completado-blue?style=for-the-badge)

Aplicación de escritorio desarrollada en **Java 8 (Swing)** para el **Vicedecanato de Investigaciones y Posgrado**, orientada a gestionar la producción científica, las líneas de investigación, los cursos de posgrado y el avance académico hacia la defensa de maestría de los docentes y estudiantes de una facultad.

---

## 📋 Tabla de Contenidos

1. [Características Principales](#-caracter%C3%ADsticas-principales)
2. [Arquitectura y Estructura del Proyecto](#-arquitectura-y-estructura-del-proyecto)
3. [Reglas de Negocio y Puntajes](#-reglas-de-negocio-y-puntajes)
4. [Reportes del Sistema](#-reportes-del-sistema)
5. [Diseño de Interfaz (UI/UX)](#-dise%C3%B1o-de-interfaz-uiux)
6. [Persistencia de Datos](#-persistencia-de-datos)
7. [Requisitos e Instalación](#-requisitos-e-instalaci%C3%B3n)
8. [Autores y Créditos](#-autores-y-cr%C3%A9ditos)

---

## ✨ Características Principales

* **Gestión Estructural:** Registro de la Facultad única, Departamentos docentes y Plan de Estudios de Maestría.
* **Gestión de Investigadores:** Control de Docentes (categoría docente y científica) y Estudiantes con validación estricta de Carnet de Identidad (11 dígitos numéricos únicos).
* **Líneas de Investigación:** Asignación de docentes responsables e incorporación de investigadores con sus respectivos temas de trabajo.
* **Producción Científica:** Registro polimórfico de **Artículos** (según grupo de impacto), **Capítulos de Libro** y **Ponencias en Eventos**, con cálculo automático de puntaje anual e histórico.
* **Posgrado y Maestría:** Creación de cursos (impartidos exclusivamente por Doctores), matriculación de docentes, emisión de calificaciones (escala 2–5) y evaluación automática del *Visto Bueno* para defensa de maestría.
* **Asistente Guiado (Wizard):** Flujo secuencial de registro manual con bloqueo inteligente de secciones según dependencias previas, además de carga instantánea de **datos de prueba**.
* **Consultas y Exportación:** Visualización tabular de todas las entidades con opciones de edición/eliminación controlada y exportación directa a archivos `.txt`.

---

## 🏗 Arquitectura y Estructura del Proyecto

El sistema sigue una **arquitectura en capas unidireccional** (`main` → `interfaz` → `controladores` → `logica`), garantizando el desacoplamiento total entre la interfaz gráfica y las reglas del dominio.

```text
CIPEL/
├── datos/
│   └── cipel.txt                  # Archivo de persistencia autogenerado (UTF-8)
└── src/
    ├── main/
    │   └── Main.java              # Punto de entrada, manejador global de excepciones y arranque UI
    ├── controladores/
    │   └── SistemaCipel.java      # Controlador único (Singleton) y fachada de operaciones
    ├── logica/                    # Modelo del dominio, reglas, validaciones y persistencia (Sin Swing)
    │   ├── Articulo.java
    │   ├── CapituloLibro.java
    │   ├── CategoriaCientifica.java
    │   ├── CategoriaDocente.java
    │   ├── CursoPosgrado.java
    │   ├── Departamento.java
    │   ├── Docente.java
    │   ├── EntidadNoEncontradaException.java
    │   ├── Estudiante.java
    │   ├── Facultad.java
    │   ├── GrupoImpacto.java
    │   ├── Investigador.java
    │   ├── LineaInvestigacion.java
    │   ├── MatriculaCurso.java
    │   ├── MatriculaMaestria.java
    │   ├── Nombres.java
    │   ├── OperacionNoPermitidaException.java
    │   ├── ParticipacionLinea.java
    │   ├── PersistenciaException.java
    │   ├── PersistenciaTxt.java
    │   ├── PlanEstudiosMaestria.java
    │   ├── Ponencia.java
    │   ├── ResultadoInvestigativo.java
    │   └── ValidacionException.java
    └── interfaz/                  # Vistas Swing, componentes estilizados y exportadores
        ├── Actualizable.java
        ├── Estilo.java
        ├── ExportadorTxt.java
        ├── Formularios.java
        ├── ManejadorErrores.java
        ├── Navegador.java
        ├── PanelAyuda.java
        ├── PanelCurso.java
        ├── PanelDatosManuales.java
        ├── PanelEstructura.java
        ├── PanelInicio.java
        ├── PanelInvestigador.java
        ├── PanelLinea.java
        ├── PanelListados.java
        ├── PanelReportes.java
        ├── PanelResultado.java
        ├── Pantalla.java
        ├── PestanaCrearCurso.java
        ├── PestanaCrearLinea.java
        ├── PestanaMatricula.java
        ├── PestanaNotas.java
        ├── PestanaParticipantes.java
        ├── Reporte.java
        ├── ReporteActividadDepartamento.java
        ├── ReporteAvanceMaestria.java
        ├── ReporteRankingInvestigadores.java
        ├── ReporteRendimientoCurso.java
        ├── Validador.java
        └── VentanaPrincipal.java
```

### Patrones y Principios Aplicados

* **Singleton (`SistemaCipel`):** Garantiza una única instancia de la facultad compartida en toda la aplicación y centraliza el guardado automático.
* **GRASP Experto:** Cada entidad del dominio calcula sus propias métricas (puntajes, créditos aprobados, promedios y cumplimiento de maestría).
* **GRASP Controlador:** `SistemaCipel` coordina las validaciones cruzadas entre entidades y formatea los datos para la vista.
* **SOLID:** Cumplimiento de Responsabilidad Única (`Nombres`, `Validador`, `PersistenciaTxt`), Abierto/Cerrado (jerarquía de `ResultadoInvestigativo` e interfaz `Reporte`) y Segregación de Interfaces (`Pantalla`, `Actualizable`, `Navegador`).

---

## 📊 Reglas de Negocio y Puntajes

### Evaluación de Resultados Investigativos

| Tipo de Resultado | Clasificación / Grupo | Puntos Otorgados |
| :--- | :--- | :---: |
| **Artículo en Revista** | Web of Science (`WoS`) | **10 pts** |
| **Artículo en Revista** | Grupo 1 | **8 pts** |
| **Artículo en Revista** | Grupo 2 | **6 pts** |
| **Artículo en Revista** | Grupo 3 / Grupo 4 | **4 pts** |
| **Capítulo de Libro** | — | **3 pts** |
| **Ponencia en Evento** | — | **1 pt** |

### Restricciones Clave del Dominio

* **Unicidad:** Solo existe una `Facultad` y un `PlanEstudiosMaestria`.
* **Docencia en Posgrado:** Únicamente los docentes con categoría científica **Doctor** pueden impartir cursos de posgrado. Un profesor no puede matricularse en el curso que imparte.
* **Evaluación:** Las notas son enteros entre `2` y `5` (aprobado a partir de `3`). Un docente puede repetir un curso suspendido en otro año, pero no uno ya aprobado.
* **Visto Bueno de Maestría:** Se otorga automáticamente cuando el docente matriculado aprueba todos los cursos del plan y alcanza la totalidad de los créditos requeridos.
* **Validación de Nombres:** Ningún nombre propio (facultad, departamento, línea, curso, investigador o autor) puede estar vacío ni contener dígitos numéricos.

---

## 📈 Reportes del Sistema

El módulo de reportes (`PanelReportes`) genera cuatro salidas analíticas exportables a `.txt`:

1. **Actividad por Departamento en un Año:** Resume el puntaje investigativo total, la cantidad de cursos impartidos y los créditos obtenidos por los docentes de cada departamento activo.
2. **Ranking de Investigadores por Puntaje:** Clasifica de mayor a menor a los investigadores productivos en el año seleccionado, desglosando puntos por artículos, capítulos y ponencias.
3. **Avance hacia el Visto Bueno de la Maestría:** Muestra créditos acumulados frente al total del plan, asignaturas pendientes y estado del visto bueno por cada maestrante.
4. **Rendimiento por Curso de Posgrado y Año:** Detalla matrícula total, aprobados, suspensos, pendientes de nota y calificación promedio por asignatura impartida.

---

## 🎨 Diseño de Interfaz (UI/UX)

* **Ventana Única (`VentanaPrincipal`):** Navegación fluida sin ventanas emergentes innecesarias, evitando la pérdida de contexto.
* **Paleta Oscura de Alto Contraste (`Estilo.java`):** Diseño moderno en tonos pizarra (`#1A222E`, `#25303E`) con acentos en cian (`#06B6D4`), alertas preventivas en ámbar (`#F59E0B`) y acciones destructivas en rojo (`#EF4444`), incluyendo diálogos modales y `JFileChooser` personalizados.
* **Prevención de Errores:** Uso de `DocumentFilter` (`FiltroCi`) para restringir caracteres en tiempo real, listas desplegables filtradas dinámicamente según reglas de negocio y avisos contextuales antes de cada acción.

---

## 💾 Persistencia de Datos

* Los registros se almacenan automáticamente tras cada operación en `datos/cipel.txt` bajo codificación **UTF-8**, utilizando un formato plano delimitado por `|` con secuencias de escape y escritura atómica mediante archivos temporales (`.tmp`).
* **Tolerancia a Fallos:** Si el archivo de datos presenta corrupción o alteraciones manuales inválidas, el sistema genera un respaldo automático con extensión `.danado`, notifica la línea exacta del error e inicia limpio sin bloquear la ejecución.

---

## 🚀 Requisitos e Instalación

### Prerrequisitos

* **Java Development Kit (JDK) 8** o superior.
* IDE recomendado: **Eclipse**, **IntelliJ IDEA** o **NetBeans** (o compilación directa vía terminal).

### Ejecución desde Terminal

1. Clonar o descargar el repositorio:

   ```bash
   git clone <url-del-repositorio>
   cd CIPEL
   ```

2. Compilar el código fuente:

   ```bash
   mkdir -p bin
   javac -encoding UTF-8 -d bin src/logica/*.java src/controladores/*.java src/interfaz/*.java src/main/*.java
   ```

3. Ejecutar la aplicación:

   ```bash
   java -cp bin main.Main
   ```

---

## 👥 Autores y Créditos

Proyecto desarrollado para la asignatura **Diseño y Programación Orientada a Objetos** — Carrera de **Ingeniería Informática**, **CUJAE (2026)**.

* **Armando Villavicencio Meneses** — Diseño de clases, atributos, lógica del dominio y reportes de actividad por departamento y ranking de investigadores.
* **Ernesto Alejandro García Seuret** — Modelado UML, relaciones, tarjetas CRC, arquitectura de interfaz gráfica (Swing) y reportes de avance de maestría y rendimiento por curso.
