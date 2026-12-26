<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><title>Error</title></head>
<body>
    <h1>Something went wrong (HTTP ${requestScope['jakarta.servlet.error.status_code']})</h1>
    <p><c:out value="${requestScope['jakarta.servlet.error.message']}" default="An unexpected error occurred."/></p>
    <p><a href="${pageContext.request.contextPath}/">Return to Home</a></p>
</body>
</html>