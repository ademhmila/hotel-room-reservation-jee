<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Error — <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"/>
</head>
<body>
    <header class="site-header">
        <div class="header-inner">
            <a class="site-brand" href="${pageContext.request.contextPath}/">
                <span class="brand-mark" aria-hidden="true">GH</span>
                <span><c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></span>
            </a>
            <nav class="site-nav" aria-label="Primary">
                <ul>
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/">Search Rooms</a></li>
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/reservation">Manage Booking</a></li>
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/login">Login</a></li>
                </ul>
            </nav>
        </div>
    </header>

    <main class="page-main page-main--narrow">
        <section class="card card--elevated" role="alert">
            <span class="error-code">HTTP <c:out value="${requestScope['jakarta.servlet.error.status_code']}" default="Error"/></span>
            <h1 class="card-title">Something went wrong</h1>
            <p class="card-subtitle">
                <c:out value="${requestScope['jakarta.servlet.error.message']}" default="An unexpected error occurred."/>
            </p>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/">Return to Home</a>
        </section>
    </main>

    <footer class="site-footer">
        <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/> &mdash; Guest Reservations &amp; Hospitality Operations
    </footer>
</body>
</html>
