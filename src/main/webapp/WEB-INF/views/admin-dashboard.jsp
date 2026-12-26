<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Admin Dashboard</title></head>
<body>
    <h1>Admin Dashboard</h1>
    <p>
        <a href="${pageContext.request.contextPath}/staff/dashboard">Staff View</a> |
        <a href="${pageContext.request.contextPath}/housekeeping/dashboard">Housekeeping View</a>
    </p>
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

    <h2>Add Room Type</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/dashboard">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
        <input type="hidden" name="action" value="createRoomType"/>
        <input type="text" name="name" placeholder="Name" required/>
        <input type="text" name="description" placeholder="Description"/>
        <input type="number" name="capacity" min="1" placeholder="Capacity" required/>
        <input type="number" step="0.01" name="nightlyRate" placeholder="Nightly Rate" required/>
        <button type="submit">Add Type</button>
    </form>

    <h2>Add Room</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/dashboard">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
        <input type="hidden" name="action" value="createRoom"/>
        <input type="text" name="roomNumber" placeholder="Room Number (e.g. 302)" required/>
        <input type="number" name="floor" placeholder="Floor" required/>
        <select name="roomTypeId" required>
            <c:forEach var="rt" items="${roomTypes}">
                <option value="${rt.id}"><c:out value="${rt.name}"/></option>
            </c:forEach>
        </select>
        <button type="submit">Add Room</button>
    </form>

    <h2>Add Staff / Housekeeping User</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/dashboard">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
        <input type="hidden" name="action" value="createUser"/>
        <input type="text" name="username" placeholder="Username" required/>
        <input type="password" name="password" placeholder="Password (min 6)" required/>
        <input type="text" name="fullName" placeholder="Full Name" required/>
        <select name="role" required>
            <c:forEach var="r" items="${roles}">
                <option value="${r}">${r}</option>
            </c:forEach>
        </select>
        <button type="submit">Create User</button>
    </form>

    <h2>Rooms (${rooms.size()})</h2>
    <ul>
        <c:forEach var="r" items="${rooms}">
            <li>Room <c:out value="${r.roomNumber}"/> (Floor ${r.floor}) — <c:out value="${r.roomType.name}"/> — <strong>${r.housekeepingStatus}</strong></li>
        </c:forEach>
    </ul>
</body>
</html>
