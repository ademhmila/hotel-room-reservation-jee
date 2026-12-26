<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Staff Login — Hotel Reservation</title></head>
<body>
    <h1>Staff &amp; Housekeeping Login</h1>
    <c:if test="${not empty error}">
        <p style="color:red;"><c:out value="${error}"/></p>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
        <label>Username: <input type="text" name="username" required/></label><br/><br/>
        <label>Password: <input type="password" name="password" required/></label><br/><br/>
        <button type="submit">Login</button>
    </form>
    <p><a href="${pageContext.request.contextPath}/">Back to Guest Search</a></p>
</body>
</html>