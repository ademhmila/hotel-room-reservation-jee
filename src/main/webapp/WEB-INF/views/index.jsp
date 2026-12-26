<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Hotel Room Reservation</title></head>
<body>
    <nav>
        <a href="${pageContext.request.contextPath}/">Search Rooms</a> |
        <a href="${pageContext.request.contextPath}/reservation">Manage Booking</a> |
        <a href="${pageContext.request.contextPath}/login">Staff Login</a>
    </nav>
    <hr/>

    <h1>Find &amp; Book Your Room</h1>
    <p><em>Standard Check-in: 14:00 | Standard Check-out: 11:00</em></p>

    <c:if test="${not empty sessionScope.flashError}">
        <p style="color:red;"><c:out value="${sessionScope.flashError}"/></p>
        <c:remove var="flashError" scope="session"/>
    </c:if>
    <c:if test="${not empty error}">
        <p style="color:red;"><c:out value="${error}"/></p>
    </c:if>

    <form method="get" action="${pageContext.request.contextPath}/search">
        <label>Check-in: <input type="date" name="from" value="${checkIn}" required/></label>
        <label>Check-out: <input type="date" name="to" value="${checkOut}" required/></label>
        <label>Guests: <input type="number" name="guests" min="1" value="${empty guests ? 1 : guests}" required/></label>
        <button type="submit">Check Availability</button>
    </form>

    <c:if test="${not empty availableRooms}">
        <h2>Available Rooms (${nights} night(s))</h2>
        <c:forEach var="room" items="${availableRooms}">
            <div style="border:1px solid #ccc; padding:10px; margin:10px 0;">
                <h3>Room <c:out value="${room.roomNumber}"/> — <c:out value="${room.roomType.name}"/></h3>
                <p><c:out value="${room.roomType.description}"/> | Capacity: ${room.roomType.capacity} | Rate: ${room.roomType.nightlyRate} / night</p>
                <p><strong>Total: ${room.roomType.nightlyRate * nights}</strong></p>
                <form method="post" action="${pageContext.request.contextPath}/book">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                    <input type="hidden" name="roomId" value="${room.id}"/>
                    <input type="hidden" name="checkIn" value="${checkIn}"/>
                    <input type="hidden" name="checkOut" value="${checkOut}"/>
                    <input type="hidden" name="guests" value="${guests}"/>
                    <input type="text" name="guestName" placeholder="Full Name" required/>
                    <input type="email" name="guestEmail" placeholder="Email" required/>
                    <input type="text" name="guestPhone" placeholder="Phone"/>
                    <button type="submit">Book Now</button>
                </form>
            </div>
        </c:forEach>
    </c:if>

    <h2>Our Room Types</h2>
    <ul>
        <c:forEach var="rt" items="${roomTypes}">
            <li><strong><c:out value="${rt.name}"/></strong> — Up to ${rt.capacity} guest(s) — ${rt.nightlyRate} / night</li>
        </c:forEach>
    </ul>
</body>
</html>
