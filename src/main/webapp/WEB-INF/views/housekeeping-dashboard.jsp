<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Housekeeping Dashboard</title></head>
<body>
    <h1>Housekeeping — Cleaning Queue</h1>
    <p>Logged in as: <strong><c:out value="${sessionScope.currentUser.fullName}"/></strong></p>
    <form method="post" action="${pageContext.request.contextPath}/logout">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
        <button type="submit">Logout</button>
    </form>
    <hr/>

    <c:if test="${not empty sessionScope.flashSuccess}">
        <p style="color:green;"><c:out value="${sessionScope.flashSuccess}"/></p>
        <c:remove var="flashSuccess" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <p style="color:red;"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <h2>Live Notifications</h2>
    <ul>
        <c:forEach var="notif" items="${notifications}">
            <li><c:out value="${notif}"/></li>
        </c:forEach>
    </ul>

    <h2>Active Cleaning Tasks</h2>
    <table border="1" cellpadding="6">
        <tr><th>Room</th><th>Status</th><th>Assigned To</th><th>Notes</th><th>Action</th></tr>
        <c:forEach var="t" items="${activeTasks}">
            <tr>
                <td><c:out value="${t.room.roomNumber}"/></td>
                <td><c:out value="${t.status}"/></td>
                <td><c:out value="${empty t.assignedTo ? 'Unassigned' : t.assignedTo.fullName}"/></td>
                <td><c:out value="${t.notes}"/></td>
                <td>
                    <c:if test="${t.status == 'PENDING'}">
                        <form method="post" action="${pageContext.request.contextPath}/housekeeping/dashboard" style="display:inline;">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                            <input type="hidden" name="taskId" value="${t.id}"/>
                            <input type="hidden" name="action" value="claim"/>
                            <button type="submit">Claim Room</button>
                        </form>
                    </c:if>
                    <c:if test="${t.status == 'IN_PROGRESS' && t.assignedTo.id == sessionScope.currentUser.id}">
                        <form method="post" action="${pageContext.request.contextPath}/housekeeping/dashboard" style="display:inline;">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                            <input type="hidden" name="taskId" value="${t.id}"/>
                            <input type="hidden" name="action" value="complete"/>
                            <button type="submit">Mark READY</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
    </table>

    <script>
        // Lightweight auto-refresh every 15s for live housekeeping notifications
        setTimeout(() => window.location.reload(), 15000);
    </script>
</body>
</html>