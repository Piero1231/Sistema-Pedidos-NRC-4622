
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Supervisión de pedidos</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f4f6f9;
            margin: 30px;
            color: #263238;
        }

        .contenedor {
            max-width: 1200px;
            margin: auto;
            background: white;
            padding: 25px;
            border-radius: 10px;
        }

        h1 { color: #17365d; }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
        }

        th, td {
            border: 1px solid #ddd;
            padding: 11px;
            text-align: left;
        }

        th {
            background: #17365d;
            color: white;
        }

        tr:nth-child(even) {
            background: #f2f5f9;
        }

        .estado {
            font-weight: bold;
            color: #16803c;
        }

        .pendiente {
            font-weight: bold;
            color: #b7791f;
        }

        input[type=text] {
            width: 90%;
            padding: 8px;
            margin-bottom: 5px;
        }

        button {
            background: #17365d;
            color: white;
            border: none;
            padding: 9px 14px;
            cursor: pointer;
            border-radius: 5px;
        }

        button:hover {
            background: #24518a;
        }

        .mensaje {
            padding: 12px;
            background: #e1f5e8;
            color: #176b35;
            margin: 15px 0;
        }

        .error {
            padding: 12px;
            background: #fde8e8;
            color: #a12626;
            margin: 15px 0;
        }

        a { color: #17365d; }
    </style>
</head>

<body>

<div class="contenedor">

    <h1>Supervisión de pedidos</h1>

    <p>Consulta y registra las revisiones de los pedidos.</p>

    <p>
        <a href="${pageContext.request.contextPath}/pedidos">
            Volver a gestión de pedidos
        </a>
    </p>

    <c:if test="${not empty mensaje}">
        <div class="mensaje">
            <c:out value="${mensaje}"/>
        </div>
    </c:if>

    <c:if test="${not empty error}">
        <div class="error">
            <c:out value="${error}"/>
        </div>
    </c:if>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>Cliente</th>
            <th>Producto</th>
            <th>Cantidad</th>
            <th>Total</th>
            <th>Estado</th>
            <th>Observación / Acción</th>
        </tr>
        </thead>

        <tbody>

        <c:forEach var="pedido" items="${pedidos}">

            <tr>
                <td>${pedido.id}</td>

                <td>
                    <c:out value="${pedido.cliente}"/>
                </td>

                <td>
                    <c:out value="${pedido.productoNombre}"/>
                </td>

                <td>${pedido.cantidad}</td>

                <td>S/ ${pedido.total}</td>

                <td>
                    <c:choose>
                        <c:when test="${not empty revisionesPorPedido[pedido.id]}">
                            <span class="estado">REVISADO</span>
                        </c:when>

                        <c:otherwise>
                            <span class="pendiente">PENDIENTE</span>
                        </c:otherwise>
                    </c:choose>
                </td>

                <td>
                    <c:choose>

                        <c:when test="${not empty revisionesPorPedido[pedido.id]}">

                            <c:out value="${revisionesPorPedido[pedido.id].observacion}"/>

                        </c:when>

                        <c:otherwise>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/revisiones">

                                <!-- TOKEN CSRF DE SPRING SECURITY -->
                                <input type="hidden"
                                       name="${_csrf.parameterName}"
                                       value="${_csrf.token}"/>

                                <!-- ID DEL PEDIDO -->
                                <input type="hidden"
                                       name="pedidoId"
                                       value="${pedido.id}"/>

                                <!-- OBSERVACIÓN -->
                                <input type="text"
                                       name="observacion"
                                       maxlength="500"
                                       placeholder="Escriba la observación"
                                       required/>

                                <button type="submit">
                                    Revisar
                                </button>

                            </form>

                        </c:otherwise>

                    </c:choose>
                </td>
            </tr>

        </c:forEach>

        </tbody>
    </table>

</div>

</body>
</html>
