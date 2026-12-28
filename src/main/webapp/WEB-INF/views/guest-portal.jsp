<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>My Stays — <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"/>
</head>
<body id="top" class="dash-body">
    <c:set var="activeNav" value="guest"/>
    <c:set var="footerLabel" value="Guest Portal"/>
    <%@ include file="fragments/dashboard-sidebar-open.jspf" %>
                <div>
                    <div class="sidebar-group-title">On This Page</div>
                    <ul class="sidebar-list">
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-stays"><span>My Reservations</span><span class="sidebar-count">${reservations.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-reclamations"><span>My Reclamations</span><span class="sidebar-count">${reclamations.size()}</span></a></li>
                    </ul>
                </div>
    <%@ include file="fragments/dashboard-sidebar-close.jspf" %>
        <div class="page-header">
            <div>
                <h1>My Reservations &amp; Reclamations</h1>
                <p class="page-subtitle">Manage your upcoming holds, payments, room issues, and stay reviews.</p>
            </div>
            <a class="btn btn-gold" href="${pageContext.request.contextPath}/">Book Another Stay</a>
        </div>

        <c:if test="${not empty sessionScope.flashSuccess}">
            <div class="alert alert-success" role="status">
                <span class="alert-icon" aria-hidden="true">&#10003;</span>
                <span><c:out value="${sessionScope.flashSuccess}"/></span>
            </div>
            <c:remove var="flashSuccess" scope="session"/>
        </c:if>

        <h2 id="sec-stays" class="section-heading">My Reservations (${reservations.size()})</h2>
        <section class="card table-card">
            <div class="table-wrapper" tabindex="0" role="region" aria-label="Guest reservations">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Code</th><th>Room</th><th>Dates</th><th>Total</th><th>Status</th><th>Payment</th><th>Manage</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="res" items="${reservations}">
                            <tr>
                                <th scope="row" class="mono-code"><c:out value="${res.confirmationCode}"/></th>
                                <td>Room <c:out value="${res.room.roomNumber}"/> (<c:out value="${res.room.roomType.name}"/>)</td>
                                <td>${res.checkInDate} &rarr; ${res.checkOutDate}</td>
                                <td>${res.totalPrice} <c:out value="${empty siteSettings.currency ? 'TND' : siteSettings.currency}"/></td>
                                <td>
                                    <div class="action-stack">
                                        <span class="badge badge-${res.status}"><c:out value="${res.status}"/></span>
                                        <c:if test="${res.status == 'PENDING_PAYMENT' && not empty res.expiresAt}">
                                            <time class="hold-timer-pill js-countdown" datetime="${res.expiresAt}" data-expires="${res.expiresAt}">Hold active</time>
                                        </c:if>
                                    </div>
                                </td>
                                <td><span class="badge badge-${res.paymentStatus}"><c:out value="${res.paymentStatus}"/></span></td>
                                <td><a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/reservation?code=${res.confirmationCode}">Open</a></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty reservations}">
                            <tr><td colspan="7" class="empty-state">No bookings yet. Search available rooms to make your first reservation.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>

        <h2 id="sec-reclamations" class="section-heading">My Room Reclamations (${reclamations.size()})</h2>
        <section class="card">
            <c:choose>
                <c:when test="${not empty reclamations}">
                    <ul class="notif-list">
                        <c:forEach var="rec" items="${reclamations}">
                            <li class="notif-item">
                                <div class="action-stack" style="justify-content: space-between;">
                                    <strong>Room <c:out value="${rec.room.roomNumber}"/>: <c:out value="${rec.title}"/></strong>
                                    <span class="badge badge-${rec.status}"><c:out value="${rec.status}"/></span>
                                </div>
                                <div class="room-card-desc"><c:out value="${rec.description}"/></div>
                                <c:if test="${not empty rec.resolutionNotes}">
                                    <div class="room-card-desc"><strong>Resolution:</strong> <c:out value="${rec.resolutionNotes}"/></div>
                                </c:if>
                            </li>
                        </c:forEach>
                    </ul>
                </c:when>
                <c:otherwise>
                    <p class="page-subtitle">No reclamations submitted.</p>
                </c:otherwise>
            </c:choose>
        </section>
    <%@ include file="fragments/dashboard-shell-end.jspf" %>
</body>
</html>
