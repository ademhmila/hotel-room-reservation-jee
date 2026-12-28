<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Admin Control Panel — <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"/>
</head>
<body id="top" class="dash-body">
    <c:set var="activeNav" value="admin"/>
    <c:set var="footerLabel" value="Property Administration"/>
    <%@ include file="fragments/dashboard-sidebar-open.jspf" %>
                <div>
                    <div class="sidebar-group-title">On This Page</div>
                    <ul class="sidebar-list">
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-settings"><span>Site Settings</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-rooms"><span>Rooms &amp; Inventory</span><span class="sidebar-count">${rooms.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-seasons"><span>Seasonal Pricing</span><span class="sidebar-count">${seasonalRates.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-users"><span>Users &amp; Roles</span><span class="sidebar-count">${users.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-bookings"><span>Bookings</span><span class="sidebar-count">${reservations.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-reclamations"><span>Reclamations</span><span class="sidebar-count">${reclamations.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-reviews"><span>Reviews</span><span class="sidebar-count">${reviews.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-audit"><span>Audit Log</span></a></li>
                    </ul>
                </div>
    <%@ include file="fragments/dashboard-sidebar-close.jspf" %>
        <div class="page-header">
            <div>
                <h1>Admin Control Panel</h1>
                <p class="page-subtitle">Full site configuration, user access control, room inventory, seasonal pricing, reclamations, and audit trail.</p>
            </div>
            <div class="action-stack">
                <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/admin/export">Export Bookings CSV</a>
                <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                    <input type="hidden" name="action" value="purgeExpired"/>
                    <button class="btn btn-gold btn-sm" type="submit" data-confirm="Expire all unpaid reservations whose hold TTL has passed?">Purge Expired Holds</button>
                </form>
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

        <div class="kpi-grid">
            <div class="kpi-card">
                <div class="kpi-label">Paid Revenue</div>
                <div class="kpi-value">${paidRevenue} <c:out value="${empty siteSettings.currency ? 'TND' : siteSettings.currency}"/></div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Confirmed</div>
                <div class="kpi-value">${confirmedCount}</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">In-House</div>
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

        <section id="sec-settings" class="card" style="margin-block-end: 2rem;" aria-labelledby="settings-heading">
            <h2 id="settings-heading" class="card-title">Global Hotel &amp; Website Settings</h2>
            <p class="card-subtitle">Control branding, homepage About Us content, hold expiration TTL, and booking availability.</p>
            <form class="form-stack" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                <input type="hidden" name="action" value="updateSettings"/>
                <div class="form-grid-inline">
                    <div class="field">
                        <label for="st-name">Hotel Name</label>
                        <input id="st-name" type="text" name="hotelName" value="<c:out value='${siteSettings.hotelName}'/>" required/>
                    </div>
                    <div class="field">
                        <label for="st-tag">Tagline</label>
                        <input id="st-tag" type="text" name="tagline" value="<c:out value='${siteSettings.tagline}'/>"/>
                    </div>
                    <div class="field">
                        <label for="st-curr">Currency</label>
                        <input id="st-curr" type="text" name="currency" value="<c:out value='${siteSettings.currency}'/>" required/>
                    </div>
                </div>
                <div class="form-grid-inline">
                    <div class="field">
                        <label for="st-phone">Phone</label>
                        <input id="st-phone" type="text" name="phone" value="<c:out value='${siteSettings.phone}'/>"/>
                    </div>
                    <div class="field">
                        <label for="st-email">Concierge Email</label>
                        <input id="st-email" type="email" name="email" value="<c:out value='${siteSettings.email}'/>"/>
                    </div>
                    <div class="field">
                        <label for="st-addr">Address</label>
                        <input id="st-addr" type="text" name="address" value="<c:out value='${siteSettings.address}'/>"/>
                    </div>
                </div>
                <div class="form-grid-inline">
                    <div class="field">
                        <label for="st-ci">Check-in Time</label>
                        <input id="st-ci" type="text" name="checkInTime" value="<c:out value='${siteSettings.checkInTime}'/>"/>
                    </div>
                    <div class="field">
                        <label for="st-co">Check-out Time</label>
                        <input id="st-co" type="text" name="checkOutTime" value="<c:out value='${siteSettings.checkOutTime}'/>"/>
                    </div>
                    <div class="field">
                        <label for="st-hold">Unpaid Hold TTL (min)</label>
                        <input id="st-hold" type="number" name="holdMinutes" min="1" max="1440" value="${siteSettings.holdMinutes}" required/>
                    </div>
                    <div class="field">
                        <label for="st-cancel">Cancel Deadline (hrs)</label>
                        <input id="st-cancel" type="number" name="cancellationDeadlineHours" min="0" max="720" value="${siteSettings.cancellationDeadlineHours}" required/>
                    </div>
                </div>
                <div class="field">
                    <label for="st-about">About Us Description (Homepage)</label>
                    <textarea id="st-about" name="aboutText"><c:out value="${siteSettings.aboutText}"/></textarea>
                </div>
                <div class="field">
                    <label for="st-amenities">Amenities (comma-separated)</label>
                    <input id="st-amenities" type="text" name="amenitiesSummary" value="<c:out value='${siteSettings.amenitiesSummary}'/>"/>
                </div>
                <label class="checkbox-row">
                    <input type="checkbox" name="bookingEnabled" value="true" ${siteSettings.bookingEnabled ? 'checked' : ''}/>
                    <span>Allow public online bookings</span>
                </label>
                <div>
                    <button class="btn btn-primary" type="submit">Save Global Settings</button>
                </div>
            </form>
        </section>

        <div id="sec-rooms" class="grid-admin">
            <section class="card" aria-labelledby="add-room-type-heading">
                <h2 id="add-room-type-heading" class="card-title">Add Room Type</h2>
                <p class="card-subtitle">Define a new room tier, nightly rate, amenities, and photo.</p>
                <form class="form-stack" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                    <input type="hidden" name="action" value="createRoomType"/>
                    <div class="field">
                        <label for="rt-name">Name</label>
                        <input id="rt-name" type="text" name="name" placeholder="Name" required/>
                    </div>
                    <div class="field">
                        <label for="rt-desc">Description</label>
                        <input id="rt-desc" type="text" name="description" placeholder="Description"/>
                    </div>
                    <div class="form-grid-inline">
                        <div class="field">
                            <label for="rt-capacity">Capacity</label>
                            <input id="rt-capacity" type="number" name="capacity" min="1" placeholder="Capacity" required/>
                        </div>
                        <div class="field">
                            <label for="rt-rate">Nightly Rate</label>
                            <input id="rt-rate" type="number" step="0.01" name="nightlyRate" placeholder="Nightly Rate" required/>
                        </div>
                    </div>
                    <div class="field">
                        <label for="rt-img">Photo Path</label>
                        <input id="rt-img" type="text" name="imageUrl" value="/assets/images/room-double.jpg"/>
                    </div>
                    <div class="field">
                        <label for="rt-amen">Amenities</label>
                        <input id="rt-amen" type="text" name="amenities" placeholder="Wi-Fi, Balcony, Breakfast"/>
                    </div>
                    <button class="btn btn-primary btn-full" type="submit">Add Type</button>
                </form>
            </section>

            <section class="card" aria-labelledby="add-room-heading">
                <h2 id="add-room-heading" class="card-title">Add Room</h2>
                <p class="card-subtitle">Assign room number, floor, category, and optional custom photo.</p>
                <form class="form-stack" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                    <input type="hidden" name="action" value="createRoom"/>
                    <div class="field">
                        <label for="room-number">Room Number</label>
                        <input id="room-number" type="text" name="roomNumber" placeholder="Room Number (e.g. 302)" required/>
                    </div>
                    <div class="field">
                        <label for="room-floor">Floor</label>
                        <input id="room-floor" type="number" name="floor" placeholder="Floor" required/>
                    </div>
                    <div class="field">
                        <label for="room-type-id">Room Type</label>
                        <select id="room-type-id" name="roomTypeId" required>
                            <c:forEach var="rt" items="${roomTypes}">
                                <option value="${rt.id}"><c:out value="${rt.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="room-img">Custom Photo Path (optional)</label>
                        <input id="room-img" type="text" name="imageUrl" placeholder="/assets/images/room-suite.jpg"/>
                    </div>
                    <button class="btn btn-primary btn-full" type="submit">Add Room</button>
                </form>
            </section>

            <section id="sec-seasons" class="card" aria-labelledby="add-season-heading">
                <h2 id="add-season-heading" class="card-title">Add Seasonal Pricing</h2>
                <p class="card-subtitle">Override nightly rates during peak holiday or summer dates.</p>
                <form class="form-stack" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                    <input type="hidden" name="action" value="createSeasonalRate"/>
                    <div class="field">
                        <label for="sr-rt">Room Type</label>
                        <select id="sr-rt" name="roomTypeId" required>
                            <c:forEach var="rt" items="${roomTypes}">
                                <option value="${rt.id}"><c:out value="${rt.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label for="sr-name">Season Name</label>
                        <input id="sr-name" type="text" name="seasonName" placeholder="Summer Peak" required/>
                    </div>
                    <div class="form-grid-inline">
                        <div class="field">
                            <label for="sr-start">Start</label>
                            <input id="sr-start" type="date" name="startDate" required/>
                        </div>
                        <div class="field">
                            <label for="sr-end">End</label>
                            <input id="sr-end" type="date" name="endDate" required/>
                        </div>
                    </div>
                    <div class="field">
                        <label for="sr-rate">Nightly Rate</label>
                        <input id="sr-rate" type="number" step="0.01" name="nightlyRate" required/>
                    </div>
                    <button class="btn btn-gold btn-full" type="submit">Add Seasonal Rate</button>
                </form>
            </section>
        </div>

        <h2 class="section-heading">Rooms Inventory &amp; Quick Status Override (${rooms.size()})</h2>
        <c:set var="admReady" value="0"/>
        <c:set var="admCleaning" value="0"/>
        <c:set var="admDirty" value="0"/>
        <c:set var="admOos" value="0"/>
        <c:forEach var="rmCountItem" items="${rooms}">
            <c:if test="${rmCountItem.housekeepingStatus == 'READY'}"><c:set var="admReady" value="${admReady + 1}"/></c:if>
            <c:if test="${rmCountItem.housekeepingStatus == 'CLEANING'}"><c:set var="admCleaning" value="${admCleaning + 1}"/></c:if>
            <c:if test="${rmCountItem.housekeepingStatus == 'DIRTY'}"><c:set var="admDirty" value="${admDirty + 1}"/></c:if>
            <c:if test="${rmCountItem.housekeepingStatus == 'OUT_OF_SERVICE'}"><c:set var="admOos" value="${admOos + 1}"/></c:if>
        </c:forEach>
        <section class="card rack-summary-card">
            <div class="js-item-filter-bar" data-target="admin-rooms-rack" style="display:flex; flex-wrap:wrap; align-items:center; justify-content:space-between; gap:0.75rem;">
                <div class="filter-pills">
                    <button type="button" class="filter-pill is-active" data-filter-value="all">All (${rooms.size()})</button>
                    <button type="button" class="filter-pill" data-filter-value="ready">Ready (${admReady})</button>
                    <button type="button" class="filter-pill" data-filter-value="cleaning">Cleaning (${admCleaning})</button>
                    <button type="button" class="filter-pill" data-filter-value="dirty">Dirty (${admDirty})</button>
                    <button type="button" class="filter-pill" data-filter-value="out_of_service">Out of Service (${admOos})</button>
                </div>
                <span class="toolbar-count js-filter-count">${rooms.size()} of ${rooms.size()}</span>
            </div>
            <c:if test="${rooms.size() > 0}">
                <div class="distribution-bar" aria-label="Room housekeeping breakdown">
                    <div class="dist-seg-ready" style="width: ${(admReady * 100) / rooms.size()}%"></div>
                    <div class="dist-seg-cleaning" style="width: ${(admCleaning * 100) / rooms.size()}%"></div>
                    <div class="dist-seg-dirty" style="width: ${(admDirty * 100) / rooms.size()}%"></div>
                    <div class="dist-seg-oos" style="width: ${(admOos * 100) / rooms.size()}%"></div>
                </div>
            </c:if>
        </section>
        <div id="admin-rooms-rack" class="rooms-grid" style="margin-block-end: 2rem;">
            <c:forEach var="r" items="${rooms}">
                <div class="card room-inventory-item" data-status="${r.housekeepingStatus}" data-filter-tags="${r.housekeepingStatus}" style="display:block;">
                    <div class="room-card-header" style="padding-block-end: 0.5rem;">
                        <div>
                            <div class="room-inventory-title">Room <c:out value="${r.roomNumber}"/></div>
                            <div class="room-inventory-meta">Floor ${r.floor} &bull; <c:out value="${r.roomType.name}"/></div>
                        </div>
                        <span class="badge badge-${r.housekeepingStatus}"><c:out value="${r.housekeepingStatus}"/></span>
                    </div>
                    <form class="action-stack" style="margin-block-start: 0.75rem;" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                        <input type="hidden" name="action" value="updateRoomStatus"/>
                        <input type="hidden" name="roomId" value="${r.id}"/>
                        <select name="status" style="padding:0.375rem; border:1px solid var(--border-strong); border-radius:4px;">
                            <c:forEach var="hs" items="${housekeepingStatuses}">
                                <option value="${hs}" ${r.housekeepingStatus == hs ? 'selected' : ''}><c:out value="${hs}"/></option>
                            </c:forEach>
                        </select>
                        <button class="btn btn-primary btn-sm" type="submit">Set</button>
                    </form>
                </div>
            </c:forEach>
        </div>

        <h2 id="sec-users" class="section-heading">User Accounts &amp; Roles (${users.size()})</h2>
        <div class="grid-admin">
            <section class="card" aria-labelledby="add-user-heading">
                <h2 id="add-user-heading" class="card-title">Create User Account</h2>
                <form class="form-stack" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                    <input type="hidden" name="action" value="createUser"/>
                    <div class="field">
                        <label for="user-username">Username</label>
                        <input id="user-username" type="text" name="username" placeholder="Username" autocomplete="off" required/>
                    </div>
                    <div class="field">
                        <label for="user-password">Password</label>
                        <input id="user-password" type="password" name="password" placeholder="Password (min 6)" autocomplete="new-password" required/>
                    </div>
                    <div class="field">
                        <label for="user-fullname">Full Name</label>
                        <input id="user-fullname" type="text" name="fullName" placeholder="Full Name" required/>
                    </div>
                    <div class="field">
                        <label for="user-role">Role</label>
                        <select id="user-role" name="role" required>
                            <c:forEach var="r" items="${roles}">
                                <option value="${r}"><c:out value="${r}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <button class="btn btn-gold btn-full" type="submit">Create User</button>
                </form>
            </section>

            <section class="card table-card" style="grid-column: span 2;">
                <div class="table-toolbar js-table-toolbar" data-table="admin-users-table">
                    <div class="toolbar-search">
                        <input class="js-table-search" type="search" placeholder="Filter users by username, name, or role..." aria-label="Filter users"/>
                    </div>
                    <span class="toolbar-count js-table-count">${users.size()} users</span>
                </div>
                <div class="table-wrapper" tabindex="0" role="region" aria-label="User management table">
                    <table id="admin-users-table" class="data-table table-admin js-sortable">
                        <thead>
                            <tr>
                                <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="admin-users-table" command="--sort" aria-description="Sortable"><span>Username</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                                <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="admin-users-table" command="--sort" aria-description="Sortable"><span>Full Name</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                                <th scope="col">Role</th>
                                <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="admin-users-table" command="--sort" aria-description="Sortable"><span>Status</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                                <th scope="col">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="u" items="${users}">
                                <tr data-status="${u.active ? 'ACTIVE' : 'DISABLED'}">
                                    <th scope="row"><c:out value="${u.username}"/></th>
                                    <td><c:out value="${u.fullName}"/></td>
                                    <td>
                                        <form class="action-stack" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                            <input type="hidden" name="action" value="changeUserRole"/>
                                            <input type="hidden" name="userId" value="${u.id}"/>
                                            <select name="role" style="padding:0.25rem; border:1px solid var(--border-strong); border-radius:4px;">
                                                <c:forEach var="r" items="${roles}">
                                                    <option value="${r}" ${u.role == r ? 'selected' : ''}><c:out value="${r}"/></option>
                                                </c:forEach>
                                            </select>
                                            <button class="btn btn-primary btn-sm" type="submit">Role</button>
                                        </form>
                                    </td>
                                    <td>
                                        <span class="badge ${u.active ? 'badge-READY' : 'badge-DIRTY'}">${u.active ? 'ACTIVE' : 'DISABLED'}</span>
                                    </td>
                                    <td>
                                        <div class="action-stack">
                                            <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="action" value="toggleUser"/>
                                                <input type="hidden" name="userId" value="${u.id}"/>
                                                <button class="btn btn-sm ${u.active ? 'btn-danger' : 'btn-gold'}" type="submit"
                                                        data-confirm="${u.active ? 'Disable' : 'Enable'} user account ${u.username}?">${u.active ? 'Disable' : 'Enable'}</button>
                                            </form>
                                            <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="action" value="resetPassword"/>
                                                <input type="hidden" name="userId" value="${u.id}"/>
                                                <input type="password" name="newPassword" placeholder="New pass" minlength="6" required style="width:6.5rem; padding:0.25rem; border:1px solid var(--border-strong); border-radius:4px;"/>
                                                <button class="btn btn-primary btn-sm" type="submit">Reset</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </section>
        </div>

        <h2 id="sec-bookings" class="section-heading">All Reservations (${reservations.size()})</h2>
        <section class="card table-card">
            <div class="table-toolbar js-table-toolbar" data-table="admin-bookings-table">
                <div class="toolbar-search">
                    <input class="js-table-search" type="search" placeholder="Search booking code, guest, or room..." aria-label="Search reservations"/>
                </div>
                <div class="filter-pills">
                    <button type="button" class="filter-pill is-active js-status-pill" data-filter-status="ALL">All</button>
                    <button type="button" class="filter-pill js-status-pill" data-filter-status="PENDING_PAYMENT">Pending Hold</button>
                    <button type="button" class="filter-pill js-status-pill" data-filter-status="CONFIRMED">Confirmed</button>
                    <button type="button" class="filter-pill js-status-pill" data-filter-status="CHECKED_IN">Checked In</button>
                    <button type="button" class="filter-pill js-status-pill" data-filter-status="CANCELLED">Cancelled</button>
                </div>
                <span class="toolbar-count js-table-count">${reservations.size()} rows</span>
            </div>
            <div class="table-wrapper" tabindex="0" role="region" aria-label="Admin reservations table">
                <table id="admin-bookings-table" class="data-table table-admin js-sortable">
                    <thead>
                        <tr>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="admin-bookings-table" command="--sort" aria-description="Sortable"><span>Code</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="admin-bookings-table" command="--sort" aria-description="Sortable"><span>Guest</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="admin-bookings-table" command="--sort" aria-description="Sortable"><span>Room</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="text"><button type="button" class="sort-btn" commandfor="admin-bookings-table" command="--sort" aria-description="Sortable"><span>Dates</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col" data-type="number"><button type="button" class="sort-btn" commandfor="admin-bookings-table" command="--sort" aria-description="Sortable"><span>Total</span><span class="sort-indicator" aria-hidden="true"></span></button></th>
                            <th scope="col">Status</th>
                            <th scope="col">Payment</th>
                            <th scope="col">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="res" items="${reservations}">
                            <tr data-status="${res.status}">
                                <th scope="row" class="mono-code"><c:out value="${res.confirmationCode}"/></th>
                                <td><c:out value="${res.guest.fullName}"/></td>
                                <td>Room <c:out value="${res.room.roomNumber}"/></td>
                                <td data-value="${res.checkInDate}">${res.checkInDate} &rarr; ${res.checkOutDate}</td>
                                <td data-value="${res.totalPrice}">${res.totalPrice} <c:out value="${empty siteSettings.currency ? 'TND' : siteSettings.currency}"/></td>
                                <td><span class="badge badge-${res.status}"><c:out value="${res.status}"/></span></td>
                                <td><span class="badge badge-${res.paymentStatus}"><c:out value="${res.paymentStatus}"/></span></td>
                                <td>
                                    <div class="action-stack">
                                        <c:if test="${res.status == 'PENDING_PAYMENT'}">
                                            <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="action" value="confirmBooking"/>
                                                <input type="hidden" name="reservationId" value="${res.id}"/>
                                                <button class="btn btn-primary btn-sm" type="submit">Confirm</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${res.status == 'CONFIRMED' || res.status == 'PENDING_PAYMENT'}">
                                            <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                                <input type="hidden" name="action" value="cancelBooking"/>
                                                <input type="hidden" name="code" value="${res.confirmationCode}"/>
                                                <button class="btn btn-danger btn-sm" type="submit" data-confirm="Cancel reservation ${res.confirmationCode} for ${res.guest.fullName}?">Cancel</button>
                                            </form>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>

        <h2 id="sec-reclamations" class="section-heading">Reclamations Oversight (${reclamations.size()})</h2>
        <section class="card table-card">
            <div class="table-wrapper" tabindex="0" role="region" aria-label="Admin reclamations">
                <table class="data-table table-admin">
                    <thead>
                        <tr><th>ID</th><th>Room</th><th>Title</th><th>Priority</th><th>Status</th><th>Action</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="rec" items="${reclamations}">
                            <tr>
                                <th scope="row">#${rec.id}</th>
                                <td>Room <c:out value="${rec.room.roomNumber}"/></td>
                                <td><c:out value="${rec.title}"/></td>
                                <td><span class="badge badge-${rec.priority}"><c:out value="${rec.priority}"/></span></td>
                                <td><span class="badge badge-${rec.status}"><c:out value="${rec.status}"/></span></td>
                                <td>
                                    <c:if test="${rec.status != 'RESOLVED'}">
                                        <form class="action-stack" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                            <input type="hidden" name="action" value="resolveReclamation"/>
                                            <input type="hidden" name="reclamationId" value="${rec.id}"/>
                                            <input type="hidden" name="restoreRoomReady" value="true"/>
                                            <input type="text" name="resolutionNotes" placeholder="Resolution note" required style="padding:0.25rem; border:1px solid var(--border-strong); border-radius:4px;"/>
                                            <button class="btn btn-gold btn-sm" type="submit">Resolve</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty reclamations}">
                            <tr class="empty-row"><td colspan="6" class="empty-state">No reclamations logged.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>

        <h2 id="sec-reviews" class="section-heading">Reviews Moderation (${reviews.size()})</h2>
        <section class="card table-card">
            <div class="table-wrapper" tabindex="0" role="region" aria-label="Admin reviews">
                <table class="data-table table-admin">
                    <thead>
                        <tr><th>Guest</th><th>Rating</th><th>Comment</th><th>Visibility</th><th>Action</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="rv" items="${reviews}">
                            <tr>
                                <td><c:out value="${rv.reservation.guest.fullName}"/></td>
                                <td class="stars">${rv.rating} / 5</td>
                                <td><c:out value="${rv.comment}"/></td>
                                <td><span class="badge ${rv.approved ? 'badge-READY' : 'badge-DIRTY'}">${rv.approved ? 'APPROVED' : 'HIDDEN'}</span></td>
                                <td>
                                    <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/admin/dashboard">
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

        <h2 id="sec-audit" class="section-heading">Recent Audit Log</h2>
        <section class="card table-card">
            <div class="table-toolbar js-table-toolbar" data-table="admin-audit-table">
                <div class="toolbar-search">
                    <input class="js-table-search" type="search" placeholder="Filter audit log by actor, action, or entity..." aria-label="Filter audit logs"/>
                </div>
                <span class="toolbar-count js-table-count">${auditLogs.size()} events</span>
            </div>
            <div class="table-wrapper" tabindex="0" role="region" aria-label="Audit logs">
                <table id="admin-audit-table" class="data-table table-admin">
                    <thead>
                        <tr><th>Timestamp</th><th>Actor</th><th>Action</th><th>Entity</th><th>Details</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="al" items="${auditLogs}">
                            <tr>
                                <td class="mono-code"><time class="js-format-dt" datetime="${al.createdAt}"><c:out value="${al.createdAt}"/></time></td>
                                <td><c:out value="${al.actorUsername}"/></td>
                                <td><strong><c:out value="${al.action}"/></strong></td>
                                <td><c:out value="${al.entityType}"/> #<c:out value="${al.entityId}"/></td>
                                <td><c:out value="${al.details}"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty auditLogs}">
                            <tr class="empty-row"><td colspan="5" class="empty-state">No audit events recorded yet.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    <%@ include file="fragments/dashboard-shell-end.jspf" %>
</body>
</html>
