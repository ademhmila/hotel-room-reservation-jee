<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Manage Reservation</title></head>
<body>
    <a href="${pageContext.request.contextPath}/">Back to Home</a>
    <h1>Look Up / Cancel Reservation</h1>

    <c:if test="${not empty sessionScope.flashSuccess}">
        <p style="color:green;"><c:out value="${sessionScope.flashSuccess}"/></p>
        <c:remove var="flashSuccess" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <p style="color:red;"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>
    <c:if test="${not empty error}">
        <p style="color:red;"><c:out value="${error}"/></p>
    </c:if>

    <form method="get" action="${pageContext.request.contextPath}/reservation">
        <label>Confirmation Code: <input type="text" name="code" value="${param.code}" required/></label>
        <button type="submit">Search</button>
    </form>

    <c:if test="${not empty reservation}">
        <hr/>
        <h2>Booking <c:out value="${reservation.confirmationCode}"/></h2>
        <p><strong>Status:</strong> <c:out value="${reservation.status}"/></p>
        <p><strong>Guest:</strong> <c:out value="${reservation.guest.fullName}"/> (<c:out value="${reservation.guest.email}"/>)</p>
        <p><strong>Room:</strong> <c:out value="${reservation.room.roomNumber}"/> — <c:out value="${reservation.room.roomType.name}"/></p>
        <p><strong>Dates:</strong> ${reservation.checkInDate} to ${reservation.checkOutDate}</p>
        <p><strong>Total Price:</strong> ${reservation.totalPrice}</p>

        <c:if test="${reservation.status == 'CONFIRMED'}">
            <form method="post" action="${pageContext.request.contextPath}/reservation">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                <input type="hidden" name="code" value="${reservation.confirmationCode}"/>
                <button type="submit">Cancel Reservation</button>
            </form>
        </c:if>
    </c:if>
</body>
</html>
