<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Maintenance &amp; Reclamations — <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"/>
</head>
<body id="top" class="dash-body">
    <c:set var="activeNav" value="maintenance"/>
    <c:set var="footerLabel" value="Maintenance Engineering"/>
    <%@ include file="fragments/dashboard-sidebar-open.jspf" %>
                <div>
                    <div class="sidebar-group-title">On This Page</div>
                    <ul class="sidebar-list">
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-queue"><span>Tickets &amp; Reclamations</span><span class="sidebar-count">${reclamations.size()}</span></a></li>
                    </ul>
                </div>
    <%@ include file="fragments/dashboard-sidebar-close.jspf" %>
        <div class="page-header">
            <div>
                <h1>Maintenance &amp; Guest Reclamations Queue</h1>
                <p class="page-subtitle">Claim open room defects, resolve guest complaints, and restore rooms to service.</p>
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

        <section id="sec-queue" class="card table-card">
            <div class="table-toolbar js-table-toolbar" data-table="maint-reclamations-table">
                <div class="toolbar-search">
                    <input class="js-table-search" type="search" placeholder="Search room, issue, or reporter..." aria-label="Search reclamations"/>
                </div>
                <div class="filter-pills">
                    <button type="button" class="filter-pill is-active js-status-pill" data-filter-status="ALL">All</button>
                    <button type="button" class="filter-pill js-status-pill" data-filter-status="OPEN">Open</button>
                    <button type="button" class="filter-pill js-status-pill" data-filter-status="IN_PROGRESS">In Progress</button>
                    <button type="button" class="filter-pill js-status-pill" data-filter-status="RESOLVED">Resolved</button>
                </div>
                <span class="toolbar-count js-table-count">${reclamations.size()} tickets</span>
            </div>
            <div class="table-wrapper" tabindex="0" role="region" aria-label="Reclamations queue">
                <table id="maint-reclamations-table" class="data-table table-admin js-sortable">
                    <thead>
                        <tr>
                            <th scope="col" data-type="number"><button type="button" class="sort-btn" commandfor="maint-reclamations-table" command="--sort" aria-description="Sortable"><span>ID</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="maint-reclamations-table" command="--sort" aria-description="Sortable"><span>Room</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="maint-reclamations-table" command="--sort" aria-description="Sortable"><span>Category / Priority</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col">Issue</th>
                            <th scope="col">Reporter</th>
                            <th scope="col">Status</th>
                            <th scope="col">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="rec" items="${reclamations}">
                            <tr data-status="${rec.status}">
                                <th scope="row" data-value="${rec.id}">#${rec.id}</th>
                                <td>Room <c:out value="${rec.room.roomNumber}"/></td>
                                <td data-value="${rec.priority}">
                                    <div class="action-stack">
                                        <span><c:out value="${rec.category}"/></span>
                                        <span class="badge badge-${rec.priority}"><c:out value="${rec.priority}"/></span>
                                    </div>
                                </td>
                                <td>
                                    <strong><c:out value="${rec.title}"/></strong>
                                    <div class="room-card-desc"><c:out value="${rec.description}"/></div>
                                    <c:if test="${not empty rec.resolutionNotes}">
                                        <div class="room-card-desc"><em>Resolution: <c:out value="${rec.resolutionNotes}"/></em></div>
                                    </c:if>
                                </td>
                                <td>
                                    <c:out value="${rec.reporterName}"/>
                                    <c:if test="${not empty rec.reservation}">
                                        <div class="mono-code"><c:out value="${rec.reservation.confirmationCode}"/></div>
                                    </c:if>
                                </td>
                                <td>
                                    <span class="badge badge-${rec.status}"><c:out value="${rec.status}"/></span>
                                    <c:if test="${not empty rec.assignedTo}">
                                        <div class="room-card-desc"><c:out value="${rec.assignedTo.fullName}"/></div>
                                    </c:if>
                                </td>
                                <td>
                                    <div class="action-stack">
                                        <c:if test="${rec.status == 'OPEN'}">
                                            <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/maintenance/dashboard">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="action" value="claim"/>
                                                <input type="hidden" name="reclamationId" value="${rec.id}"/>
                                                <button class="btn btn-primary btn-sm" type="submit">Claim</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${rec.status != 'RESOLVED'}">
                                            <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/maintenance/dashboard">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="action" value="resolve"/>
                                                <input type="hidden" name="reclamationId" value="${rec.id}"/>
                                                <input type="hidden" name="restoreRoomReady" value="true"/>
                                                <input type="text" name="resolutionNotes" placeholder="Resolution notes" required style="padding:0.35rem; border:1px solid var(--border-strong); border-radius:4px;"/>
                                                <button class="btn btn-gold btn-sm" type="submit">Resolve</button>
                                            </form>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty reclamations}">
                            <tr class="empty-row"><td colspan="7" class="empty-state">No maintenance tickets or guest reclamations.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    <%@ include file="fragments/dashboard-shell-end.jspf" %>
</body>
</html>
