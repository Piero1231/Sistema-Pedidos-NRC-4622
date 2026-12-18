
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Supervisión de pedidos - ISIL</title>

    <c:url var="cssUrl" value="/assets/css/app.css"/>
    <link rel="stylesheet" href="${cssUrl}">

    <style>
        .estado {
            display: inline-block;
            padding: 6px 12px;
            border-radius: 15px;
            font-weight: bold;
            font-size: 12px;
        }

        .pendiente {
            background: #fff0d5;
            color: #925900;
        }

        .revisado {
            background: #d9f5e5;
            color: #176b3a;
        }

        .form-revision {
            display: flex;
            gap: 8px;
            min-width: 230px;
        }

        .form-revision input {
            min-width: 120px;
            width: 100%;
        }

        .form-revision button {
            white-space: nowrap;
        }

        .acciones-supervision {
            margin-bottom: 20px;
        }

        .observacion {
            max-width: 220px;
            overflow-wrap: anywhere;
        }

        .tabla-scroll {
            overflow-x: auto;
        }
    </style>
</head>

<body>

<div class="contenedor">

    <header class="cabecera">
        <div>
            <p class="eyebrow">Spring Boot · Spring MVC</p>
            <h1>Supervisión de pedidos</h1>
            <p class="subtitulo">
                Control de pedidos pendientes y revisiones registradas.
            </p>
        </div>

        <c:url var="logoutUrl" value="/logout"/>

        <form method="post" action="${logoutUrl}">
            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}">
            <button type="submit">Cerrar sesión</button>
        </form>
    </header>

    <section class="tarjeta">

        <div class="acciones-supervision">
            <h2>Control de revisiones</h2>

            <c:url var="pedidosUrl" value="/pedidos"/>
            <a href="${pedidosUrl}" class="boton-link boton-link-primario">
                Volver a pedidos
            </a>
        </div>

        <c:if test="${not empty exito}">
            <div class="alerta exito">
                <c:out value="${exito}"/>
            </div>
        </c:if>

        <c:if test="${not empty error}">
            <div class="alerta error">
                <c:out value="${error}"/>
            </div>
        </c:if>

        <div class="tabla-scroll">
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Cliente</th>
                    <th>Producto</th>
                    <th>Total</th>
                    <th>Estado</th>
                    <th>Observación</th>
                    <th>Fecha de revisión</th>
                    <th>Acción</th>
                </tr>
                </thead>

                <tbody>

                <c:forEach var="pedido"
                           items="${pedidosSupervision}">

                    <tr>
                        <td>
                            <c:out value="${pedido.pedidoId}"/>
                        </td>

                        <td>
                            <c:out value="${pedido.cliente}"/>
                        </td>

                        <td>
                            <c:out value="${pedido.productoCodigo}"/>
                        </td>

                        <td>
                            S/
                            <fmt:formatNumber
                                    value="${pedido.total}"
                                    minFractionDigits="2"
                                    maxFractionDigits="2"/>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${pedido.revisado}">
                                    <span class="estado revisado">
                                        REVISADO
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="estado pendiente">
                                        PENDIENTE
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td class="observacion">
                            <c:choose>
                                <c:when test="${pedido.revisado}">
                                    <c:out value="${pedido.observacion}"/>
                                </c:when>
                                <c:otherwise>
                                    -
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${not empty pedido.fechaRevision}">
                                    <c:out value="${pedido.fechaRevision}"/>
                                </c:when>
                                <c:otherwise>
                                    -
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <c:if test="${not pedido.revisado}">

                                <c:url var="revisarUrl"
                                       value="/supervision/pedidos/${pedido.pedidoId}/revisar"/>

                                <form method="post"
                                      action="${revisarUrl}"
                                      class="form-revision">

                                    <input type="hidden"
                                           name="${_csrf.parameterName}"
                                           value="${_csrf.token}">

                                    <input type="text"
                                           name="observacion"
                                           maxlength="500"
                                           placeholder="Observación"
                                           required>

                                    <button type="submit">
                                        Revisar
                                    </button>
                                </form>

                            </c:if>

                            <c:if test="${pedido.revisado}">
                                <span>Completado</span>
                            </c:if>
                        </td>
                    </tr>

                </c:forEach>

                <c:if test="${empty pedidosSupervision}">
                    <tr>
                        <td colspan="8" class="sin-datos">
                            No hay pedidos disponibles para supervisión.
                        </td>
                    </tr>
                </c:if>

                </tbody>
            </table>
        </div>

    </section>

</div>

</body>
</html>
