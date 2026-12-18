# Sistema de Pedidos basado en Microservicios

**Evaluación Integral – Desarrollo de Aplicaciones Empresariales Avanzado**

| Dato | Información |
|---|---|
| Estudiante | Piero Mauricio Osorio Nakayama |
| NRC | 4622 |
| Modalidad | Individual |
| Rama principal | `main` |

## 1. Descripción del proyecto

El proyecto implementa un Sistema de Pedidos basado en una arquitectura de microservicios. La solución permite gestionar pedidos, consultar productos y disponibilidad de inventario, realizar reservas de stock, revisar pedidos y consultar reportes.

La arquitectura integra servicios desarrollados con Spring Boot y Jakarta EE, utilizando Eureka para el descubrimiento de servicios y Spring Cloud Gateway como punto de entrada para las solicitudes HTTP.

## 2. Arquitectura y componentes

El sistema está compuesto por seis proyectos:

| Proyecto | Puerto | Función |
|---|---:|---|
| discovery-server | 8761 | Registro y descubrimiento de servicios mediante Eureka. |
| api-gateway | 18080 | Enrutamiento y acceso centralizado a las APIs. |
| inventario-service | 8082 | Gestión de productos y stock mediante Jakarta EE y WildFly. |
| pedidos-service | 8085 | Registro y gestión de pedidos e integración con Inventario. |
| pedidos-reportes-service | 8083 | Consultas y generación de reportes. |
| pedidos-web-client | 8081 | Interfaz web desarrollada con Spring MVC y JSP. |

## 3. Tecnologías utilizadas

- Java 21.
- Maven.
- Spring Boot.
- Spring Cloud Gateway.
- Netflix Eureka.
- Jakarta EE.
- WildFly.
- MySQL.
- Microsoft SQL Server.
- Spring MVC y JSP.
- Postman.
- JUnit y MockMvc.

## 4. Estructura del repositorio

```text
Sistema-Pedidos-NRC-4622/
├── 4622_OsorioPiero_Final/
│   ├── api-gateway_ei/
│   │   └── api-gateway/
│   ├── discovery-server_ei/
│   │   └── discovery-server/
│   ├── inventario-service_ei/
│   │   └── inventario-service/
│   ├── pedidos-reportes-service_ei/
│   │   └── pedidos-reportes-service/
│   ├── pedidos-service_ei/
│   │   └── pedidos-service/
│   ├── pedidos-web-client_ei/
│   │   └── pedidos-web-client/
│   └── scripts/
└── .gitignore
```

## 5. Bases de datos

El proyecto utiliza dos motores de base de datos:

- **MySQL:** almacenamiento de pedidos y registros de revisión.
- **Microsoft SQL Server:** almacenamiento y gestión del inventario.

Los scripts SQL se encuentran en la carpeta `scripts`. Antes de ejecutar los servicios, se deben preparar las bases de datos y configurar las conexiones correspondientes.

## 6. Orden recomendado de ejecución

1. Preparar las bases de datos MySQL y SQL Server.
2. Desplegar `inventario-service` en WildFly.
3. Iniciar `discovery-server`.
4. Iniciar `pedidos-service`.
5. Iniciar `pedidos-reportes-service`.
6. Iniciar `api-gateway`.
7. Iniciar `pedidos-web-client`.

Verificar los puertos y las configuraciones de conexión antes de iniciar cada componente.

## 7. Pruebas y validaciones

Durante la evaluación se realizaron pruebas de:

- Registro de pedidos.
- Consulta de productos y stock.
- Reserva de inventario.
- Revisión única de pedidos.
- Validación de datos y control de duplicados.
- Consultas de revisiones y estadísticas.
- Pruebas automatizadas con JUnit.
- Pruebas de API mediante Postman.
- Verificación de Eureka y endpoints Actuator.

## 8. Ejecución de proyectos Maven

Para compilar cada proyecto Spring Boot desde su carpeta correspondiente:

```bash
mvn clean install
```

Para ejecutar las pruebas:

```bash
mvn test
```

La ejecución y el despliegue de Inventario se realizan mediante WildFly, de acuerdo con su configuración Jakarta EE.

## 9. Configuración y seguridad

Configurar las credenciales y parámetros de conexión de las bases de datos mediante archivos locales o variables de entorno.

No se deben publicar contraseñas, claves privadas ni credenciales de acceso en el repositorio.

## 10. Autor

**Piero Mauricio Osorio Nakayama**

Desarrollo de Aplicaciones Empresariales Avanzado – NRC 4622.

Proyecto individual – Evaluación Integral.
