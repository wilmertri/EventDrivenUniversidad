# Event-Driven Architecture — Sistema de Notas Universitario

Dos proyectos Spring Boot que implementan el **mismo dominio** (registro de notas) con **dos brokers distintos**: RabbitMQ y Apache Kafka. El objetivo es ver en código cómo el patrón Event-Driven desacopla al productor de sus consumidores.

---

## Flujo de Eventos

```
Profesor
   │
   ▼
POST /api/notas
   │
   ▼
┌─────────────────────────────────────────────────────┐
│  NotaService                                        │
│  1. Valida nota (0.0 - 5.0)                         │
│  2. Guarda en BD (H2)                               │
│  3. Publica evento NotaRegistrada  ──────────────►  │ Broker
└─────────────────────────────────────────────────────┘
                                            │
                         ┌──────────────────┼──────────────────┐
                         ▼                  ▼                  ▼
                  EmailConsumer    PromedioConsumer    AlertaConsumer
                  📧 Notifica       📊 Recalcula        ⚠️ Detecta
                  al estudiante     promedio            riesgo < 3.0
```

**Regla clave**: `NotaService` no conoce a ninguno de los 3 consumidores. Agregar un 4to consumidor = crear 1 clase nueva. Cero cambios en el productor.

---

## Prerrequisitos

- Java 17+
- Maven 3.8+
- Docker + Docker Compose

---

## PARTE 1 — Versión RabbitMQ

### Arquitectura RabbitMQ

```
NotaService
    │
    ▼ rabbitTemplate.convertAndSend("notas.exchange", "nota.registrada", evento)
    │
┌───┴────────────────────────────────────┐
│  TopicExchange: notas.exchange         │
│  Routing Key:   nota.registrada        │
└───┬────────────────┬────────────────┬──┘
    │                │                │
    ▼                ▼                ▼
notas.email.queue  notas.promedio.queue  notas.alerta.queue
    │                │                │
    ▼                ▼                ▼
EmailConsumer  PromedioConsumer  AlertaConsumer
```

### Ejecutar

```bash
cd version-rabbitmq

# Opción A: Solo Docker (recomendado)
docker compose up --build

# Opción B: RabbitMQ en Docker, app local
docker compose up rabbitmq -d
mvn spring-boot:run
```

### RabbitMQ Management UI

- URL: http://localhost:15672
- Usuario: `guest` / Contraseña: `guest`
- Pestaña "Queues" → ver mensajes en `notas.email.queue`, `notas.promedio.queue`, `notas.alerta.queue`

---

## PARTE 2 — Versión Kafka

### Arquitectura Kafka

```
NotaService
    │
    ▼ kafkaTemplate.send("notas-eventos", estudianteId, evento)
    │
┌───┴────────────────────────────────────────────────┐
│  Topic: notas-eventos (3 particiones)              │
│  Key: estudianteId (determina la partición)        │
└───┬────────────────────────────────────────────────┘
    │
    ├──► email-group     → EmailConsumer     📧
    ├──► promedio-group  → PromedioConsumer  📊
    └──► alerta-group    → AlertaConsumer    ⚠️

Cada Consumer Group lee TODOS los mensajes del topic de forma independiente.
```

### Ejecutar

```bash
cd version-kafka

# Opción A: Todo en Docker (recomendado)
docker compose up --build

# Opción B: Kafka en Docker, app local
docker compose up zookeeper kafka -d
# Esperar ~20 segundos que Kafka inicie
mvn spring-boot:run
```

---

## Ejemplos cURL

### Registrar nota (nota excelente)

```bash
curl -X POST http://localhost:8080/api/notas \
  -H "Content-Type: application/json" \
  -d '{
    "estudianteId": 1,
    "estudianteNombre": "Juan Pérez",
    "estudianteEmail": "juan.perez@universidad.edu.co",
    "materiaId": 1,
    "materiaNombre": "Programación Orientada a Objetos",
    "corte": 1,
    "valor": 4.5
  }'
```

**Consola esperada:**
```
📧 Email enviado a juan.perez@universidad.edu.co: Nueva nota 4.5 en Programación Orientada a Objetos (Corte 1)
📊 Promedio actualizado: estudiante=1, materia=1 → 4.50
✅ Estudiante Juan Pérez está en buen rendimiento. Promedio: 4.50
```

### Registrar nota en riesgo académico

```bash
curl -X POST http://localhost:8080/api/notas \
  -H "Content-Type: application/json" \
  -d '{
    "estudianteId": 2,
    "estudianteNombre": "María López",
    "estudianteEmail": "maria.lopez@universidad.edu.co",
    "materiaId": 2,
    "materiaNombre": "Arquitectura de Software",
    "corte": 2,
    "valor": 2.5
  }'
```

**Consola esperada:**
```
📧 Email enviado a maria.lopez@universidad.edu.co: Nueva nota 2.5 en Arquitectura de Software (Corte 2)
📊 Promedio actualizado: estudiante=2, materia=2 → 2.50
⚠️  ALERTA ACADÉMICA: María López en riesgo (promedio 2.50 < 3.0) en Arquitectura de Software
```

### Listar todas las notas

```bash
curl http://localhost:8080/api/notas
```

### Ver estudiantes pre-cargados

```bash
curl http://localhost:8080/api/estudiantes
```

---

## Tabla Comparativa: RabbitMQ vs Kafka

| Aspecto | RabbitMQ | Kafka |
|---------|----------|-------|
| **Modelo** | Exchange → Queues | Topics → Particiones |
| **Enrutamiento** | Routing Keys + Bindings | Topics directos |
| **Fan-out** | Una cola por consumidor | Un Consumer Group por consumidor |
| **Persistencia** | Mensaje se borra al consumirse | Log inmutable, retención configurable |
| **Orden** | Por cola (FIFO) | Por partición |
| **Replay** | No (por defecto) | Sí (reset de offset) |
| **Ideal para** | Tareas de trabajo, colas complejas | Streams de eventos, audit log, replay |
| **UI de administración** | Management UI (:15672) | Kafka UI (externo) |

---

## Cómo Agregar un Nuevo Consumidor

### Escenario: Agregar un consumidor que registra en un sistema de reportes

**Con RabbitMQ** — solo crear 2 archivos:

1. `NotificacionReportesConsumer.java`:
```java
@Component
@Slf4j
public class NotificacionReportesConsumer {

    // EVENT-DRIVEN: Una clase nueva, cero cambios en el productor
    @RabbitListener(queues = "notas.reportes.queue")
    public void onNotaRegistrada(NotaRegistradaEvento evento) {
        System.out.printf("📈 Reporte: nota %.1f de %s enviada al sistema de reportes%n",
            evento.getValor(), evento.getEstudianteNombre());
    }
}
```

2. En `RabbitConfig.java`, agregar:
```java
@Bean
public Queue reportesQueue() { return new Queue("notas.reportes.queue", true); }

@Bean
public Binding reportesBinding(Queue reportesQueue, TopicExchange notasExchange) {
    return BindingBuilder.bind(reportesQueue).to(notasExchange).with("nota.registrada");
}
```

**Con Kafka** — solo crear 1 archivo:

```java
@Component
@Slf4j
public class NotificacionReportesConsumer {

    // EVENT-DRIVEN: groupId único → lee TODOS los mensajes del topic
    @KafkaListener(topics = "notas-eventos", groupId = "reportes-group")
    public void onNotaRegistrada(NotaRegistradaEvento evento) {
        System.out.printf("📈 Reporte: nota %.1f de %s enviada al sistema de reportes%n",
            evento.getValor(), evento.getEstudianteNombre());
    }
}
```

**El productor `NotaService` no se modifica en ninguno de los dos casos.**

---

## Estructura del Proyecto

```
event-driven-universidad/
├── README.md
├── CLAUDE.md
├── version-rabbitmq/
│   ├── docker-compose.yml
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/universidad/eventos/
│       ├── EventosRabbitApplication.java
│       ├── config/RabbitConfig.java
│       ├── event/NotaRegistradaEvento.java
│       ├── producer/
│       │   ├── controller/NotaController.java
│       │   ├── service/NotaService.java
│       │   ├── repository/NotaRepository.java
│       │   ├── dto/{NotaRequest, NotaResponse}.java
│       │   └── model/{Nota, Estudiante, Materia}.java
│       └── consumer/
│           ├── EmailConsumer.java      ← @RabbitListener
│           ├── PromedioConsumer.java   ← @RabbitListener
│           └── AlertaConsumer.java     ← @RabbitListener
└── version-kafka/
    ├── docker-compose.yml
    ├── Dockerfile
    ├── pom.xml
    └── src/main/java/com/universidad/eventos/
        ├── EventosKafkaApplication.java
        ├── config/{KafkaProducerConfig, KafkaConsumerConfig, KafkaTopicConfig}.java
        ├── event/NotaRegistradaEvento.java   ← IDÉNTICO al de RabbitMQ
        ├── producer/ (misma estructura)
        └── consumer/
            ├── EmailConsumer.java      ← @KafkaListener(groupId="email-group")
            ├── PromedioConsumer.java   ← @KafkaListener(groupId="promedio-group")
            └── AlertaConsumer.java     ← @KafkaListener(groupId="alerta-group")
```
