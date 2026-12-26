<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Staff Dashboard</title></head>
<body>
    <h1>Front Desk — Staff Dashboard</h1>
    <p>Logged in as: <strong><c:out value="${sessionScope.currentUser.fullName}"/></strong> (${sessionScope.currentUser.role})
       | Policy: Check-in ${checkInTime}, Check-out ${checkOutTime}</p>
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

    <table border="1" cellpadding="6">
        <tr>
            <th>Code</th><th>Guest</th><th>Room</th><th>Room Status</th>
            <th>Dates</th><th>Total</th><th>Booking Status</th><th>Action</th>
        </tr>
        <c:forEach var="res" items="${reservations}">
            <tr>
                <td><c:out value="${res.confirmationCode}"/></td>
                <td><c:out value="${res.guest.fullName}"/></td>
                <td><c:out value="${res.room.roomNumber}"/></td>
                <td><strong><c:out value="${res.room.housekeepingStatus}"/></strong></td>
                <td>${res.checkInDate} → ${res.checkOutDate}</td>
                <td>${res.totalPrice}</td>
                <td><c:out value="${res.status}"/></td>
                <td>
                    <c:if test="${res.status == 'CONFIRMED'}">
                        <form method="post" action="${pageContext.request.contextPath}/staff/dashboard" style="display:inline;">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                            <input type="hidden" name="reservationId" value="${res.id}"/>
                            <input type="hidden" name="action" value="checkin"/>
                            <button type="submit">Check-In</button>
                        </form>
                    </c:if>
                    <c:if test="${res.status == 'CHECKED_IN'}">
                        <form method="post" action="${pageContext.request.contextPath}/staff/dashboard" style="display:inline;">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                            <input type="hidden" name="reservationId" value="${res.id}"/>
                            <input type="hidden" name="action" value="checkout"/>
                            <button type="submit">Check-Out</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
    </table>
</body>
</html>