/**
 * Grand Horizon Hotel — Shared PMS & Guest Interactive UI
 * Enhances: Collapsible Hybrid Sidebar / Mobile Swipe Drawer, ScrollSpy,
 * Sortable Tables, Live Search/Filter, Confirmation Modal, Hold Countdown,
 * Smart Date Guards, Dismissible Alerts, and Safe Auto-Refresh.
 */
(() => {
    'use strict';

    const STORAGE_KEY = 'gh_sidebar_collapsed';
    const desktopMq = window.matchMedia('(min-width: 1024px)');

    /* ----------------------------------------------------------------------
       1. Hybrid Collapsible Sidebar (Desktop) & Swipe Drawer (Mobile <1024px)
       ---------------------------------------------------------------------- */
    function initSidebar() {
        const sidebar = document.getElementById('pms-sidebar');
        const toggleBtn = document.getElementById('sidebar-toggle-btn');
        const closeBtn = document.getElementById('sidebar-close-btn');
        if (!sidebar || !toggleBtn) return;

        const scroller = sidebar.querySelector('.pms-sidebar-scroller');
        const sheet = sidebar.querySelector('.pms-sidebar-sheet');
        const topbar = document.querySelector('.dash-topbar');
        const main = document.querySelector('.dash-main');
        const footer = document.querySelector('.site-footer');

        const setPageInert = (inertState) => {
            if (topbar) topbar.inert = inertState;
            if (main) main.inert = inertState;
            if (footer) footer.inert = inertState;
        };

        const syncDesktopState = (collapsed) => {
            document.documentElement.classList.toggle('sidebar-collapsed', collapsed);
            toggleBtn.setAttribute('aria-expanded', String(!collapsed));
            try {
                sessionStorage.setItem(STORAGE_KEY, collapsed ? '1' : '0');
            } catch (_) { /* ignore storage restrictions */ }
        };

        const supportsPopover = typeof sidebar.showPopover === 'function';

        const openMobileDrawer = async () => {
            if (!scroller || !sheet) return;
            if (supportsPopover) {
                sidebar.showPopover();
            } else {
                sidebar.classList.add('is-fallback-open');
            }
            setPageInert(true);
            sidebar.setAttribute('aria-modal', 'true');
            toggleBtn.setAttribute('aria-expanded', 'true');

            if (!CSS.supports('scroll-initial-target', 'nearest')) {
                scroller.scrollTo({ left: scroller.offsetWidth, behavior: 'instant' });
                await new Promise((r) => requestAnimationFrame(() => requestAnimationFrame(r)));
            }
            scroller.scrollTo({ left: 0, behavior: 'auto' });
            if (closeBtn) closeBtn.focus({ preventScroll: true });
        };

        const closeMobileDrawer = () => {
            if (!scroller) return;
            scroller.scrollTo({ left: scroller.offsetWidth, behavior: 'auto' });
            if (!supportsPopover) {
                onMobileDrawerClosed();
            }
        };

        const onMobileDrawerClosed = () => {
            if (!sidebar.hasAttribute('aria-modal')) return;
            if (supportsPopover) {
                try { sidebar.hidePopover(); } catch (_) {}
            } else {
                sidebar.classList.remove('is-fallback-open');
            }
            setPageInert(false);
            sidebar.removeAttribute('aria-modal');
            toggleBtn.setAttribute('aria-expanded', 'false');
            toggleBtn.focus({ preventScroll: true });
        };

        // Backdrop scroll-driven fade fallback for browsers without animation-timeline
        if (scroller && sheet && !CSS.supports('animation-timeline: scroll()')) {
            scroller.addEventListener('scroll', () => {
                if (desktopMq.matches) return;
                const w = sheet.offsetWidth || 1;
                const ratio = Math.max(0, Math.min(1, 1 - scroller.scrollLeft / w));
                sidebar.style.setProperty('--drawer-backdrop', String(ratio));
            }, { passive: true });
        }

        // IntersectionObserver detects drawer open/close settle state on mobile
        if (scroller && sheet && 'IntersectionObserver' in window) {
            const visibleThreshold = 1 / Math.max(window.innerWidth, 320);
            const drawerObserver = new IntersectionObserver((entries) => {
                if (desktopMq.matches) return;
                const entry = entries.at(-1);
                if (!entry) return;
                if (entry.intersectionRatio < visibleThreshold) {
                    onMobileDrawerClosed();
                } else if (entry.intersectionRatio >= 0.99) {
                    toggleBtn.setAttribute('aria-expanded', 'true');
                }
            }, { root: sidebar, threshold: [visibleThreshold, 1] });
            drawerObserver.observe(sheet);
        }

        const applyViewportMode = () => {
            if (desktopMq.matches) {
                // Desktop: Sidebar mode (non-modal)
                if (supportsPopover && sidebar.matches(':popover-open')) {
                    try { sidebar.hidePopover(); } catch (_) {}
                }
                sidebar.classList.remove('is-fallback-open');
                sidebar.removeAttribute('popover');
                sidebar.removeAttribute('role');
                sidebar.removeAttribute('aria-modal');
                setPageInert(false);

                let collapsed = false;
                try {
                    collapsed = sessionStorage.getItem(STORAGE_KEY) === '1';
                } catch (_) {}
                syncDesktopState(collapsed);
            } else {
                // Mobile / Tablet: Top-layer swipe drawer mode
                document.documentElement.classList.remove('sidebar-collapsed');
                if (supportsPopover) {
                    sidebar.setAttribute('popover', 'manual');
                }
                sidebar.setAttribute('role', 'dialog');
                toggleBtn.setAttribute('aria-expanded', String(sidebar.hasAttribute('aria-modal')));
            }
        };

        toggleBtn.addEventListener('click', () => {
            if (desktopMq.matches) {
                const currentlyCollapsed = document.documentElement.classList.contains('sidebar-collapsed');
                syncDesktopState(!currentlyCollapsed);
            } else {
                if (sidebar.hasAttribute('aria-modal')) {
                    closeMobileDrawer();
                } else {
                    openMobileDrawer();
                }
            }
        });

        if (closeBtn) {
            closeBtn.addEventListener('click', () => {
                if (desktopMq.matches) {
                    syncDesktopState(true);
                } else {
                    closeMobileDrawer();
                }
            });
        }

        sidebar.addEventListener('click', (event) => {
            if (desktopMq.matches) return;
            if (sheet && !sheet.contains(event.target)) {
                closeMobileDrawer();
            }
        });

        // Close mobile drawer automatically when jumping to an in-page section
        sidebar.querySelectorAll('a[href^="#"]').forEach((link) => {
            link.addEventListener('click', () => {
                if (!desktopMq.matches && sidebar.hasAttribute('aria-modal')) {
                    closeMobileDrawer();
                }
            });
        });

        document.addEventListener('keydown', (event) => {
            if (event.key === 'Escape' && !desktopMq.matches && sidebar.hasAttribute('aria-modal')) {
                closeMobileDrawer();
            }
        });

        desktopMq.addEventListener('change', applyViewportMode);
        applyViewportMode();
    }

    /* ----------------------------------------------------------------------
       2. ScrollSpy for Sidebar Section Links (#sec-*)
       ---------------------------------------------------------------------- */
    function initScrollSpy() {
        const navLinks = [...document.querySelectorAll('.sidebar-section-link[href^="#"]')];
        if (!navLinks.length || !('IntersectionObserver' in window)) return;

        const map = new Map();
        navLinks.forEach((link) => {
            const id = link.getAttribute('href').slice(1);
            const target = document.getElementById(id);
            if (target) map.set(target, link);
        });
        if (!map.size) return;

        const observer = new IntersectionObserver((entries) => {
            entries.forEach((entry) => {
                if (entry.isIntersecting) {
                    navLinks.forEach((l) => l.classList.remove('is-active'));
                    const active = map.get(entry.target);
                    if (active) active.classList.add('is-active');
                }
            });
        }, { rootMargin: '-20% 0px -65% 0px', threshold: 0 });

        map.forEach((_, target) => observer.observe(target));
    }

    /* ----------------------------------------------------------------------
       3. Sortable Tables (Modern Web Guidance: command/commandfor + fallback)
       ---------------------------------------------------------------------- */
    function initSortableTables() {
        const collator = new Intl.Collator(undefined, { numeric: true, sensitivity: 'base' });
        const supportsInvoker = 'commandForElement' in HTMLButtonElement.prototype;

        document.querySelectorAll('table.js-sortable').forEach((table) => {
            const tbody = table.tBodies[0];
            if (!tbody || !table.tHead) return;

            let statusEl = document.getElementById(table.dataset.statusId || '');
            if (!statusEl) {
                statusEl = document.createElement('div');
                statusEl.className = 'sr-only';
                statusEl.setAttribute('role', 'status');
                table.parentNode.insertBefore(statusEl, table);
            }

            const sortBy = (button) => {
                const th = button.closest('th');
                if (!th) return;
                const direction = th.getAttribute('aria-sort') === 'ascending' ? 'descending' : 'ascending';

                for (const header of table.tHead.rows[0].cells) {
                    header.removeAttribute('aria-sort');
                }
                th.setAttribute('aria-sort', direction);

                const colIndex = th.cellIndex;
                const type = th.dataset.type || 'text';
                const factor = direction === 'ascending' ? 1 : -1;

                const getValue = (row) => {
                    const cell = row.cells[colIndex];
                    if (!cell) return '';
                    return cell.dataset.value ?? cell.textContent.trim();
                };

                const rows = [...tbody.rows];
                rows.sort((a, b) => {
                    const va = getValue(a);
                    const vb = getValue(b);
                    if (type === 'number') {
                        const na = parseFloat(String(va).replace(/[^\d.-]/g, '')) || 0;
                        const nb = parseFloat(String(vb).replace(/[^\d.-]/g, '')) || 0;
                        return factor * (na - nb);
                    }
                    return factor * collator.compare(va, vb);
                });

                const applyOrder = () => {
                    for (const row of rows) {
                        if (typeof tbody.moveBefore === 'function') {
                            tbody.moveBefore(row, null);
                        } else {
                            tbody.appendChild(row);
                        }
                    }
                };

                if (typeof table.startViewTransition === 'function' && !window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
                    table.startViewTransition(applyOrder);
                } else {
                    applyOrder();
                }

                statusEl.textContent = `Sorted by ${button.textContent.trim()}, ${direction}, ${rows.length} rows`;
            };

            table.addEventListener('command', (event) => {
                if (event.command === '--sort' && event.source) {
                    sortBy(event.source);
                }
            });

            if (!supportsInvoker) {
                table.tHead.querySelectorAll('button[command="--sort"]').forEach((button) => {
                    button.addEventListener('click', () => sortBy(button));
                });
            }
        });
    }

    /* ----------------------------------------------------------------------
       4. Instant Table Search & Status Pill Filters
       ---------------------------------------------------------------------- */
    function initTableFilters() {
        document.querySelectorAll('.js-table-toolbar').forEach((toolbar) => {
            const tableId = toolbar.dataset.table;
            const table = document.getElementById(tableId);
            if (!table || !table.tBodies[0]) return;

            const tbody = table.tBodies[0];
            const searchInput = toolbar.querySelector('.js-table-search');
            const statusPills = [...toolbar.querySelectorAll('.js-status-pill')];
            const counterEl = toolbar.querySelector('.js-table-count');
            let activeStatus = 'ALL';

            const applyFilter = () => {
                const query = (searchInput ? searchInput.value : '').trim().toLowerCase();
                const rows = [...tbody.rows].filter((r) => !r.classList.contains('empty-row'));
                let visible = 0;

                rows.forEach((row) => {
                    const rowText = row.textContent.toLowerCase();
                    const rowStatus = (row.dataset.status || '').toUpperCase();
                    const matchesText = !query || rowText.includes(query);
                    const matchesStatus = activeStatus === 'ALL' || rowStatus.includes(activeStatus);
                    const show = matchesText && matchesStatus;
                    row.hidden = !show;
                    if (show) visible++;
                });

                if (counterEl) {
                    counterEl.textContent = `${visible} of ${rows.length} shown`;
                }
            };

            if (searchInput) {
                searchInput.addEventListener('input', applyFilter);
            }

            statusPills.forEach((pill) => {
                pill.addEventListener('click', () => {
                    statusPills.forEach((p) => p.classList.remove('is-active'));
                    pill.classList.add('is-active');
                    activeStatus = (pill.dataset.filterStatus || 'ALL').toUpperCase();
                    applyFilter();
                });
            });

            applyFilter();
        });
    }

    /* ----------------------------------------------------------------------
       5. Room Rack / Card Gallery Filter Pills
       ---------------------------------------------------------------------- */
    function initItemFilters() {
        document.querySelectorAll('.js-item-filter-bar').forEach((bar) => {
            const container = document.getElementById(bar.dataset.target);
            if (!container) return;
            const items = [...container.querySelectorAll('[data-filter-tags]')];
            const buttons = [...bar.querySelectorAll('[data-filter-value]')];
            const counter = bar.querySelector('.js-filter-count');

            const runFilter = (val) => {
                let shown = 0;
                items.forEach((item) => {
                    const tags = (item.dataset.filterTags || '').toLowerCase();
                    const match = val === 'all' || tags.split(',').map((s) => s.trim()).includes(val);
                    item.hidden = !match;
                    if (match) shown++;
                });
                if (counter) {
                    counter.textContent = `${shown} of ${items.length}`;
                }
            };

            buttons.forEach((btn) => {
                btn.addEventListener('click', () => {
                    buttons.forEach((b) => b.classList.remove('is-active'));
                    btn.classList.add('is-active');
                    runFilter((btn.dataset.filterValue || 'all').toLowerCase());
                });
            });

            runFilter('all');
        });
    }

    /* ----------------------------------------------------------------------
       6. Confirmation Dialog for Destructive Actions (data-confirm)
       ---------------------------------------------------------------------- */
    function initConfirmDialog() {
        const dialog = document.getElementById('confirmActionDialog');
        if (!dialog) return;

        const msgEl = document.getElementById('confirm-dialog-message');
        const proceedBtn = document.getElementById('confirm-dialog-proceed');
        let pendingForm = null;

        document.addEventListener('submit', (event) => {
            const form = event.target;
            if (!(form instanceof HTMLFormElement)) return;
            const submitter = event.submitter;
            const confirmMsg = (submitter && submitter.dataset.confirm) || form.dataset.confirm;
            if (!confirmMsg || form.dataset.confirmed === 'true') return;

            event.preventDefault();
            pendingForm = form;
            if (msgEl) msgEl.textContent = confirmMsg;
            dialog.showModal();
        });

        if (proceedBtn) {
            proceedBtn.addEventListener('click', () => {
                if (!pendingForm) return;
                pendingForm.dataset.confirmed = 'true';
                const targetForm = pendingForm;
                pendingForm = null;
                dialog.close();
                targetForm.requestSubmit();
            });
        }

        dialog.addEventListener('close', () => {
            pendingForm = null;
        });

        if (!('closedBy' in HTMLDialogElement.prototype)) {
            let pressedOutside = false;
            const isOutside = (e) => {
                const r = dialog.getBoundingClientRect();
                return e.clientX < r.left || e.clientX > r.right || e.clientY < r.top || e.clientY > r.bottom;
            };
            dialog.addEventListener('pointerdown', (e) => { pressedOutside = isOutside(e); });
            dialog.addEventListener('pointerup', (e) => { if (pressedOutside && isOutside(e)) dialog.close(); });
        }
    }

    /* ----------------------------------------------------------------------
       7. Live Hold Countdown & Human-Friendly Timestamp Formatting
       ---------------------------------------------------------------------- */
    function initTimeAndCountdowns() {
        const dtf = new Intl.DateTimeFormat(undefined, {
            dateStyle: 'medium',
            timeStyle: 'short'
        });

        document.querySelectorAll('.js-format-dt').forEach((el) => {
            const raw = (el.getAttribute('datetime') || el.textContent || '').trim();
            if (!raw) return;
            const parsed = new Date(raw);
            if (!Number.isNaN(parsed.getTime())) {
                el.textContent = dtf.format(parsed);
            }
        });

        const countdowns = [...document.querySelectorAll('.js-countdown')];
        if (countdowns.length) {
            const tick = () => {
                const now = Date.now();
                countdowns.forEach((el) => {
                    const targetRaw = el.dataset.expires || el.getAttribute('datetime');
                    if (!targetRaw) return;
                    const target = new Date(targetRaw).getTime();
                    if (Number.isNaN(target)) return;
                    const diffSec = Math.floor((target - now) / 1000);
                    if (diffSec <= 0) {
                        el.textContent = 'Hold expired — awaiting cleanup';
                        el.classList.add('is-expired');
                    } else {
                        const mins = Math.floor(diffSec / 60);
                        const secs = diffSec % 60;
                        el.textContent = `${mins}m ${String(secs).padStart(2, '0')}s remaining`;
                    }
                });
            };
            tick();
            setInterval(tick, 1000);
        }

        // Live PMS Header Clock
        const clockEl = document.getElementById('pms-live-clock');
        if (clockEl) {
            const clockFmt = new Intl.DateTimeFormat(undefined, {
                weekday: 'short',
                hour: '2-digit',
                minute: '2-digit'
            });
            const updateClock = () => { clockEl.textContent = clockFmt.format(new Date()); };
            updateClock();
            setInterval(updateClock, 30000);
        }
    }

    /* ----------------------------------------------------------------------
       8. Dismissible Flash Banners, Smart Date Guard & Card Formatting
       ---------------------------------------------------------------------- */
    function initExtras() {
        // Dismissible alerts
        document.querySelectorAll('.alert').forEach((alertBox) => {
            if (alertBox.querySelector('.alert-close') || alertBox.dataset.static === 'true') return;
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'alert-close';
            btn.setAttribute('aria-label', 'Dismiss notification');
            btn.textContent = '\u00D7';
            btn.addEventListener('click', () => alertBox.remove());
            alertBox.appendChild(btn);
        });

        // Smart Check-in / Check-out date guard & night preview
        const fromInput = document.getElementById('search-from');
        const toInput = document.getElementById('search-to');
        const nightsPreview = document.getElementById('search-nights-preview');
        if (fromInput && toInput) {
            const syncDates = () => {
                if (!fromInput.value) return;
                const d1 = new Date(fromInput.value + 'T00:00:00');
                if (Number.isNaN(d1.getTime())) return;
                const nextDay = new Date(d1);
                nextDay.setDate(nextDay.getDate() + 1);
                const nextIso = nextDay.toISOString().slice(0, 10);
                toInput.min = nextIso;
                if (!toInput.value || toInput.value <= fromInput.value) {
                    toInput.value = nextIso;
                }
                if (nightsPreview && toInput.value) {
                    const d2 = new Date(toInput.value + 'T00:00:00');
                    const nights = Math.round((d2 - d1) / 86400000);
                    nightsPreview.textContent = nights > 0 ? `${nights} night(s) selected` : '';
                }
            };
            fromInput.addEventListener('change', syncDates);
            toInput.addEventListener('change', syncDates);
            syncDates();
        }

        // Card input spacing & payment method toggle (reservation.jsp)
        const payMethod = document.getElementById('pay-method');
        const payCard = document.getElementById('pay-card');
        if (payMethod && payCard) {
            const syncMethod = () => {
                const isCard = payMethod.value === 'CARD';
                payCard.disabled = !isCard;
                payCard.placeholder = isCard ? '4242 4242 4242 4242' : 'Not required for bank transfer';
            };
            payMethod.addEventListener('change', syncMethod);
            payCard.addEventListener('input', () => {
                const digits = payCard.value.replace(/\D/g, '').slice(0, 16);
                payCard.value = digits.replace(/(.{4})/g, '$1 ').trim();
            });
            syncMethod();
        }

        // Print Folio button
        document.querySelectorAll('.js-print-folio').forEach((btn) => {
            btn.addEventListener('click', () => window.print());
        });
    }

    document.addEventListener('DOMContentLoaded', () => {
        initSidebar();
        initScrollSpy();
        initSortableTables();
        initTableFilters();
        initItemFilters();
        initConfirmDialog();
        initTimeAndCountdowns();
        initExtras();
    });
})();
