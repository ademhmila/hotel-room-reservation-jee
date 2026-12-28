<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Manager Dashboard — <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"/>
</head>
<body id="top" class="dash-body">
    <c:set var="activeNav" value="manager"/>
    <c:set var="footerLabel" value="Operations & Revenue"/>
    <%@ include file="fragments/dashboard-sidebar-open.jspf" %>
                <div>
                    <div class="sidebar-group-title">On This Page</div>
                    <ul class="sidebar-list">
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-kpis"><span>KPI Overview</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-seasons"><span>Seasonal Pricing</span><span class="sidebar-count">${seasonalRates.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-reviews"><span>Guest Reviews</span><span class="sidebar-count">${reviews.size()}</span></a></li>
                    </ul>
                </div>
    <%@ include file="fragments/dashboard-sidebar-close.jspf" %>
        <div class="page-header">
            <div>
                <h1>Operations &amp; Revenue Manager</h1>
                <p class="page-subtitle">Oversee occupancy, seasonal pricing rules, room readiness, and guest reviews.</p>
            </div>
        </div>

        <c:if test="${not empty sessionScope.flashSuccess}">
            <div class="alert alert-success" role="status">
                <span class="alert-icon" aria-hidden="true">&#10003;</span>
                <span><c:out value="${sessionScope.flashSuccess}"/></span>
            </div>
            <c:remove var="flashSuccess" scope="session"/>
        </c:if>
        <c:if test="${not empty sessionScope.flashError}">
            <div class="alert alert-error" role="alert">
                <span class="alert-icon" aria-hidden="true">!</span>
                <span><c:out value="${sessionScope.flashError}"/></span>
            </div>
            <c:remove var="flashError" scope="session"/>
        </c:if>

        <div id="sec-kpis" class="kpi-grid">
            <div class="kpi-card">
                <div class="kpi-label">Paid Revenue</div>
                <div class="kpi-value">${paidRevenue} <c:out value="${empty siteSettings.currency ? 'TND' : siteSettings.currency}"/></div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Confirmed Stays</div>
                <div class="kpi-value">${confirmedCount}</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Checked In</div>
                <div class="kpi-value">${checkedInCount}</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Pending Holds</div>
                <div class="kpi-value">${pendingPaymentCount}</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Open Reclamations</div>
                <div class="kpi-value">${openReclamationsCount}</div>
            </div>
        </div>

        <div id="sec-seasons" class="grid-admin">
            <section class="card" aria-labelledby="mgr-season-heading">
                <h2 id="mgr-season-heading" class="card-title">Seasonal Pricing Rule</h2>
                <form class="form-stack" method="post" action="${pageContext.request.contextPath}/manager/dashboard">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                    <input type="hidden" name="action" value="createSeasonalRate"/>
                    <div class="field">
                        <label for="ms-rt">Room Type</label>
                        <select id="ms-rt" name="roomTypeId" required>
                            <c:forEach var="rt" items="${roomTypes}">
                                <option value="${rt.id}"><c:out value="${rt.name}"/> (Base ${rt.nightlyRate})</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="ms-name">Season Name</label>
                        <input id="ms-name" type="text" name="seasonName" placeholder="e.g. Winter Holiday" required/>
                    </div>
                    <div class="form-grid-inline">
                        <div class="field">
                            <label for="ms-start">Start Date</label>
                            <input id="ms-start" type="date" name="startDate" required/>
                        </div>
                        <div class="field">
                            <label for="ms-end">End Date</label>
                            <input id="ms-end" type="date" name="endDate" required/>
                        </div>
                    </div>
                    <div class="field">
                        <label for="ms-rate">Seasonal Nightly Rate</label>
                        <input id="ms-rate" type="number" step="0.01" name="nightlyRate" required/>
                    </div>
                    <button class="btn btn-gold btn-full" type="submit">Add Seasonal Rate</button>
                </form>
            </section>

            <section class="card" aria-labelledby="mgr-rates-list">
                <h2 id="mgr-rates-list" class="card-title">Active Seasonal Rates (${seasonalRates.size()})</h2>
                <ul class="notif-list">
                    <c:forEach var="sr" items="${seasonalRates}">
                        <li class="notif-item">
                            <div class="action-stack" style="justify-content: space-between;">
                                <strong><c:out value="${sr.seasonName}"/> &mdash; <c:out value="${sr.roomType.name}"/></strong>
                                <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/manager/dashboard">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                    <input type="hidden" name="action" value="deleteSeasonalRate"/>
                                    <input type="hidden" name="rateId" value="${sr.id}"/>
                                    <button class="btn btn-danger btn-sm" type="submit" data-confirm="Remove seasonal pricing rule ${sr.seasonName}?">Remove</button>
                                </form>
                            </div>
                            <div class="room-card-desc">${sr.startDate} &rarr; ${sr.endDate} &bull; Rate: ${sr.nightlyRate} <c:out value="${empty siteSettings.currency ? 'TND' : siteSettings.currency}"/> / night</div>
                        </li>
                    </c:forEach>
                </ul>
            </section>
        </div>

        <h2 id="sec-reviews" class="section-heading">Guest Reviews Moderation (${reviews.size()})</h2>
        <section class="card table-card">
            <div class="table-wrapper" tabindex="0" role="region" aria-label="Guest reviews moderation">
                <table id="mgr-reviews-table" class="data-table table-admin js-sortable">
                    <thead>
                        <tr>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="mgr-reviews-table" command="--sort" aria-description="Sortable"><span>Guest</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="mgr-reviews-table" command="--sort" aria-description="Sortable"><span>Room Type</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="number"><button type="button" class="sort-btn" commandfor="mgr-reviews-table" command="--sort" aria-description="Sortable"><span>Rating</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col">Comment</th>
                            <th scope="col">Approved</th>
                            <th scope="col">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="rv" items="${reviews}">
                            <tr>
                                <td><c:out value="${rv.reservation.guest.fullName}"/></td>
                                <td><c:out value="${rv.reservation.room.roomType.name}"/></td>
                                <td class="stars" data-value="${rv.rating}">${rv.rating} / 5</td>
                                <td><c:out value="${rv.comment}"/></td>
                                <td><span class="badge ${rv.approved ? 'badge-READY' : 'badge-DIRTY'}">${rv.approved ? 'VISIBLE' : 'HIDDEN'}</span></td>
                                <td>
                                    <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/manager/dashboard">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                        <input type="hidden" name="action" value="toggleReview"/>
                                        <input type="hidden" name="reviewId" value="${rv.id}"/>
                                        <button class="btn btn-primary btn-sm" type="submit">${rv.approved ? 'Hide' : 'Approve'}</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>
    <%@ include file="fragments/dashboard-shell-end.jspf" %>
</body>
</html>
