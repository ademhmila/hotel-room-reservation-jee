<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Staff Dashboard — <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"/>
</head>
<body id="top" class="dash-body">
    <c:set var="activeNav" value="staff"/>
    <c:set var="footerLabel" value="Front Desk Operations"/>
    <%@ include file="fragments/dashboard-sidebar-open.jspf" %>
                <div>
                    <div class="sidebar-group-title">On This Page</div>
                    <ul class="sidebar-list">
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-filter"><span>Search &amp; Filter</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-bookings"><span>Reservations Queue</span><span class="sidebar-count">${reservations.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-desk-actions"><span>Walk-in &amp; Issues</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-rack"><span>Live Room Rack</span><span class="sidebar-count">${rooms.size()}</span></a></li>
                    </ul>
                </div>
    <%@ include file="fragments/dashboard-sidebar-close.jspf" %>
        <div class="page-header">
            <div>
                <h1>Front Desk &mdash; Staff Dashboard</h1>
                <p class="page-subtitle">Policy: Check-in <c:out value="${checkInTime}"/> &nbsp;|&nbsp; Check-out <c:out value="${checkOutTime}"/></p>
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

        <section id="sec-filter" class="card" style="margin-block-end: 1.5rem;" aria-labelledby="filter-heading">
            <h2 id="filter-heading" class="card-title">Filter Reservations</h2>
            <search>
                <form class="form-grid-inline" method="get" action="${pageContext.request.contextPath}/staff/dashboard">
                    <div class="field">
                        <label for="staff-q">Code / Guest / Room</label>
                        <input id="staff-q" type="text" name="q" value="<c:out value='${searchQuery}'/>" placeholder="Search code, name, or room..."/>
                    </div>
                    <div class="field">
                        <label for="staff-status">Status</label>
                        <select id="staff-status" name="status">
                            <option value="">All Statuses</option>
                            <c:forEach var="st" items="${statuses}">
                                <option value="${st}" ${selectedStatus == st.name() ? 'selected' : ''}><c:out value="${st}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <button class="btn btn-primary" type="submit">Apply Filter</button>
                </form>
            </search>
        </section>

        <section id="sec-bookings" class="card table-card">
            <div class="table-toolbar js-table-toolbar" data-table="staff-bookings-table">
                <div class="toolbar-search">
                    <input class="js-table-search" type="search" placeholder="Instant filter by code, guest, room..." aria-label="Instant filter bookings"/>
                </div>
                <span class="toolbar-count js-table-count">${reservations.size()} rows</span>
            </div>
            <div class="table-wrapper" tabindex="0" role="region" aria-labelledby="reservations-caption">
                <table id="staff-bookings-table" class="data-table table-staff js-sortable">
                    <caption id="reservations-caption">Guest reservations and front desk check-in/check-out queue</caption>
                    <thead>
                        <tr>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="staff-bookings-table" command="--sort" aria-description="Sortable"><span>Code</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="staff-bookings-table" command="--sort" aria-description="Sortable"><span>Guest</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="staff-bookings-table" command="--sort" aria-description="Sortable"><span>Room</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col">Room Status</th>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="staff-bookings-table" command="--sort" aria-description="Sortable"><span>Dates</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="number"><button type="button" class="sort-btn" commandfor="staff-bookings-table" command="--sort" aria-description="Sortable"><span>Total</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col">Booking Status</th>
                            <th scope="col">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="res" items="${reservations}">
                            <tr data-status="${res.status}">
                                <th scope="row" class="mono-code"><c:out value="${res.confirmationCode}"/></th>
                                <td><c:out value="${res.guest.fullName}"/></td>
                                <td>Room <c:out value="${res.room.roomNumber}"/></td>
                                <td><span class="badge badge-${res.room.housekeepingStatus}"><c:out value="${res.room.housekeepingStatus}"/></span></td>
                                <td data-value="${res.checkInDate}">${res.checkInDate} &rarr; ${res.checkOutDate}</td>
                                <td data-value="${res.totalPrice}">${res.totalPrice} <c:out value="${empty siteSettings.currency ? 'TND' : siteSettings.currency}"/></td>
                                <td>
                                    <div class="action-stack">
                                        <span class="badge badge-${res.status}"><c:out value="${res.status}"/></span>
                                        <span class="badge badge-${res.paymentStatus}"><c:out value="${res.paymentStatus}"/></span>
                                    </div>
                                </td>
                                <td>
                                    <div class="action-stack">
                                        <c:if test="${res.status == 'PENDING_PAYMENT'}">
                                            <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/staff/dashboard">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="reservationId" value="${res.id}"/>
                                                <input type="hidden" name="action" value="confirmBooking"/>
                                                <button class="btn btn-primary btn-sm" type="submit">Confirm</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${res.status == 'CONFIRMED'}">
                                            <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/staff/dashboard">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="reservationId" value="${res.id}"/>
                                                <input type="hidden" name="action" value="checkin"/>
                                                <button class="btn btn-primary btn-sm" type="submit">Check-In</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${res.status == 'CHECKED_IN'}">
                                            <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/staff/dashboard">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="reservationId" value="${res.id}"/>
                                                <input type="hidden" name="action" value="checkout"/>
                                                <button class="btn btn-gold btn-sm" type="submit">Check-Out</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${res.status == 'CONFIRMED' || res.status == 'PENDING_PAYMENT'}">
                                            <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/staff/dashboard">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="code" value="${res.confirmationCode}"/>
                                                <input type="hidden" name="action" value="cancelBooking"/>
                                                <button class="btn btn-danger btn-sm" type="submit" data-confirm="Cancel reservation ${res.confirmationCode} for ${res.guest.fullName}?">Cancel</button>
                                            </form>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty reservations}">
                            <tr class="empty-row"><td colspan="8" class="empty-state">No reservations match the current filter.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>

        <div id="sec-desk-actions" class="grid-admin" style="margin-block-start: 2rem;">
            <section class="card" aria-labelledby="walkin-heading">
                <h2 id="walkin-heading" class="card-title">Walk-In / Phone Booking</h2>
                <p class="card-subtitle">Create a confirmed reservation directly from the front desk.</p>
                <form class="form-stack" method="post" action="${pageContext.request.contextPath}/staff/dashboard">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                    <input type="hidden" name="action" value="walkinBook"/>
                    <div class="field">
                        <label for="wi-room">Room</label>
                        <select id="wi-room" name="roomId" required>
                            <c:forEach var="rm" items="${rooms}">
                                <option value="${rm.id}">Room <c:out value="${rm.roomNumber}"/> — <c:out value="${rm.roomType.name}"/> (<c:out value="${rm.housekeepingStatus}"/>)</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-grid-inline">
                        <div class="field">
                            <label for="wi-in">Check-in</label>
                            <input id="wi-in" type="date" name="checkIn" required/>
                        </div>
                        <div class="field">
                            <label for="wi-out">Check-out</label>
                            <input id="wi-out" type="date" name="checkOut" required/>
                        </div>
                        <div class="field">
                            <label for="wi-guests">Guests</label>
                            <input id="wi-guests" type="number" name="guests" min="1" value="1" required/>
                        </div>
                    </div>
                    <div class="field">
                        <label for="wi-name">Guest Full Name</label>
                        <input id="wi-name" type="text" name="guestName" required/>
                    </div>
                    <div class="form-grid-inline">
                        <div class="field">
                            <label for="wi-email">Email</label>
                            <input id="wi-email" type="email" name="guestEmail" required/>
                        </div>
                        <div class="field">
                            <label for="wi-phone">Phone</label>
                            <input id="wi-phone" type="text" name="guestPhone"/>
                        </div>
                    </div>
                    <button class="btn btn-primary btn-full" type="submit">Create Desk Booking</button>
                </form>
            </section>

            <section class="card" aria-labelledby="staff-issue-heading">
                <h2 id="staff-issue-heading" class="card-title">Report Room Defect / Maintenance</h2>
                <p class="card-subtitle">Escalate a guest-reported issue or flag a room out of service.</p>
                <form class="form-stack" method="post" action="${pageContext.request.contextPath}/staff/dashboard">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                    <input type="hidden" name="action" value="reportIssue"/>
                    <div class="field">
                        <label for="si-room">Room</label>
                        <select id="si-room" name="roomId" required>
                            <c:forEach var="rm" items="${rooms}">
                                <option value="${rm.id}">Room <c:out value="${rm.roomNumber}"/> (Floor ${rm.floor})</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-grid-inline">
                        <div class="field">
                            <label for="si-cat">Category</label>
                            <select id="si-cat" name="category" required>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat}"><c:out value="${cat}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="field">
                            <label for="si-prio">Priority</label>
                            <select id="si-prio" name="priority" required>
                                <c:forEach var="pr" items="${priorities}">
                                    <option value="${pr}"><c:out value="${pr}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    <div class="field">
                        <label for="si-title">Title</label>
                        <input id="si-title" type="text" name="title" placeholder="Issue summary" required/>
                    </div>
                    <div class="field">
                        <label for="si-desc">Description</label>
                        <textarea id="si-desc" name="description" required></textarea>
                    </div>
                    <label class="checkbox-row">
                        <input type="checkbox" name="markOutOfService" value="true"/>
                        <span>Mark room OUT_OF_SERVICE immediately</span>
                    </label>
                    <button class="btn btn-gold btn-full" type="submit">Log Issue</button>
                </form>
            </section>
        </div>

        <h2 id="sec-rack" class="section-heading">Live Room Rack (${rooms.size()})</h2>
        <c:set var="stReady" value="0"/>
        <c:set var="stCleaning" value="0"/>
        <c:set var="stDirty" value="0"/>
        <c:set var="stOos" value="0"/>
        <c:forEach var="rk" items="${rooms}">
            <c:if test="${rk.housekeepingStatus == 'READY'}"><c:set var="stReady" value="${stReady + 1}"/></c:if>
            <c:if test="${rk.housekeepingStatus == 'CLEANING'}"><c:set var="stCleaning" value="${stCleaning + 1}"/></c:if>
            <c:if test="${rk.housekeepingStatus == 'DIRTY'}"><c:set var="stDirty" value="${stDirty + 1}"/></c:if>
            <c:if test="${rk.housekeepingStatus == 'OUT_OF_SERVICE'}"><c:set var="stOos" value="${stOos + 1}"/></c:if>
        </c:forEach>
        <section class="card rack-summary-card">
            <div class="js-item-filter-bar" data-target="staff-rooms-rack" style="display:flex; flex-wrap:wrap; align-items:center; justify-content:space-between; gap:0.75rem;">
                <div class="filter-pills">
                    <button type="button" class="filter-pill is-active" data-filter-value="all">All (${rooms.size()})</button>
                    <button type="button" class="filter-pill" data-filter-value="ready">Ready (${stReady})</button>
                    <button type="button" class="filter-pill" data-filter-value="cleaning">Cleaning (${stCleaning})</button>
                    <button type="button" class="filter-pill" data-filter-value="dirty">Dirty (${stDirty})</button>
                    <button type="button" class="filter-pill" data-filter-value="out_of_service">Out of Service (${stOos})</button>
                </div>
                <span class="toolbar-count js-filter-count">${rooms.size()} of ${rooms.size()}</span>
            </div>
            <c:if test="${rooms.size() > 0}">
                <div class="distribution-bar" aria-label="Room readiness distribution">
                    <div class="dist-seg-ready" style="width: ${(stReady * 100) / rooms.size()}%"></div>
                    <div class="dist-seg-cleaning" style="width: ${(stCleaning * 100) / rooms.size()}%"></div>
                    <div class="dist-seg-dirty" style="width: ${(stDirty * 100) / rooms.size()}%"></div>
                    <div class="dist-seg-oos" style="width: ${(stOos * 100) / rooms.size()}%"></div>
                </div>
            </c:if>
        </section>
        <div id="staff-rooms-rack" class="rooms-grid">
            <c:forEach var="r" items="${rooms}">
                <div class="room-inventory-item" data-status="${r.housekeepingStatus}" data-filter-tags="${r.housekeepingStatus}">
                    <div>
                        <div class="room-inventory-title">Room <c:out value="${r.roomNumber}"/></div>
                        <div class="room-inventory-meta">Floor ${r.floor} &bull; <c:out value="${r.roomType.name}"/></div>
                    </div>
                    <span class="badge badge-${r.housekeepingStatus}"><c:out value="${r.housekeepingStatus}"/></span>
                </div>
            </c:forEach>
        </div>
    <%@ include file="fragments/dashboard-shell-end.jspf" %>
</body>
</html>
