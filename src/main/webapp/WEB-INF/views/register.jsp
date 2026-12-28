<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Guest Registration — <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></title>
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
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/register" aria-current="page">Guest Sign Up</a></li>
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/login">Login</a></li>
                </ul>
            </nav>
        </div>
    </header>

    <main class="page-main page-main--narrow">
        <section class="card card--elevated" aria-labelledby="register-heading">
            <h1 id="register-heading" class="card-title">Create Guest Account</h1>
            <p class="card-subtitle">Track reservations, complete online payments, submit room reclamations, and leave reviews.</p>

            <c:if test="${not empty error}">
                <div class="alert alert-error" role="alert">
                    <span class="alert-icon" aria-hidden="true">!</span>
                    <span><c:out value="${error}"/></span>
                </div>
            </c:if>

            <form class="form-stack" method="post" action="${pageContext.request.contextPath}/register">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                <div class="field">
                    <label for="reg-fullname">Full Name</label>
                    <input id="reg-fullname" type="text" name="fullName" autocomplete="name" required/>
                </div>
                <div class="field">
                    <label for="reg-email">Email</label>
                    <input id="reg-email" type="email" name="email" autocomplete="email" required/>
                </div>
                <div class="field">
                    <label for="reg-phone">Phone</label>
                    <input id="reg-phone" type="text" name="phone" autocomplete="tel"/>
                </div>
                <div class="field">
                    <label for="reg-username">Username</label>
                    <input id="reg-username" type="text" name="username" autocomplete="username" autocorrect="off" autocapitalize="none" required/>
                </div>
                <div class="field">
                    <label for="reg-password">Password (min 6 characters)</label>
                    <input id="reg-password" type="password" name="password" autocomplete="new-password" minlength="6" required/>
                </div>
                <button class="btn btn-gold btn-full" type="submit">Create Account</button>
            </form>
        </section>
    </main>

    <footer class="site-footer">
        <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/> &mdash; Guest Portal
    </footer>
</body>
</html>
