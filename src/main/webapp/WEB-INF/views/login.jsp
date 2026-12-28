<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Login — <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></title>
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
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/register">Guest Sign Up</a></li>
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/login" aria-current="page">Login</a></li>
                </ul>
            </nav>
        </div>
    </header>

    <main class="page-main page-main--narrow">
        <section class="card card--elevated" aria-labelledby="login-heading">
            <h1 id="login-heading" class="card-title">Portal Sign In</h1>
            <p class="card-subtitle">Sign in as Guest, Front Desk, Housekeeping, Maintenance, Manager, or Admin.</p>

            <c:if test="${not empty error}">
                <div class="alert alert-error" role="alert">
                    <span class="alert-icon" aria-hidden="true">!</span>
                    <span><c:out value="${error}"/></span>
                </div>
            </c:if>

            <form class="form-stack" method="post" action="${pageContext.request.contextPath}/login" aria-labelledby="login-heading">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                <div class="field">
                    <label for="login-username">Username</label>
                    <input id="login-username" type="text" name="username" autocomplete="username" autocorrect="off" autocapitalize="none" spellcheck="false" required/>
                </div>
                <div class="field">
                    <label for="login-password">Password</label>
                    <input id="login-password" type="password" name="password" autocomplete="current-password" required/>
                </div>
                <button class="btn btn-primary btn-full" type="submit">Login</button>
            </form>

            <p class="room-card-desc" style="margin-block-start: 1rem;">
                New guest? <a href="${pageContext.request.contextPath}/register">Create a guest account</a>
            </p>
        </section>
    </main>

    <footer class="site-footer">
        <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/> &mdash; Access Portal
    </footer>
</body>
</html>
