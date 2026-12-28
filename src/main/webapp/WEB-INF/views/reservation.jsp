<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Manage Reservation — <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></title>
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
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/reservation" aria-current="page">Manage Booking</a></li>
                    <c:if test="${sessionScope.currentUser.role == 'GUEST'}">
                        <li><a class="nav-link" href="${pageContext.request.contextPath}/guest/portal">My Stays</a></li>
                    </c:if>
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/login">Login</a></li>
                </ul>
            </nav>
        </div>
    </header>

    <main class="page-main page-main--medium">
        <div class="page-header">
            <div>
                <h1>Manage Reservation, Online Payment &amp; Reclamations</h1>
                <p class="page-subtitle">Enter your confirmation code to confirm payment, cancel, submit a room reclamation, or review your stay.</p>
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
        <c:if test="${not empty error}">
            <div class="alert alert-error" role="alert">
                <span class="alert-icon" aria-hidden="true">!</span>
                <span><c:out value="${error}"/></span>
            </div>
        </c:if>

        <section class="card card--elevated no-print" aria-labelledby="lookup-heading">
            <h2 id="lookup-heading" class="card-title">Find Your Booking</h2>
            <search>
                <form class="form-grid-inline" method="get" action="${pageContext.request.contextPath}/reservation" aria-labelledby="lookup-heading">
                    <div class="field">
                        <label for="lookup-code">Confirmation Code</label>
                        <input id="lookup-code" type="text" name="code" value="<c:out value='${param.code}'/>" placeholder="e.g. HTL-1234ABCD" autocorrect="off" autocapitalize="characters" spellcheck="false" required/>
                    </div>
                    <button class="btn btn-primary" type="submit">Search</button>
                </form>
            </search>
        </section>

        <c:if test="${not empty reservation}">
            <section class="card" style="margin-block-start: 1.5rem;" aria-labelledby="booking-heading">
                <div class="room-card-header">
                    <div>
                        <h2 id="booking-heading" class="card-title">
                            Booking <span class="mono-code"><c:out value="${reservation.confirmationCode}"/></span>
                        </h2>
                        <p class="room-card-desc">Reservation summary, payment status &amp; guest details</p>
                    </div>
                    <div class="action-stack">
                        <span class="badge badge-${reservation.status}"><c:out value="${reservation.status}"/></span>
                        <span class="badge badge-${reservation.paymentStatus}"><c:out value="${reservation.paymentStatus}"/></span>
                        <button class="btn btn-primary btn-sm no-print js-print-folio" type="button">Print Folio / Receipt</button>
                    </div>
                </div>

                <c:if test="${reservation.status == 'PENDING_PAYMENT'}">
                    <div class="hold-banner" style="margin-block-start: 1rem;">
                        <div class="action-stack" style="justify-content: space-between; margin-block-end: 0.35rem;">
                            <strong>Temporary Reservation Hold</strong>
                            <time class="hold-timer-pill js-countdown" datetime="${reservation.expiresAt}" data-expires="${reservation.expiresAt}">Hold active</time>
                        </div>
                        This advance reservation will automatically expire at
                        <time class="mono-code js-format-dt" datetime="${reservation.expiresAt}"><c:out value="${reservation.expiresAt}"/></time>
                        if online payment is not completed, freeing the room for other guests.
                    </div>
                </c:if>

                <div class="detail-grid">
                    <div>
                        <div class="detail-item-label">Guest</div>
                        <div class="detail-item-value"><c:out value="${reservation.guest.fullName}"/></div>
                        <div class="room-card-desc"><c:out value="${reservation.guest.email}"/></div>
                    </div>
                    <div>
                        <div class="detail-item-label">Room</div>
                        <div class="detail-item-value">Room <c:out value="${reservation.room.roomNumber}"/></div>
                        <div class="room-card-desc"><c:out value="${reservation.room.roomType.name}"/></div>
                    </div>
                    <div>
                        <div class="detail-item-label">Dates</div>
                        <div class="detail-item-value">${reservation.checkInDate} &rarr; ${reservation.checkOutDate}</div>
                    </div>
                    <div>
                        <div class="detail-item-label">Total Price</div>
                        <div class="detail-item-value">${reservation.totalPrice} <c:out value="${empty siteSettings.currency ? 'TND' : siteSettings.currency}"/></div>
                    </div>
                </div>

                <c:if test="${not empty payment}">
                    <div class="alert alert-success" role="status">
                        <span class="alert-icon" aria-hidden="true">&#10003;</span>
                        <span>
                            Payment Receipt: <strong class="mono-code"><c:out value="${payment.transactionRef}"/></strong>
                            &mdash; <c:out value="${payment.paymentMethod}"/>
                            <c:if test="${not empty payment.cardLast4}">(**** <c:out value="${payment.cardLast4}"/>)</c:if>
                            &mdash; <c:out value="${payment.status}"/>
                        </span>
                    </div>
                </c:if>

                <c:if test="${reservation.paymentStatus == 'UNPAID' && (reservation.status == 'PENDING_PAYMENT' || reservation.status == 'CONFIRMED')}">
                    <section class="card" style="background-color: var(--bg-subtle); margin-block-end: 1.25rem;" aria-labelledby="pay-heading">
                        <h3 id="pay-heading" class="card-title">Confirm &amp; Pay Online (Simulated Checkout)</h3>
                        <p class="card-subtitle">Complete payment to lock your confirmed reservation. Only the last 4 digits are recorded.</p>
                        <form class="form-grid-inline" method="post" action="${pageContext.request.contextPath}/reservation">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                            <input type="hidden" name="action" value="pay"/>
                            <input type="hidden" name="code" value="${reservation.confirmationCode}"/>
                            <div class="field">
                                <label for="pay-method">Payment Method</label>
                                <select id="pay-method" name="paymentMethod" required>
                                    <option value="CARD">Credit / Debit Card (Instant)</option>
                                    <option value="BANK_TRANSFER">Online Bank Transfer</option>
                                </select>
                            </div>
                            <div class="field">
                                <label for="pay-card">Simulated Card Number</label>
                                <input id="pay-card" type="text" name="cardNumber" placeholder="4242 4242 4242 4242" inputmode="numeric" autocomplete="cc-number"/>
                            </div>
                            <button class="btn btn-gold" type="submit">Pay ${reservation.totalPrice} <c:out value="${empty siteSettings.currency ? 'TND' : siteSettings.currency}"/> &amp; Confirm</button>
                        </form>
                    </section>
                </c:if>

                <c:if test="${reservation.status == 'CONFIRMED' || reservation.status == 'PENDING_PAYMENT'}">
                    <form class="no-print" method="post" action="${pageContext.request.contextPath}/reservation">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                        <input type="hidden" name="action" value="cancel"/>
                        <input type="hidden" name="code" value="${reservation.confirmationCode}"/>
                        <button class="btn btn-danger" type="submit" data-confirm="Cancel booking ${reservation.confirmationCode}? This releases the room immediately.">Cancel Reservation</button>
                    </form>
                </c:if>
            </section>

            <c:if test="${reservation.status != 'CANCELLED' && reservation.status != 'EXPIRED'}">
                <section class="card no-print" style="margin-block-start: 1.5rem;" aria-labelledby="reclamation-heading">
                    <h2 id="reclamation-heading" class="card-title">Room Reclamation / Issue Report</h2>
                    <p class="card-subtitle">Missing item or technical issue in Room <c:out value="${reservation.room.roomNumber}"/>? Submit a ticket directly to Maintenance &amp; Front Desk.</p>

                    <form class="form-stack" method="post" action="${pageContext.request.contextPath}/reservation">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                        <input type="hidden" name="action" value="reclamation"/>
                        <input type="hidden" name="code" value="${reservation.confirmationCode}"/>
                        <div class="form-grid-inline">
                            <div class="field">
                                <label for="rec-cat">Category</label>
                                <select id="rec-cat" name="category" required>
                                    <c:forEach var="cat" items="${categories}">
                                        <option value="${cat}"><c:out value="${cat}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="field">
                                <label for="rec-prio">Priority</label>
                                <select id="rec-prio" name="priority" required>
                                    <c:forEach var="pr" items="${priorities}">
                                        <option value="${pr}"><c:out value="${pr}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="field">
                                <label for="rec-title">Issue Summary</label>
                                <input id="rec-title" type="text" name="title" placeholder="e.g. AC not cooling / Missing towels" required/>
                            </div>
                        </div>
                        <div class="field">
                            <label for="rec-desc">Details</label>
                            <textarea id="rec-desc" name="description" placeholder="Describe what is broken or missing in the room..." required></textarea>
                        </div>
                        <div>
                            <button class="btn btn-primary" type="submit">Submit Reclamation</button>
                        </div>
                    </form>

                    <c:if test="${not empty reclamations}">
                        <h3 class="section-heading" style="margin-block: 1.5rem 0.75rem;">Your Reclamations for this Stay</h3>
                        <ul class="notif-list">
                            <c:forEach var="rec" items="${reclamations}">
                                <li class="notif-item">
                                    <div class="action-stack" style="justify-content: space-between;">
                                        <strong><c:out value="${rec.title}"/> (<c:out value="${rec.category}"/>)</strong>
                                        <span class="badge badge-${rec.status}"><c:out value="${rec.status}"/></span>
                                    </div>
                                    <div class="room-card-desc"><c:out value="${rec.description}"/></div>
                                    <c:if test="${not empty rec.resolutionNotes}">
                                        <div class="room-card-desc"><strong>Resolution:</strong> <c:out value="${rec.resolutionNotes}"/></div>
                                    </c:if>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:if>
                </section>
            </c:if>

            <c:if test="${reservation.status == 'CHECKED_OUT'}">
                <section class="card" style="margin-block-start: 1.5rem;" aria-labelledby="review-heading">
                    <h2 id="review-heading" class="card-title">Guest Stay Review</h2>
                    <c:choose>
                        <c:when test="${not empty existingReview}">
                            <p class="stars">${existingReview.rating} / 5 &#9733;</p>
                            <p class="room-card-desc">&ldquo;<c:out value="${existingReview.comment}"/>&rdquo;</p>
                        </c:when>
                        <c:otherwise>
                            <p class="card-subtitle">Share feedback about your completed stay.</p>
                            <form class="form-stack" method="post" action="${pageContext.request.contextPath}/reservation">
                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                <input type="hidden" name="action" value="review"/>
                                <input type="hidden" name="code" value="${reservation.confirmationCode}"/>
                                <div class="field">
                                    <label for="rev-rating">Rating (1-5)</label>
                                    <select id="rev-rating" name="rating" required>
                                        <option value="5">5 - Exceptional</option>
                                        <option value="4">4 - Very Good</option>
                                        <option value="3">3 - Good</option>
                                        <option value="2">2 - Fair</option>
                                        <option value="1">1 - Needs Improvement</option>
                                    </select>
                                </div>
                                <div class="field">
                                    <label for="rev-comment">Review Comment</label>
                                    <textarea id="rev-comment" name="comment" placeholder="How was your room and service?" required></textarea>
                                </div>
                                <div>
                                    <button class="btn btn-gold" type="submit">Submit Review</button>
                                </div>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:if>
        </c:if>
    </main>

    <dialog id="confirmActionDialog" class="room-modal" closedby="any" aria-labelledby="confirm-dialog-title">
        <div class="modal-header">
            <h1 id="confirm-dialog-title">Confirm Action</h1>
            <form method="dialog">
                <button class="btn btn-outline-light" type="submit" aria-label="Close confirmation">&times;</button>
            </form>
        </div>
        <div class="modal-body">
            <p id="confirm-dialog-message" class="room-card-desc" style="font-size: 1rem; color: var(--text-primary);"></p>
        </div>
        <div class="modal-footer">
            <form method="dialog">
                <button class="btn btn-primary btn-sm" type="submit" autofocus>Keep As Is</button>
            </form>
            <button id="confirm-dialog-proceed" class="btn btn-danger btn-sm" type="button">Yes, Proceed</button>
        </div>
    </dialog>

    <footer class="site-footer">
        <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/> &mdash; Guest Reservations &amp; Hospitality Operations
    </footer>
    <script defer src="${pageContext.request.contextPath}/assets/js/pms-ui.js"></script>
</body>
</html>
