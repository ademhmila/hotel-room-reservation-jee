<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Housekeeping Dashboard — <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"/>
</head>
<body id="top" class="dash-body">
    <c:set var="activeNav" value="housekeeping"/>
    <c:set var="footerLabel" value="Housekeeping Operations"/>
    <%@ include file="fragments/dashboard-sidebar-open.jspf" %>
                <div>
                    <div class="sidebar-group-title">On This Page</div>
                    <ul class="sidebar-list">
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-notifications"><span>Live Alerts</span><span class="sidebar-count">${notifications.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-tasks"><span>Cleaning Queue</span><span class="sidebar-count">${activeTasks.size()}</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-report"><span>Report Defect</span></a></li>
                        <li><a class="sidebar-link sidebar-section-link" href="#sec-completed"><span>Completed</span><span class="sidebar-count">${completedTasks.size()}</span></a></li>
                    </ul>
                </div>
    <%@ include file="fragments/dashboard-sidebar-close.jspf" %>
        <div class="page-header">
            <div>
                <h1>Housekeeping &mdash; Cleaning Queue</h1>
                <p class="page-subtitle">Live turnaround queue (auto-refreshes every 15 seconds)</p>
            </div>
            <div class="live-sync-pill">
                <span class="live-dot" aria-hidden="true"></span>
                <span id="hk-sync-label">Live Sync: 15s</span>
                <button id="hk-sync-toggle" class="filter-pill" type="button" style="padding:0.15rem 0.55rem; font-size:0.75rem;">Pause</button>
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

        <section id="sec-notifications" class="card" style="margin-block-end: 1.5rem;" aria-labelledby="notifications-heading">
            <h2 id="notifications-heading" class="card-title">Live Notifications</h2>
            <c:choose>
                <c:when test="${not empty notifications}">
                    <ul class="notif-list">
                        <c:forEach var="notif" items="${notifications}">
                            <li class="notif-item"><c:out value="${notif}"/></li>
                        </c:forEach>
                    </ul>
                </c:when>
                <c:otherwise>
                    <p class="page-subtitle">No recent housekeeping alerts.</p>
                </c:otherwise>
            </c:choose>
        </section>

        <h2 id="sec-tasks" class="section-heading">Active Cleaning Tasks (${activeTasks.size()})</h2>
        <section class="card table-card">
            <div class="table-wrapper" tabindex="0" role="region" aria-labelledby="tasks-caption">
                <table class="data-table table-housekeeping">
                    <caption id="tasks-caption">Active room cleaning tasks and assignments</caption>
                    <thead>
                        <tr>
                            <th scope="col">Room</th>
                            <th scope="col">Status</th>
                            <th scope="col">Assigned To</th>
                            <th scope="col">Notes</th>
                            <th scope="col">Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="t" items="${activeTasks}">
                            <tr>
                                <th scope="row">Room <c:out value="${t.room.roomNumber}"/></th>
                                <td><span class="badge badge-${t.status}"><c:out value="${t.status}"/></span></td>
                                <td><c:out value="${empty t.assignedTo ? 'Unassigned' : t.assignedTo.fullName}"/></td>
                                <td><c:out value="${t.notes}"/></td>
                                <td>
                                    <c:if test="${t.status == 'PENDING'}">
                                        <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/housekeeping/dashboard">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                            <input type="hidden" name="taskId" value="${t.id}"/>
                                            <input type="hidden" name="action" value="claim"/>
                                            <button class="btn btn-primary btn-sm" type="submit">Claim Room</button>
                                        </form>
                                    </c:if>
                                    <c:if test="${t.status == 'IN_PROGRESS' && t.assignedTo.id == sessionScope.currentUser.id}">
                                        <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/housekeeping/dashboard">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                            <input type="hidden" name="taskId" value="${t.id}"/>
                                            <input type="hidden" name="action" value="complete"/>
                                            <button class="btn btn-gold btn-sm" type="submit">Mark READY</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty activeTasks}">
                            <tr>
                                <td colspan="5" class="empty-state">All rooms are currently clean. No active tasks.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>

        <div class="grid-admin" style="margin-block-start: 2rem;">
            <section id="sec-report" class="card" aria-labelledby="hk-issue-heading">
                <h2 id="hk-issue-heading" class="card-title">Report Broken / Missing Item</h2>
                <p class="card-subtitle">Notify maintenance directly if something is damaged or missing during cleaning.</p>
                <form id="hk-issue-form" class="form-stack" method="post" action="${pageContext.request.contextPath}/housekeeping/dashboard">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                    <input type="hidden" name="action" value="reportIssue"/>
                    <div class="field">
                        <label for="hk-room">Room</label>
                        <select id="hk-room" name="roomId" required>
                            <c:forEach var="rm" items="${rooms}">
                                <option value="${rm.id}">Room <c:out value="${rm.roomNumber}"/> (Floor ${rm.floor})</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-grid-inline">
                        <div class="field">
                            <label for="hk-cat">Category</label>
                            <select id="hk-cat" name="category" required>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat}"><c:out value="${cat}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="field">
                            <label for="hk-prio">Priority</label>
                            <select id="hk-prio" name="priority" required>
                                <c:forEach var="pr" items="${priorities}">
                                    <option value="${pr}"><c:out value="${pr}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    <div class="field">
                        <label for="hk-title">Issue Title</label>
                        <input id="hk-title" type="text" name="title" placeholder="e.g. Broken shower head" required/>
                    </div>
                    <div class="field">
                        <label for="hk-desc">Details</label>
                        <textarea id="hk-desc" name="description" required></textarea>
                    </div>
                    <label class="checkbox-row">
                        <input type="checkbox" name="markOutOfService" value="true"/>
                        <span>Mark room OUT_OF_SERVICE</span>
                    </label>
                    <button class="btn btn-primary btn-full" type="submit">Send to Maintenance</button>
                </form>
            </section>

            <section id="sec-completed" class="card" aria-labelledby="hk-completed-heading">
                <h2 id="hk-completed-heading" class="card-title">Recently Completed Tasks</h2>
                <c:choose>
                    <c:when test="${not empty completedTasks}">
                        <ul class="notif-list">
                            <c:forEach var="ct" items="${completedTasks}">
                                <li class="notif-item" style="background-color: var(--green-bg); border-color: var(--green-border); border-inline-start-color: #059669;">
                                    <div class="action-stack" style="justify-content: space-between;">
                                        <strong>Room <c:out value="${ct.room.roomNumber}"/></strong>
                                        <span class="badge badge-COMPLETED"><c:out value="${ct.status}"/></span>
                                    </div>
                                    <div class="room-card-desc">
                                        Cleaned by <c:out value="${empty ct.assignedTo ? 'Staff' : ct.assignedTo.fullName}"/>
                                        &bull; <time class="js-format-dt" datetime="${ct.completedAt}"><c:out value="${ct.completedAt}"/></time>
                                    </div>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:when>
                    <c:otherwise>
                        <p class="page-subtitle">No completed cleaning tasks recorded yet.</p>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>
    <%@ include file="fragments/dashboard-shell-end.jspf" %>

    <script>
        // Lightweight auto-refresh every 15s for live housekeeping notifications (pauses while typing)
        (() => {
            let paused = false;
            const label = document.getElementById('hk-sync-label');
            const toggle = document.getElementById('hk-sync-toggle');
            const issueForm = document.getElementById('hk-issue-form');

            if (toggle && label) {
                toggle.addEventListener('click', () => {
                    paused = !paused;
                    toggle.textContent = paused ? 'Resume' : 'Pause';
                    label.textContent = paused ? 'Live Sync: Paused' : 'Live Sync: 15s';
                });
            }

            setInterval(() => {
                const editingForm = issueForm && issueForm.contains(document.activeElement);
                if (!paused && !editingForm) {
                    window.location.reload();
                }
            }, 15000);
        })();
    </script>
</body>
</html>
