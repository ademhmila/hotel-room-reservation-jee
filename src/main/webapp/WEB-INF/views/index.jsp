<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title><c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/> — Luxury Stays</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"/>
</head>
<body id="top">
    <header class="site-header">
        <div class="header-inner">
            <a class="site-brand" href="${pageContext.request.contextPath}/">
                <span class="brand-mark" aria-hidden="true">GH</span>
                <span><c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></span>
            </a>
            <nav class="site-nav" aria-label="Primary">
                <ul>
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/" aria-current="page">Search Rooms</a></li>
                    <li><a class="nav-link" href="${pageContext.request.contextPath}/reservation">Manage Booking</a></li>
                    <c:choose>
                        <c:when test="${not empty sessionScope.currentUser}">
                            <c:if test="${sessionScope.currentUser.role == 'GUEST'}">
                                <li><a class="nav-link" href="${pageContext.request.contextPath}/guest/portal">My Stays</a></li>
                            </c:if>
                            <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                                <li><a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard">Admin Panel</a></li>
                            </c:if>
                            <c:if test="${sessionScope.currentUser.role == 'MANAGER'}">
                                <li><a class="nav-link" href="${pageContext.request.contextPath}/manager/dashboard">Manager</a></li>
                            </c:if>
                            <c:if test="${sessionScope.currentUser.role == 'STAFF'}">
                                <li><a class="nav-link" href="${pageContext.request.contextPath}/staff/dashboard">Front Desk</a></li>
                            </c:if>
                            <c:if test="${sessionScope.currentUser.role == 'HOUSEKEEPING'}">
                                <li><a class="nav-link" href="${pageContext.request.contextPath}/housekeeping/dashboard">Housekeeping</a></li>
                            </c:if>
                            <c:if test="${sessionScope.currentUser.role == 'MAINTENANCE'}">
                                <li><a class="nav-link" href="${pageContext.request.contextPath}/maintenance/dashboard">Maintenance</a></li>
                            </c:if>
                        </c:when>
                        <c:otherwise>
                            <li><a class="nav-link" href="${pageContext.request.contextPath}/register">Guest Sign Up</a></li>
                            <li><a class="nav-link" href="${pageContext.request.contextPath}/login">Login</a></li>
                        </c:otherwise>
                    </c:choose>
                </ul>
            </nav>
            <c:if test="${not empty sessionScope.currentUser}">
                <div class="header-user">
                    <span class="user-pill">
                        <span><c:out value="${sessionScope.currentUser.fullName}"/></span>
                        <span class="user-role"><c:out value="${sessionScope.currentUser.role}"/></span>
                    </span>
                    <form class="inline-action-form" method="post" action="${pageContext.request.contextPath}/logout">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                        <button class="btn btn-outline-light" type="submit">Logout</button>
                    </form>
                </div>
            </c:if>
        </div>
    </header>

    <main class="page-main">
        <c:set var="curr" value="${empty siteSettings.currency ? 'TND' : siteSettings.currency}"/>

        <section class="hero-banner hero-banner--photo"
                 style="background-image: url('${pageContext.request.contextPath}/assets/images/hero-hotel.jpg');">
            <span class="hero-eyebrow"><c:out value="${empty siteSettings.tagline ? 'Luxury Stays &amp; Seamless Booking' : siteSettings.tagline}"/></span>
            <h1>Find &amp; Book Your Ideal Stay</h1>
            <p class="hero-meta">
                Standard Check-in: <c:out value="${empty siteSettings.checkInTime ? '14:00' : siteSettings.checkInTime}"/>
                &nbsp;|&nbsp;
                Standard Check-out: <c:out value="${empty siteSettings.checkOutTime ? '11:00' : siteSettings.checkOutTime}"/>
                &nbsp;|&nbsp;
                <c:out value="${empty siteSettings.address ? '14 Corniche Promenade, Hammamet' : siteSettings.address}"/>
            </p>
            <div class="hero-stats">
                <span class="hero-stat"><strong>${rooms.size()}</strong> Curated Rooms</span>
                <span class="hero-stat"><strong>${roomTypes.size()}</strong> Room Categories</span>
                <span class="hero-stat"><strong>${empty avgRating || avgRating == '0.0' ? '5.0' : avgRating} / 5</strong> Guest Rating</span>
                <span class="hero-stat"><strong>${empty siteSettings.holdMinutes ? 15 : siteSettings.holdMinutes} min</strong> Instant Hold Protection</span>
            </div>
        </section>

        <nav class="section-nav" aria-label="Quick page navigation">
            <a class="section-pill" href="#sec-search">Availability Search</a>
            <a class="section-pill" href="#sec-types">Rooms &amp; Perks (${roomTypes.size()})</a>
            <a class="section-pill" href="#sec-gallery">All Rooms (${rooms.size()})</a>
            <a class="section-pill" href="#sec-about">About &amp; Services</a>
            <c:if test="${not empty reviews}">
                <a class="section-pill" href="#sec-reviews">Guest Reviews (${reviews.size()})</a>
            </c:if>
        </nav>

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

        <section id="sec-search" class="card card--elevated" aria-labelledby="search-heading">
            <div style="display:flex; flex-wrap:wrap; align-items:center; justify-content:space-between; gap:0.5rem; margin-block-end:0.35rem;">
                <h2 id="search-heading" class="card-title" style="margin-block-end:0;">Reserve in Advance — Check Live Availability</h2>
                <span id="search-nights-preview" class="section-count"></span>
            </div>
            <p class="card-subtitle">
                Book online in advance: your room is held for <c:out value="${empty siteSettings.holdMinutes ? 15 : siteSettings.holdMinutes}"/> minutes until you confirm &amp; pay online.
            </p>
            <search>
                <form class="search-grid" method="get" action="${pageContext.request.contextPath}/search" aria-labelledby="search-heading">
                    <div class="field">
                        <label for="search-from">Check-in Date</label>
                        <input id="search-from" type="date" name="from" value="${checkIn}" required/>
                    </div>
                    <div class="field">
                        <label for="search-to">Check-out Date</label>
                        <input id="search-to" type="date" name="to" value="${checkOut}" required/>
                    </div>
                    <div class="field">
                        <label for="search-guests">Guests</label>
                        <input id="search-guests" type="number" name="guests" min="1" value="${empty guests ? 1 : guests}" required/>
                    </div>
                    <button class="btn btn-gold" type="submit">Check Availability</button>
                </form>
            </search>
        </section>

        <c:if test="${not empty availableRooms}">
            <h2 class="section-heading">
                Available Rooms
                <span class="section-count">${nights} night(s)</span>
            </h2>
            <c:forEach var="room" items="${availableRooms}">
                <article class="card room-card">
                    <div class="room-result-layout">
                        <div>
                            <c:set var="imgPath" value="${empty room.effectiveImageUrl ? '/assets/images/room-double.jpg' : room.effectiveImageUrl}"/>
                            <img class="room-media" src="${pageContext.request.contextPath}${imgPath}" alt="Room ${room.roomNumber} - ${room.roomType.name}"/>
                        </div>
                        <div>
                            <div class="room-card-header">
                                <div>
                                    <h3 class="room-card-title">Room <c:out value="${room.roomNumber}"/> — <c:out value="${room.roomType.name}"/></h3>
                                    <p class="room-card-desc">
                                        Floor ${room.floor} &bull; Capacity: ${room.roomType.capacity} guest(s) &bull;
                                        <c:out value="${room.roomType.description}"/>
                                    </p>
                                    <c:if test="${not empty room.roomType.amenities}">
                                        <div class="amenities-list">
                                            <c:forTokens items="${room.roomType.amenities}" delims="," var="perk">
                                                <span class="amenity-chip"><c:out value="${perk}"/></span>
                                            </c:forTokens>
                                        </div>
                                    </c:if>
                                </div>
                                <div class="price-block">
                                    <c:set var="calcTotal" value="${not empty roomPrices[room.id] ? roomPrices[room.id] : room.roomType.nightlyRate * nights}"/>
                                    <div class="price-total">${calcTotal} <c:out value="${curr}"/> total</div>
                                    <div class="price-rate">Base ${room.roomType.nightlyRate} <c:out value="${curr}"/> / night (seasonal rates applied)</div>
                                </div>
                            </div>

                            <form class="form-grid-inline" style="margin-block-start: 1rem;" method="post" action="${pageContext.request.contextPath}/book">
                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                <input type="hidden" name="roomId" value="${room.id}"/>
                                <input type="hidden" name="checkIn" value="${checkIn}"/>
                                <input type="hidden" name="checkOut" value="${checkOut}"/>
                                <input type="hidden" name="guests" value="${guests}"/>
                                <div class="field">
                                    <label for="guest-name-${room.id}">Full Name</label>
                                    <input id="guest-name-${room.id}" type="text" name="guestName"
                                           value="<c:out value='${sessionScope.currentUser.role == "GUEST" ? sessionScope.currentUser.fullName : ""}'/>"
                                           placeholder="Full Name" autocomplete="name" required/>
                                </div>
                                <div class="field">
                                    <label for="guest-email-${room.id}">Email</label>
                                    <input id="guest-email-${room.id}" type="email" name="guestEmail" placeholder="Email" autocomplete="email" autocorrect="off" autocapitalize="none" required/>
                                </div>
                                <div class="field">
                                    <label for="guest-phone-${room.id}">Phone</label>
                                    <input id="guest-phone-${room.id}" type="text" name="guestPhone" placeholder="Phone" autocomplete="tel"/>
                                </div>
                                <div class="field">
                                    <label for="guest-req-${room.id}">Special Requests</label>
                                    <input id="guest-req-${room.id}" type="text" name="specialRequests" placeholder="High floor, late arrival..."/>
                                </div>
                                <button class="btn btn-primary" type="submit">Hold &amp; Proceed to Payment</button>
                            </form>
                        </div>
                    </div>
                </article>
            </c:forEach>
        </c:if>

        <h2 id="sec-types" class="section-heading">Our Rooms &amp; Suites Collection</h2>
        <div class="grid-cards">
            <c:forEach var="rt" items="${roomTypes}">
                <c:set var="rtImg" value="${empty rt.imageUrl ? '/assets/images/room-double.jpg' : rt.imageUrl}"/>
                <article class="card room-type-card interactive-card js-room-trigger"
                         data-title="<c:out value='${rt.name}'/>"
                         data-subtitle="Room Category &bull; Up to ${rt.capacity} guest(s)"
                         data-rate="${rt.nightlyRate} ${curr} / night"
                         data-status="CATEGORY"
                         data-image="${pageContext.request.contextPath}${rtImg}"
                         data-desc="<c:out value='${rt.description}'/>"
                         data-amenities="<c:out value='${empty rt.amenities ? "Free Wi-Fi, Petit-Déjeuner, Pool Access" : rt.amenities}'/>">
                    <div>
                        <img class="room-media" style="margin-block-end: 0.875rem;" src="${pageContext.request.contextPath}${rtImg}" alt="${rt.name}"/>
                        <h3 class="card-title"><c:out value="${rt.name}"/></h3>
                        <c:if test="${not empty rt.description}">
                            <p class="room-card-desc"><c:out value="${rt.description}"/></p>
                        </c:if>
                        <c:if test="${not empty rt.amenities}">
                            <div class="amenities-list">
                                <c:forTokens items="${rt.amenities}" delims="," var="perk">
                                    <span class="amenity-chip"><c:out value="${perk}"/></span>
                                </c:forTokens>
                            </div>
                        </c:if>
                    </div>
                    <div>
                        <div class="room-type-meta">
                            <span>Up to ${rt.capacity} guest(s)</span>
                            <span class="room-type-rate">${rt.nightlyRate} <c:out value="${curr}"/> / night</span>
                        </div>
                        <div class="card-actions-footer">
                            <span class="room-card-desc">Click to inspect included services</span>
                            <button class="btn btn-primary btn-sm" type="button">View Perks</button>
                        </div>
                    </div>
                </article>
            </c:forEach>
        </div>

        <h2 id="sec-gallery" class="section-heading">All Rooms Gallery (${rooms.size()})</h2>
        <div class="js-item-filter-bar" data-target="public-rooms-gallery" style="display:flex; flex-wrap:wrap; align-items:center; justify-content:space-between; gap:0.75rem; margin-block-end:1.25rem;">
            <div class="filter-pills">
                <button type="button" class="filter-pill is-active" data-filter-value="all">All Rooms (${rooms.size()})</button>
                <button type="button" class="filter-pill" data-filter-value="ready">Ready Now</button>
                <c:forEach var="rtFilter" items="${roomTypes}">
                    <button type="button" class="filter-pill" data-filter-value="${rtFilter.name}"><c:out value="${rtFilter.name}"/></button>
                </c:forEach>
            </div>
            <span class="toolbar-count js-filter-count">${rooms.size()} of ${rooms.size()}</span>
        </div>
        <div id="public-rooms-gallery" class="grid-cards">
            <c:forEach var="rm" items="${rooms}">
                <c:set var="rmImg" value="${empty rm.effectiveImageUrl ? '/assets/images/room-single.jpg' : rm.effectiveImageUrl}"/>
                <article class="card interactive-card js-room-trigger"
                         data-filter-tags="${rm.housekeepingStatus},${rm.roomType.name}"
                         data-title="Room ${rm.roomNumber} — ${rm.roomType.name}"
                         data-subtitle="Floor ${rm.floor} &bull; Capacity: ${rm.roomType.capacity} guest(s)"
                         data-rate="${rm.roomType.nightlyRate} ${curr} / night"
                         data-status="${rm.housekeepingStatus}"
                         data-image="${pageContext.request.contextPath}${rmImg}"
                         data-desc="<c:out value='${rm.roomType.description}'/>"
                         data-amenities="<c:out value='${empty rm.roomType.amenities ? "Free Wi-Fi, Petit-Déjeuner, Pool Access" : rm.roomType.amenities}'/>">
                    <img class="room-media" style="margin-block-end: 0.75rem;" src="${pageContext.request.contextPath}${rmImg}" alt="Room ${rm.roomNumber}"/>
                    <div class="room-card-header" style="border-block-end: 0; padding-block-end: 0;">
                        <div>
                            <h3 class="card-title">Room <c:out value="${rm.roomNumber}"/></h3>
                            <p class="room-card-desc">Floor ${rm.floor} &bull; <c:out value="${rm.roomType.name}"/></p>
                        </div>
                        <span class="badge badge-${rm.housekeepingStatus}"><c:out value="${rm.housekeepingStatus}"/></span>
                    </div>
                    <c:if test="${not empty rm.roomType.amenities}">
                        <div class="amenities-list">
                            <c:forTokens items="${rm.roomType.amenities}" delims="," var="perk">
                                <span class="amenity-chip"><c:out value="${perk}"/></span>
                            </c:forTokens>
                        </div>
                    </c:if>
                    <div class="card-actions-footer">
                        <span class="room-type-rate">${rm.roomType.nightlyRate} <c:out value="${curr}"/> / night</span>
                        <button class="btn btn-gold btn-sm" type="button">Room Details</button>
                    </div>
                </article>
            </c:forEach>
        </div>

        <section id="sec-about" class="about-section" aria-labelledby="about-heading">
            <article class="card">
                <h2 id="about-heading" class="card-title">About <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/></h2>
                <p class="room-card-desc" style="line-height: 1.65;">
                    <c:out value="${empty siteSettings.aboutText ? 'Coastal luxury hospitality combining modern rooms, seamless online booking, and dedicated guest service.' : siteSettings.aboutText}"/>
                </p>
                <div class="detail-grid" style="margin-block-end: 0;">
                    <div>
                        <div class="detail-item-label">Address</div>
                        <div class="detail-item-value"><c:out value="${empty siteSettings.address ? '14 Corniche Promenade' : siteSettings.address}"/></div>
                    </div>
                    <div>
                        <div class="detail-item-label">Concierge</div>
                        <div class="detail-item-value"><c:out value="${empty siteSettings.phone ? '+216 71 000 100' : siteSettings.phone}"/></div>
                    </div>
                    <div>
                        <div class="detail-item-label">Email</div>
                        <div class="detail-item-value"><c:out value="${empty siteSettings.email ? 'concierge@grandhorizon.example.com' : siteSettings.email}"/></div>
                    </div>
                </div>
            </article>

            <article class="card">
                <h2 class="card-title">Hotel Amenities &amp; Guest Services</h2>
                <p class="card-subtitle">Included with your stay: Wi-Fi, dining, pool access, instant online confirmation, and 24/7 support.</p>
                <div class="amenities-list">
                    <c:forTokens items="${empty siteSettings.amenitiesSummary ? 'High-Speed Wi-Fi,Infinity Pool & Spa,24/7 Concierge,Sea-View Dining' : siteSettings.amenitiesSummary}" delims="," var="amenity">
                        <span class="amenity-chip"><c:out value="${amenity}"/></span>
                    </c:forTokens>
                </div>
                <div style="margin-block-start: 1.25rem; display: flex; flex-wrap: wrap; gap: 0.75rem;">
                    <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/reservation">Pay / Cancel / File Reclamation</a>
                    <a class="btn btn-gold btn-sm" href="${pageContext.request.contextPath}/register">Create Guest Account</a>
                </div>
            </article>
        </section>

        <c:if test="${not empty reviews}">
            <h2 id="sec-reviews" class="section-heading">
                Verified Guest Reviews
                <span class="section-count">${avgRating} / 5</span>
            </h2>
            <div class="grid-cards">
                <c:forEach var="rv" items="${reviews}">
                    <article class="card">
                        <div class="room-card-header">
                            <div>
                                <div class="card-title"><c:out value="${rv.reservation.guest.fullName}"/></div>
                                <div class="room-card-desc"><c:out value="${rv.reservation.room.roomType.name}"/></div>
                            </div>
                            <span class="stars">${rv.rating} / 5 &#9733;</span>
                        </div>
                        <p class="room-card-desc" style="margin-block-start: 0.75rem;">&ldquo;<c:out value="${rv.comment}"/>&rdquo;</p>
                    </article>
                </c:forEach>
            </div>
        </c:if>
    </main>

    <dialog id="roomDetailDialog" class="room-modal" closedby="any" aria-labelledby="modal-room-title">
        <div class="modal-header">
            <div>
                <h1 id="modal-room-title">Room Details</h1>
                <div id="modal-room-subtitle" style="font-size: 0.875rem; opacity: 0.85;"></div>
            </div>
            <form method="dialog">
                <button class="btn btn-outline-light" type="submit" aria-label="Close room details">&times; Close</button>
            </form>
        </div>
        <div class="modal-body">
            <img id="modal-room-image" class="room-media" src="" alt="Room preview"/>
            <div class="room-card-header" style="padding-block-end: 0.75rem;">
                <span id="modal-room-status" class="badge badge-READY">READY</span>
                <span id="modal-room-rate" class="price-total"></span>
            </div>
            <p id="modal-room-desc" class="room-card-desc" style="line-height: 1.6;"></p>
            <div>
                <div class="detail-item-label">Included Services &amp; Amenities</div>
                <div id="modal-room-amenities" class="amenities-list"></div>
            </div>
        </div>
        <div class="modal-footer">
            <form method="dialog">
                <button class="btn btn-primary btn-sm" type="submit">Close</button>
            </form>
            <button id="modal-book-btn" class="btn btn-gold btn-sm" type="button" autofocus>Check Availability for Dates</button>
        </div>
    </dialog>

    <a class="back-to-top" href="#top" aria-label="Back to top">&#8593; Top</a>

    <footer class="site-footer">
        <c:out value="${empty siteSettings.hotelName ? 'Grand Horizon Hotel' : siteSettings.hotelName}"/> &mdash; Guest Reservations &amp; Hospitality Operations
    </footer>

    <script>
        (() => {
            const dialog = document.getElementById('roomDetailDialog');
            if (!dialog) return;

            const titleEl = document.getElementById('modal-room-title');
            const subEl = document.getElementById('modal-room-subtitle');
            const imgEl = document.getElementById('modal-room-image');
            const rateEl = document.getElementById('modal-room-rate');
            const statusEl = document.getElementById('modal-room-status');
            const descEl = document.getElementById('modal-room-desc');
            const amenEl = document.getElementById('modal-room-amenities');
            const bookBtn = document.getElementById('modal-book-btn');

            document.querySelectorAll('.js-room-trigger').forEach((card) => {
                card.addEventListener('click', () => {
                    titleEl.textContent = card.dataset.title || '';
                    subEl.textContent = card.dataset.subtitle || '';
                    imgEl.src = card.dataset.image || '';
                    imgEl.alt = card.dataset.title || 'Room preview';
                    rateEl.textContent = card.dataset.rate || '';
                    descEl.textContent = card.dataset.desc || '';

                    const status = card.dataset.status || 'READY';
                    statusEl.textContent = status === 'CATEGORY' ? 'AVAILABLE TIER' : status;
                    statusEl.className = 'badge badge-' + (status === 'CATEGORY' ? 'CONFIRMED' : status);

                    amenEl.replaceChildren();
                    (card.dataset.amenities || '').split(',').forEach((item) => {
                        const text = item.trim();
                        if (!text) return;
                        const chip = document.createElement('span');
                        chip.className = 'amenity-chip';
                        chip.textContent = text;
                        amenEl.appendChild(chip);
                    });

                    dialog.showModal();
                });
            });

            bookBtn.addEventListener('click', () => {
                dialog.close();
                const searchInput = document.getElementById('search-from');
                document.getElementById('sec-search')?.scrollIntoView({ behavior: 'smooth' });
                if (searchInput) searchInput.focus({ preventScroll: true });
            });

            // Fallback light-dismiss for browsers without closedby="any"
            if (!('closedBy' in HTMLDialogElement.prototype)) {
                let pressedOutside = false;
                const isOutside = (e) => {
                    const r = dialog.getBoundingClientRect();
                    return e.clientX < r.left || e.clientX > r.right || e.clientY < r.top || e.clientY > r.bottom;
                };
                dialog.addEventListener('pointerdown', (e) => { pressedOutside = isOutside(e); });
                dialog.addEventListener('pointerup', (e) => { if (pressedOutside && isOutside(e)) dialog.close(); });
            }
        })();
    </script>
    <script defer src="${pageContext.request.contextPath}/assets/js/pms-ui.js"></script>
</body>
</html>
