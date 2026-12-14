/* ==========================================================================
   Global Classroom — Vanilla JS UI Interactions (Zero Dependencies)
   ========================================================================== */

(function () {
  'use strict';

  function showToast(message) {
    let toast = document.getElementById('gc-toast');
    if (!toast) {
      toast = document.createElement('div');
      toast.id = 'gc-toast';
      toast.className = 'toast';
      document.body.appendChild(toast);
    }
    toast.textContent = message;
    toast.classList.add('is-visible');
    clearTimeout(toast._timer);
    toast._timer = setTimeout(function () {
      toast.classList.remove('is-visible');
    }, 2400);
  }

  /* 1. Mobile Sidebar Drawer Toggle */
  const menuBtn = document.getElementById('mobileMenuBtn');
  const sidebar = document.getElementById('appSidebar');
  const scrim = document.getElementById('sidebarScrim');

  function toggleSidebar(open) {
    if (!sidebar || !scrim) return;
    sidebar.classList.toggle('is-open', open);
    scrim.classList.toggle('is-open', open);
  }

  if (menuBtn) {
    menuBtn.addEventListener('click', function () {
      toggleSidebar(!sidebar.classList.contains('is-open'));
    });
  }
  if (scrim) {
    scrim.addEventListener('click', function () {
      toggleSidebar(false);
    });
  }

  /* 2. Copy-to-Clipboard Buttons ([data-copy]) */
  document.addEventListener('click', function (e) {
    const btn = e.target.closest('[data-copy]');
    if (!btn) return;
    const text = btn.getAttribute('data-copy');
    if (navigator.clipboard && text) {
      navigator.clipboard.writeText(text).then(function () {
        showToast('Copied: ' + text);
      });
    }
  });

  /* 3. Password Visibility Toggles ([data-toggle-password]) */
  document.addEventListener('click', function (e) {
    const btn = e.target.closest('[data-toggle-password]');
    if (!btn) return;
    const input = document.getElementById(btn.getAttribute('data-toggle-password'));
    if (!input) return;
    const isPassword = input.type === 'password';
    input.type = isPassword ? 'text' : 'password';
    const icon = btn.querySelector('.material-symbols-outlined');
    if (icon) icon.textContent = isPassword ? 'visibility_off' : 'visibility';
  });

  /* 4. Explore Classrooms Client-Side Filter, Sort & Pagination (30 per page) */
  const exploreGrid = document.getElementById('classrooms-grid');
  if (exploreGrid) {
    const categoryBtns = document.querySelectorAll('[data-filter-category]');
    const pricingBtns = document.querySelectorAll('[data-filter-pricing]');
    const sortSelect = document.getElementById('sort-select');
    const countLabel = document.getElementById('classroom-count-label');
    const paginationBar = document.getElementById('explore-pagination');
    const pageInfoEl = document.getElementById('explore-page-info');
    const pageButtonsEl = document.getElementById('explore-page-buttons');
    const cards = Array.from(exploreGrid.querySelectorAll('.course-card'));
    const pageSize = parseInt(exploreGrid.getAttribute('data-page-size') || '30', 10) || 30;

    let activeCategory = 'All';
    let activePricing = 'All';
    const urlParams = new URLSearchParams(window.location.search);
    let currentPage = Math.max(1, parseInt(urlParams.get('page') || '1', 10) || 1);

    function syncUrlPage(page) {
      try {
        const u = new URL(window.location.href);
        if (page > 1) {
          u.searchParams.set('page', String(page));
        } else {
          u.searchParams.delete('page');
        }
        window.history.replaceState({}, '', u.toString());
      } catch (err) {}
    }

    function renderPagination(totalItems, totalPages, startIdx, endIdx) {
      if (!paginationBar || !pageButtonsEl || !pageInfoEl) return;
      if (totalItems === 0) {
        paginationBar.classList.add('is-hidden');
        return;
      }
      paginationBar.classList.remove('is-hidden');
      pageInfoEl.textContent = 'Showing ' + (startIdx + 1) + '–' + endIdx + ' of ' + totalItems
        + ' classroom' + (totalItems === 1 ? '' : 's')
        + ' • Page ' + currentPage + ' of ' + totalPages + ' (' + pageSize + ' per page)';

      pageButtonsEl.innerHTML = '';

      function makeBtn(label, targetPage, disabled, active) {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'btn btn-sm ' + (active ? 'btn-primary' : 'btn-secondary');
        b.textContent = label;
        b.disabled = !!disabled;
        if (!disabled && !active) {
          b.addEventListener('click', function () {
            currentPage = targetPage;
            applyExploreFilters(false);
            window.scrollTo({ top: 0, behavior: 'smooth' });
          });
        }
        pageButtonsEl.appendChild(b);
      }

      makeBtn('Prev', currentPage - 1, currentPage <= 1, false);

      let startP = Math.max(1, currentPage - 2);
      let endP = Math.min(totalPages, currentPage + 2);
      if (startP > 1) {
        makeBtn('1', 1, false, currentPage === 1);
        if (startP > 2) {
          const dots = document.createElement('span');
          dots.className = 'body-sm text-muted';
          dots.textContent = '...';
          pageButtonsEl.appendChild(dots);
        }
      }
      for (let p = startP; p <= endP; p++) {
        makeBtn(String(p), p, false, p === currentPage);
      }
      if (endP < totalPages) {
        if (endP < totalPages - 1) {
          const dots = document.createElement('span');
          dots.className = 'body-sm text-muted';
          dots.textContent = '...';
          pageButtonsEl.appendChild(dots);
        }
        makeBtn(String(totalPages), totalPages, false, currentPage === totalPages);
      }

      makeBtn('Next', currentPage + 1, currentPage >= totalPages, false);
    }

    function applyExploreFilters(resetPage) {
      if (resetPage) currentPage = 1;
      const matched = [];
      cards.forEach(function (card) {
        const matchCat = activeCategory === 'All' || card.dataset.category === activeCategory;
        const matchPrice = activePricing === 'All' || card.dataset.pricing === activePricing;
        if (matchCat && matchPrice) {
          matched.push(card);
        } else {
          card.classList.add('is-hidden');
        }
      });

      if (sortSelect) {
        const mode = sortSelect.value;
        matched.sort(function (a, b) {
          if (mode === 'rating') return parseFloat(b.dataset.rating || 0) - parseFloat(a.dataset.rating || 0);
          if (mode === 'popular') return parseInt(b.dataset.students || 0, 10) - parseInt(a.dataset.students || 0, 10);
          return parseInt(b.dataset.newest || 0, 10) - parseInt(a.dataset.newest || 0, 10);
        });
        matched.forEach(function (card) { exploreGrid.appendChild(card); });
      }

      const totalItems = matched.length;
      const totalPages = Math.max(1, Math.ceil(totalItems / pageSize));
      if (currentPage > totalPages) currentPage = totalPages;
      const startIdx = (currentPage - 1) * pageSize;
      const endIdx = Math.min(totalItems, startIdx + pageSize);

      matched.forEach(function (card, idx) {
        if (idx >= startIdx && idx < endIdx) {
          card.classList.remove('is-hidden');
        } else {
          card.classList.add('is-hidden');
        }
      });

      if (countLabel) {
        countLabel.textContent = 'Showing ' + totalItems + ' public classroom' + (totalItems === 1 ? '' : 's');
      }
      syncUrlPage(currentPage);
      renderPagination(totalItems, totalPages, startIdx, endIdx);
    }

    categoryBtns.forEach(function (btn) {
      btn.addEventListener('click', function () {
        activeCategory = btn.getAttribute('data-filter-category');
        categoryBtns.forEach(function (b) { b.classList.remove('is-active'); });
        btn.classList.add('is-active');
        applyExploreFilters(true);
      });
    });

    pricingBtns.forEach(function (btn) {
      btn.addEventListener('click', function () {
        activePricing = btn.getAttribute('data-filter-pricing');
        pricingBtns.forEach(function (b) { b.classList.remove('is-active'); });
        btn.classList.add('is-active');
        applyExploreFilters(true);
      });
    });

    if (sortSelect) sortSelect.addEventListener('change', function () { applyExploreFilters(true); });
    applyExploreFilters(false);
  }

  /* 5. Join with Class Code Input State */
  const classCodeInput = document.getElementById('classCodeInput');
  if (classCodeInput) {
    const counter = document.getElementById('charCounter');
    const formatStatus = document.getElementById('formatStatus');
    const joinBtn = document.getElementById('joinRoomBtn');
    const clearBtn = document.getElementById('clearCodeBtn');

    function updateCodeState() {
      const val = classCodeInput.value.trim().toUpperCase();
      classCodeInput.value = val;
      if (counter) counter.textContent = val.length + ' / 12 CHARS';
      const valid = val.length >= 6;
      if (joinBtn) joinBtn.disabled = !valid;
      if (formatStatus) {
        formatStatus.innerHTML = valid
          ? '<span class="material-symbols-outlined icon-xs">check_circle</span> Code Verified'
          : '<span class="material-symbols-outlined icon-xs">pending</span> Minimum 6 Characters';
        formatStatus.className = valid ? 'label-sm text-secondary row' : 'label-sm text-muted row';
      }
    }

    classCodeInput.addEventListener('input', updateCodeState);
    updateCodeState();

    if (clearBtn) {
      clearBtn.addEventListener('click', function () {
        classCodeInput.value = '';
        classCodeInput.focus();
        updateCodeState();
      });
    }
  }

  /* 6. Payment Method Tabs (Paid Enrollment Modal - KBZPay / WavePay / AYA Pay / Card) */
  const paymentTabs = document.querySelectorAll('[data-payment-tab]');
  if (paymentTabs.length) {
    const cardFields = document.getElementById('cardFieldsContainer');
    const walletFields = document.getElementById('walletFieldsContainer');
    const walletAccountName = document.getElementById('walletAccountName');
    const paymentReference = document.getElementById('paymentReference');
    const cardholderName = document.getElementById('cardholderName');
    const cardNumber = document.getElementById('cardNumber');
    const paymentMethodInput = document.getElementById('paymentMethodInput');
    paymentTabs.forEach(function (tab) {
      tab.addEventListener('click', function () {
        const method = tab.getAttribute('data-payment-tab');
        paymentTabs.forEach(function (t) { t.classList.remove('is-active'); });
        tab.classList.add('is-active');
        if (paymentMethodInput) paymentMethodInput.value = method;
        const isCard = method === 'CARD';
        if (cardFields) cardFields.classList.toggle('is-hidden', !isCard);
        if (walletFields) walletFields.classList.toggle('is-hidden', isCard);
        if (walletAccountName) walletAccountName.required = !isCard;
        if (paymentReference) paymentReference.required = !isCard;
        if (cardholderName) cardholderName.required = isCard;
        if (cardNumber) cardNumber.required = isCard;
      });
    });
    if (paymentReference) {
      paymentReference.addEventListener('input', function () {
        paymentReference.value = paymentReference.value.replace(/[^0-9]/g, '').slice(0, 6);
      });
    }
  }

  /* 7. Create Classroom & Settings Live Title & MMK Pricing Sync */
  const titleInput = document.getElementById('classroom-title');
  const titleCounter = document.getElementById('title-char-counter');
  const previewTitle = document.getElementById('preview-title');
  const categorySelect = document.getElementById('category-select');
  const previewCategory = document.getElementById('preview-category');
  const pricingRadios = document.querySelectorAll('input[name="pricingType"]');
  const tuitionFeeGroup = document.getElementById('tuitionFeeGroup');
  const feeInput = document.getElementById('fee-input');
  const previewPriceBadge = document.getElementById('preview-price-badge');
  const previewCtaBtn = document.getElementById('preview-cta-btn');
  const pricingFreeCard = document.getElementById('pricingFreeCard');
  const pricingPaidCard = document.getElementById('pricingPaidCard');

  if (titleInput) {
    function syncTitle() {
      const val = titleInput.value;
      if (titleCounter) titleCounter.textContent = val.length + ' / 80';
      if (previewTitle) previewTitle.textContent = val || 'Untitled Classroom';
    }
    titleInput.addEventListener('input', syncTitle);
    syncTitle();
  }

  if (categorySelect && previewCategory) {
    categorySelect.addEventListener('change', function () {
      previewCategory.textContent = categorySelect.value;
    });
  }

  const coverFileInput = document.getElementById('cover-file-input');
  const previewCoverImg = document.getElementById('preview-cover-img');
  const previewThumbIcon = document.getElementById('preview-thumb-icon');
  if (coverFileInput && previewCoverImg) {
    coverFileInput.addEventListener('change', function () {
      const f = coverFileInput.files && coverFileInput.files[0];
      if (f && f.type && f.type.indexOf('image/') === 0) {
        const reader = new FileReader();
        reader.onload = function (ev) {
          previewCoverImg.src = ev.target.result;
          previewCoverImg.classList.remove('is-hidden');
          if (previewThumbIcon) previewThumbIcon.classList.add('is-hidden');
        };
        reader.readAsDataURL(f);
      } else {
        previewCoverImg.classList.add('is-hidden');
        if (previewThumbIcon) previewThumbIcon.classList.remove('is-hidden');
      }
    });
  }

  if (pricingRadios.length) {
    function formatMmk(val) {
      const num = parseInt(val || '0', 10);
      return isNaN(num) || num <= 0 ? '0 MMK' : num.toLocaleString('en-US') + ' MMK';
    }

    function syncCreatePricing() {
      const selected = document.querySelector('input[name="pricingType"]:checked');
      const isPaid = selected && selected.value === 'PAID';
      if (tuitionFeeGroup) tuitionFeeGroup.classList.toggle('is-hidden', !isPaid);
      if (pricingFreeCard) pricingFreeCard.classList.toggle('is-selected', !isPaid);
      if (pricingPaidCard) pricingPaidCard.classList.toggle('is-selected', isPaid);
      if (feeInput) feeInput.required = isPaid;

      if (previewPriceBadge) {
        if (isPaid) {
          const formatted = formatMmk(feeInput ? feeInput.value : 0);
          previewPriceBadge.textContent = formatted;
          previewPriceBadge.className = 'badge badge-primary-solid course-thumb-tr';
          if (previewCtaBtn) previewCtaBtn.textContent = 'View & Buy (' + formatted + ')';
        } else {
          previewPriceBadge.textContent = 'Free';
          previewPriceBadge.className = 'badge badge-secondary-solid course-thumb-tr';
          if (previewCtaBtn) previewCtaBtn.textContent = 'View & Enroll';
        }
      }
    }

    pricingRadios.forEach(function (r) {
      r.addEventListener('change', syncCreatePricing);
    });
    if (feeInput) {
      feeInput.addEventListener('input', syncCreatePricing);
    }
    syncCreatePricing();
  }

  // Visibility option-card highlight toggle on Create Classroom
  const visibilityRadios = document.querySelectorAll('input[name="visibility"]');
  if (visibilityRadios.length) {
    visibilityRadios.forEach(function (r) {
      r.addEventListener('change', function () {
        visibilityRadios.forEach(function (other) {
          const card = other.closest('.option-card');
          if (card) card.classList.toggle('is-selected', other.checked);
        });
      });
    });
  }

  // Classroom Settings Free/Paid toggle & Requirement toggle
  const settingsPricingSelect = document.getElementById('clsPricingTypeSelect');
  const settingsFeeInput = document.getElementById('clsTuitionFeeInput');
  if (settingsPricingSelect && settingsFeeInput) {
    function syncSettingsPricing() {
      const isPaid = settingsPricingSelect.value === 'PAID';
      settingsFeeInput.disabled = !isPaid;
      settingsFeeInput.style.opacity = isPaid ? '1' : '0.5';
    }
    settingsPricingSelect.addEventListener('change', syncSettingsPricing);
    syncSettingsPricing();
  }

  function wireRequirementToggle(toggleId, groupId, textareaId) {
    const toggle = document.getElementById(toggleId);
    const group = document.getElementById(groupId);
    const textarea = document.getElementById(textareaId);
    if (!toggle || !group) return;
    function syncReq() {
      group.classList.toggle('is-hidden', !toggle.checked);
      if (textarea) textarea.required = toggle.checked;
    }
    toggle.addEventListener('change', syncReq);
    syncReq();
  }
  wireRequirementToggle('createRequirementToggle', 'createRequirementDescGroup', 'req-desc-textarea');
  wireRequirementToggle('settingsRequirementToggle', 'settingsRequirementDescGroup', 'settingsReqDescInput');

  /* 8. Student Workspace Module Accordion & Toggle All */
  document.addEventListener('click', function (e) {
    const header = e.target.closest('[data-module-toggle]');
    if (header) {
      const targetId = header.getAttribute('data-module-toggle');
      const panel = document.getElementById(targetId);
      if (panel) {
        const hidden = panel.classList.toggle('is-hidden');
        const chevron = header.querySelector('.module-chevron');
        if (chevron) chevron.textContent = hidden ? 'expand_more' : 'expand_less';
      }
      return;
    }

    const toggleAllBtn = e.target.closest('#toggleAllModulesBtn');
    if (toggleAllBtn) {
      const panels = document.querySelectorAll('.module-lessons');
      const anyHidden = Array.from(panels).some(function (p) { return p.classList.contains('is-hidden'); });
      panels.forEach(function (p) { p.classList.toggle('is-hidden', !anyHidden); });
    }
  });

  /* 9. 6-Digit Email OTP Input Auto-Advance, Paste & Countdown Timer */
  const otpInputs = Array.from(document.querySelectorAll('.otp-digit-input'));
  const otpHidden = document.getElementById('otpCodeHidden');
  const otpSubmitBtn = document.getElementById('verifyOtpBtn');

  if (otpInputs.length) {
    function syncOtpValue() {
      const code = otpInputs.map(function (el) { return el.value.trim(); }).join('');
      if (otpHidden) otpHidden.value = code;
      if (otpSubmitBtn) otpSubmitBtn.disabled = code.length < otpInputs.length;
    }

    otpInputs.forEach(function (input, idx) {
      input.addEventListener('input', function (e) {
        const clean = e.target.value.replace(/[^0-9]/g, '');
        e.target.value = clean ? clean.charAt(clean.length - 1) : '';
        syncOtpValue();
        if (e.target.value && idx < otpInputs.length - 1) {
          otpInputs[idx + 1].focus();
        }
      });

      input.addEventListener('keydown', function (e) {
        if (e.key === 'Backspace' && !input.value && idx > 0) {
          otpInputs[idx - 1].focus();
        }
      });

      input.addEventListener('paste', function (e) {
        e.preventDefault();
        const pasted = (e.clipboardData || window.clipboardData).getData('text').replace(/[^0-9]/g, '');
        if (!pasted) return;
        for (let i = 0; i < otpInputs.length; i++) {
          otpInputs[i].value = pasted.charAt(i) || '';
        }
        syncOtpValue();
        const focusIdx = Math.min(pasted.length, otpInputs.length - 1);
        otpInputs[focusIdx].focus();
      });
    });

    syncOtpValue();
  }

  const countdownEl = document.getElementById('otpCountdown');
  const resendBtn = document.getElementById('resendOtpBtn');
  if (countdownEl) {
    let remaining = parseInt(countdownEl.getAttribute('data-seconds') || '60', 10);
    const timer = setInterval(function () {
      remaining--;
      if (remaining <= 0) {
        clearInterval(timer);
        countdownEl.textContent = 'Ready to resend';
        if (resendBtn) resendBtn.disabled = false;
      } else {
        const secs = remaining < 10 ? '0' + remaining : remaining;
        countdownEl.textContent = '00:' + secs;
      }
    }, 1000);
  }

  /* 10. Create Classroom: Live Regenerate & Custom Class Code */
  const createCodeInput = document.getElementById('createClassCodeInput');
  const regenCreateBtn = document.getElementById('regenCreateCodeBtn');
  const copyCreateBtn = document.getElementById('copyCreateCodeBtn');
  if (createCodeInput) {
    const alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
    function generateClientCode() {
      let out = '';
      for (let i = 0; i < 6; i++) {
        out += alphabet.charAt(Math.floor(Math.random() * alphabet.length));
      }
      return out;
    }
    createCodeInput.addEventListener('input', function () {
      createCodeInput.value = createCodeInput.value.toUpperCase().replace(/[^A-Z0-9-]/g, '');
      if (copyCreateBtn) copyCreateBtn.setAttribute('data-copy', createCodeInput.value);
    });
    if (regenCreateBtn) {
      regenCreateBtn.addEventListener('click', function () {
        const next = generateClientCode();
        createCodeInput.value = next;
        if (copyCreateBtn) copyCreateBtn.setAttribute('data-copy', next);
        showToast('Generated new class code: ' + next);
      });
    }
  }

  /* 11. Image File Previews (Uploaded Attachments, File Inputs & Lightbox) */
  const IMAGE_EXT_REGEX = /\.(png|jpe?g|gif|webp|svg|bmp|avif)(\?.*)?$/i;

  function isImageUrl(url, fileType) {
    if (fileType && /^(PNG|JPG|JPEG|GIF|WEBP|SVG|BMP|AVIF)$/i.test(fileType.trim())) {
      return true;
    }
    return Boolean(url && IMAGE_EXT_REGEX.test(url));
  }

  function openImageLightbox(src, title) {
    if (!src) return;
    let backdrop = document.getElementById('gc-image-lightbox');
    if (backdrop) backdrop.remove();

    backdrop = document.createElement('div');
    backdrop.id = 'gc-image-lightbox';
    backdrop.className = 'image-lightbox-backdrop';

    const img = document.createElement('img');
    img.className = 'image-lightbox-img';
    img.src = src;
    img.alt = title || 'Image Preview';

    const bar = document.createElement('div');
    bar.className = 'image-lightbox-bar';

    const label = document.createElement('strong');
    label.className = 'label-md';
    label.textContent = title || 'Image Preview';

    const downloadLink = document.createElement('a');
    downloadLink.className = 'btn btn-primary btn-sm';
    downloadLink.href = src;
    downloadLink.setAttribute('download', title || 'image');
    downloadLink.target = '_blank';
    downloadLink.innerHTML = '<span class="material-symbols-outlined icon-xs">download</span><span>Download</span>';

    const closeBtn = document.createElement('button');
    closeBtn.type = 'button';
    closeBtn.className = 'btn btn-tonal btn-sm';
    closeBtn.innerHTML = '<span class="material-symbols-outlined icon-xs">close</span><span>Close</span>';
    closeBtn.addEventListener('click', function () { backdrop.remove(); });

    bar.appendChild(label);
    bar.appendChild(downloadLink);
    bar.appendChild(closeBtn);

    backdrop.appendChild(img);
    backdrop.appendChild(bar);

    backdrop.addEventListener('click', function (e) {
      if (e.target === backdrop) backdrop.remove();
    });

    document.body.appendChild(backdrop);
  }

  // Click handler for any rendered image thumbnail or preview button
  document.addEventListener('click', function (e) {
    const thumb = e.target.closest('.image-preview-thumb, [data-image-preview]');
    if (!thumb) return;
    e.preventDefault();
    const src = thumb.getAttribute('data-image-preview') || thumb.getAttribute('src');
    const title = thumb.getAttribute('data-image-title') || thumb.getAttribute('alt') || 'Image Preview';
    openImageLightbox(src, title);
  });

  // Live preview + Remove button whenever the user selects any file in <input type="file">
  document.querySelectorAll('input[type="file"]').forEach(function (input) {
    input.addEventListener('change', function () {
      let previewBox = input.parentElement.querySelector('.file-input-preview');
      if (previewBox) previewBox.remove();

      const file = input.files && input.files[0];
      if (!file) return;

      function buildRemoveBtn() {
        const removeBtn = document.createElement('button');
        removeBtn.type = 'button';
        removeBtn.className = 'btn btn-tonal btn-sm text-error';
        removeBtn.style.flexShrink = '0';
        removeBtn.title = 'Remove selected file';
        removeBtn.innerHTML = '<span class="material-symbols-outlined icon-xs">close</span><span>Remove</span>';
        removeBtn.addEventListener('click', function (ev) {
          ev.preventDefault();
          ev.stopPropagation();
          input.value = '';
          const existing = input.parentElement.querySelector('.file-input-preview');
          if (existing) existing.remove();
          input.dispatchEvent(new Event('change', { bubbles: true }));
        });
        return removeBtn;
      }

      const sizeKb = (file.size / 1024).toFixed(1);

      if (file.type && file.type.indexOf('image/') === 0) {
        const reader = new FileReader();
        reader.onload = function (ev) {
          const old = input.parentElement.querySelector('.file-input-preview');
          if (old) old.remove();

          previewBox = document.createElement('div');
          previewBox.className = 'file-input-preview';

          const thumb = document.createElement('img');
          thumb.src = ev.target.result;
          thumb.alt = file.name;
          thumb.title = 'Click to enlarge preview';
          thumb.setAttribute('data-image-preview', ev.target.result);
          thumb.setAttribute('data-image-title', file.name);

          const meta = document.createElement('div');
          meta.className = 'stack-xs';
          meta.style.flex = '1';
          meta.style.minWidth = '0';
          const nameEl = document.createElement('strong');
          nameEl.className = 'label-md truncate';
          nameEl.textContent = file.name;
          const infoEl = document.createElement('span');
          infoEl.className = 'body-sm text-muted';
          infoEl.textContent = 'Image Preview \u2022 ' + sizeKb + ' KB (Click thumbnail to zoom)';
          meta.appendChild(nameEl);
          meta.appendChild(infoEl);

          previewBox.appendChild(thumb);
          previewBox.appendChild(meta);
          previewBox.appendChild(buildRemoveBtn());
          input.insertAdjacentElement('afterend', previewBox);
        };
        reader.readAsDataURL(file);
      } else {
        previewBox = document.createElement('div');
        previewBox.className = 'file-input-preview';

        const iconBox = document.createElement('span');
        iconBox.className = 'icon-box icon-box-primary';
        iconBox.style.width = '40px';
        iconBox.style.height = '40px';
        iconBox.style.flexShrink = '0';
        iconBox.innerHTML = '<span class="material-symbols-outlined icon-sm">attach_file</span>';

        const meta = document.createElement('div');
        meta.className = 'stack-xs';
        meta.style.flex = '1';
        meta.style.minWidth = '0';
        const nameEl = document.createElement('strong');
        nameEl.className = 'label-md truncate';
        nameEl.textContent = file.name;
        const infoEl = document.createElement('span');
        infoEl.className = 'body-sm text-muted';
        infoEl.textContent = 'Selected File \u2022 ' + sizeKb + ' KB';
        meta.appendChild(nameEl);
        meta.appendChild(infoEl);

        previewBox.appendChild(iconBox);
        previewBox.appendChild(meta);
        previewBox.appendChild(buildRemoveBtn());
        input.insertAdjacentElement('afterend', previewBox);
      }
    });
  });

  // Auto-enhance any attachment container with [data-file-url] if it is an image
  document.querySelectorAll('[data-file-url]').forEach(function (el) {
    const url = el.getAttribute('data-file-url');
    const type = el.getAttribute('data-file-type');
    const name = el.getAttribute('data-file-name') || 'Attached Image';
    if (!isImageUrl(url, type)) return;

    const slot = el.querySelector('.js-image-preview-slot');
    if (slot && !slot.hasChildNodes()) {
      const wrap = document.createElement('div');
      wrap.className = 'image-preview-wrap';

      const img = document.createElement('img');
      img.className = 'image-preview-thumb';
      img.src = url;
      img.alt = name;
      img.setAttribute('data-image-preview', url);
      img.setAttribute('data-image-title', name);

      wrap.appendChild(img);
      slot.appendChild(wrap);
    }

    const previewBtn = el.querySelector('.js-image-preview-btn');
    if (previewBtn) {
      previewBtn.classList.remove('is-hidden');
      previewBtn.setAttribute('data-image-preview', url);
      previewBtn.setAttribute('data-image-title', name);
    }
  });

  /* 12. Auto-Hide Dropdown Header on Top Cursor Hover */
  const autoHideHeader = document.querySelector('.app-header-autohide');
  const headerHoverZone = document.getElementById('headerHoverZone');
  if (autoHideHeader) {
    let hideTimer = null;

    function showAutoHideHeader() {
      clearTimeout(hideTimer);
      autoHideHeader.classList.add('is-revealed');
    }

    function scheduleHideAutoHideHeader() {
      clearTimeout(hideTimer);
      hideTimer = setTimeout(function () {
        if (autoHideHeader.matches(':hover') || autoHideHeader.contains(document.activeElement)) {
          return;
        }
        autoHideHeader.classList.remove('is-revealed');
      }, 150);
    }

    if (headerHoverZone) {
      headerHoverZone.addEventListener('mouseenter', showAutoHideHeader);
      headerHoverZone.addEventListener('touchstart', showAutoHideHeader, { passive: true });
    }

    autoHideHeader.addEventListener('mouseenter', showAutoHideHeader);
    autoHideHeader.addEventListener('mouseleave', scheduleHideAutoHideHeader);
    autoHideHeader.addEventListener('focusout', function () {
      setTimeout(scheduleHideAutoHideHeader, 50);
    });

    document.addEventListener('mousemove', function (e) {
      const inHorizontalRange = window.innerWidth < 1024 || e.clientX >= 248;
      if (e.clientY <= 22 && inHorizontalRange) {
        showAutoHideHeader();
      } else if (autoHideHeader.classList.contains('is-revealed') && e.clientY > 82) {
        scheduleHideAutoHideHeader();
      }
    });

    document.addEventListener('mouseleave', scheduleHideAutoHideHeader);
  }

  /* 13. Leaderboard Client-Side Search & Filter */
  const leaderboardTable = document.getElementById('leaderboardTable');
  if (leaderboardTable) {
    const searchInput = document.getElementById('leaderboardSearchInput');
    const filterBtns = document.querySelectorAll('[data-leaderboard-filter]');
    const rows = Array.from(leaderboardTable.querySelectorAll('tbody tr[data-rank]'));
    let activeFilter = 'all';

    function applyLeaderboardFilters() {
      const query = searchInput ? searchInput.value.trim().toLowerCase() : '';
      rows.forEach(function (row) {
        const name = (row.getAttribute('data-name') || '').toLowerCase();
        const rank = parseInt(row.getAttribute('data-rank') || '9999', 10);
        const graded = parseInt(row.getAttribute('data-graded') || '0', 10);

        const matchesSearch = !query || name.indexOf(query) !== -1;
        let matchesTab = true;
        if (activeFilter === 'top10') matchesTab = rank <= 10;
        if (activeFilter === 'graded') matchesTab = graded > 0;

        row.classList.toggle('is-hidden', !(matchesSearch && matchesTab));
      });
    }

    if (searchInput) {
      searchInput.addEventListener('input', applyLeaderboardFilters);
    }

    filterBtns.forEach(function (btn) {
      btn.addEventListener('click', function () {
        activeFilter = btn.getAttribute('data-leaderboard-filter') || 'all';
        filterBtns.forEach(function (b) { b.classList.remove('is-active'); });
        btn.classList.add('is-active');
        applyLeaderboardFilters();
      });
    });
  }

  /* 14. Archive Page Client-Side Type & Search Filter */
  const archiveGrid = document.getElementById('archiveGrid');
  if (archiveGrid) {
    const archiveSearch = document.getElementById('archiveSearchInput');
    const archiveBtns = document.querySelectorAll('[data-archive-filter]');
    const archiveCards = Array.from(archiveGrid.querySelectorAll('[data-archive-type]'));
    let activeArchiveType = 'all';

    function applyArchiveFilters() {
      const q = archiveSearch ? archiveSearch.value.trim().toLowerCase() : '';
      archiveCards.forEach(function (card) {
        const type = card.getAttribute('data-archive-type') || '';
        const title = (card.getAttribute('data-archive-title') || '').toLowerCase();
        const matchType = activeArchiveType === 'all' || type === activeArchiveType;
        const matchQuery = !q || title.indexOf(q) !== -1;
        card.classList.toggle('is-hidden', !(matchType && matchQuery));
      });
    }

    if (archiveSearch) archiveSearch.addEventListener('input', applyArchiveFilters);
    archiveBtns.forEach(function (btn) {
      btn.addEventListener('click', function () {
        activeArchiveType = btn.getAttribute('data-archive-filter') || 'all';
        archiveBtns.forEach(function (b) { b.classList.remove('is-active'); });
        btn.classList.add('is-active');
        applyArchiveFilters();
      });
    });
  }

  /* 15. Classroom People & Assignments Live Search */
  const peopleSearch = document.getElementById('peopleSearchInput');
  if (peopleSearch) {
    const personRows = Array.from(document.querySelectorAll('.js-person-row'));
    peopleSearch.addEventListener('input', function () {
      const q = peopleSearch.value.trim().toLowerCase();
      personRows.forEach(function (row) {
        const txt = (row.getAttribute('data-person-search') || '').toLowerCase();
        row.classList.toggle('is-hidden', Boolean(q && txt.indexOf(q) === -1));
      });
    });
  }

  const asgSearch = document.getElementById('assignmentSearchInput');
  if (asgSearch) {
    const asgRows = Array.from(document.querySelectorAll('.js-assignment-row'));
    asgSearch.addEventListener('input', function () {
      const q = asgSearch.value.trim().toLowerCase();
      asgRows.forEach(function (row) {
        const txt = (row.getAttribute('data-assignment-search') || '').toLowerCase();
        row.classList.toggle('is-hidden', Boolean(q && txt.indexOf(q) === -1));
      });
    });
  }

  /* 15b. Multi-Select Promote Students to Teachers (Classroom People Page) */
  const promoteCheckboxes = Array.from(document.querySelectorAll('.js-promote-checkbox'));
  const selectAllPromote = document.getElementById('selectAllStudentsPromote');
  const batchPromoteBtn = document.getElementById('batchPromoteBtn');
  if (promoteCheckboxes.length && batchPromoteBtn) {
    function syncBatchPromoteState() {
      const checkedCount = promoteCheckboxes.filter(function (cb) { return cb.checked; }).length;
      batchPromoteBtn.disabled = checkedCount === 0;
      batchPromoteBtn.innerHTML =
        '<span class="material-symbols-outlined icon-xs">shield_person</span>' +
        '<span>Promote Selected (' + checkedCount + ') to Teacher</span>';
      if (selectAllPromote) {
        selectAllPromote.checked = checkedCount > 0 && checkedCount === promoteCheckboxes.length;
      }
    }
    promoteCheckboxes.forEach(function (cb) {
      cb.addEventListener('change', syncBatchPromoteState);
    });
    if (selectAllPromote) {
      selectAllPromote.addEventListener('change', function () {
        promoteCheckboxes.forEach(function (cb) { cb.checked = selectAllPromote.checked; });
        syncBatchPromoteState();
      });
    }
    syncBatchPromoteState();
  }

  /* 16. Popup Modals ([data-open-modal] / [data-close-modal]), Ban Modal, Decline Payment Modal, Report Post Modal & Live Classroom Tag Preview */
  document.addEventListener('click', function (e) {
    const reportPostBtn = e.target.closest('[data-report-post-id]');
    if (reportPostBtn) {
      const modal = document.getElementById('reportCommunityPostModal');
      const form = document.getElementById('reportCommunityPostForm');
      const title = document.getElementById('reportPostModalTitle');
      const postId = reportPostBtn.getAttribute('data-report-post-id');
      const postTitle = reportPostBtn.getAttribute('data-report-post-title') || '';
      if (modal && form) {
        const ctxMatch = window.location.pathname.match(/^(\/[^/]+)\/community/);
        const ctx = ctxMatch ? ctxMatch[1] : '';
        form.action = ctx + '/community/posts/' + postId + '/report';
        if (title) title.textContent = 'Report Post: ' + postTitle;
        modal.classList.remove('is-hidden');
      }
      return;
    }

    const declinePayBtn = e.target.closest('[data-decline-payment-id]');
    if (declinePayBtn) {
      const modal = document.getElementById('declinePaymentModal');
      const form = document.getElementById('declinePaymentForm');
      const title = document.getElementById('declinePayModalTitle');
      const sub = document.getElementById('declinePayModalSubtitle');
      const pid = declinePayBtn.getAttribute('data-decline-payment-id');
      const student = declinePayBtn.getAttribute('data-decline-payment-student') || '';
      const cls = declinePayBtn.getAttribute('data-decline-payment-classroom') || '';
      if (modal && form) {
        const ctxMatch = window.location.pathname.match(/^(\/[^/]+)\/control-hub/);
        const ctx = ctxMatch ? ctxMatch[1] : '';
        form.action = ctx + '/control-hub/payments/' + pid + '/decline';
        if (title) title.textContent = 'Decline Payment — ' + student;
        if (sub) sub.textContent = 'Classroom: ' + cls + '. Select the reason for declining this payment.';
        modal.classList.remove('is-hidden');
      }
      return;
    }

    const banBtn = e.target.closest('[data-ban-type]');
    if (banBtn) {
      const banModal = document.getElementById('banActionModal');
      const banForm = document.getElementById('banActionForm');
      const banTitle = document.getElementById('banModalTitle');
      const banSub = document.getElementById('banModalSubtitle');
      const type = banBtn.getAttribute('data-ban-type');
      const id = banBtn.getAttribute('data-ban-id');
      const name = banBtn.getAttribute('data-ban-name') || '';
      if (banModal && banForm) {
        const ctxMatch = window.location.pathname.match(/^(\/[^/]+)\/control-hub/);
        const ctx = ctxMatch ? ctxMatch[1] : '';
        banForm.action = ctx + '/control-hub/' + (type === 'classroom' ? 'classrooms/' : 'users/') + id + '/ban';
        if (banTitle) banTitle.textContent = (type === 'classroom' ? 'Ban Classroom: ' : 'Ban User: ') + name;
        if (banSub) banSub.textContent = 'Select or enter a ban reason and optional detail message for ' + name + '.';
        const reasonSel = document.getElementById('banReasonSelect');
        const customWrap = document.getElementById('banCustomReasonWrap');
        const customInp = document.getElementById('banCustomReasonInput');
        const msgInp = document.getElementById('banCustomMessageInput');
        if (reasonSel) reasonSel.selectedIndex = 0;
        if (customWrap) customWrap.classList.add('is-hidden');
        if (customInp) { customInp.value = ''; customInp.required = false; }
        if (msgInp) msgInp.value = '';
        banModal.classList.remove('is-hidden');
      }
      return;
    }

    const openBtn = e.target.closest('[data-open-modal]');
    if (openBtn) {
      const modal = document.getElementById(openBtn.getAttribute('data-open-modal'));
      if (modal) {
        modal.classList.remove('is-hidden');
        const firstInput = modal.querySelector('input[type="text"], textarea');
        if (firstInput) setTimeout(function () { firstInput.focus(); }, 40);
      }
      return;
    }

    const closeBtn = e.target.closest('[data-close-modal]');
    if (closeBtn) {
      const modal = document.getElementById(closeBtn.getAttribute('data-close-modal'));
      if (modal) modal.classList.add('is-hidden');
      return;
    }

    if (e.target.classList && e.target.classList.contains('modal-backdrop') && e.target.id) {
      e.target.classList.add('is-hidden');
    }
  });

  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') {
      document.querySelectorAll('.modal-backdrop[id]:not(.is-hidden)').forEach(function (m) {
        m.classList.add('is-hidden');
      });
    }
  });

  const tagSelect = document.getElementById('modalTaggedClassroomSelect');
  const liveTagBadge = document.getElementById('liveTaggedRoleBadge');
  if (tagSelect && liveTagBadge) {
    function syncLiveTagBadge() {
      const opt = tagSelect.options[tagSelect.selectedIndex];
      const name = opt ? opt.getAttribute('data-name') : '';
      const role = opt ? opt.getAttribute('data-role') : '';
      if (name && role) {
        liveTagBadge.classList.remove('is-hidden');
        liveTagBadge.innerHTML = '<span class="material-symbols-outlined icon-xs">sell</span> ' + name + ' &bull; <strong>' + role + '</strong>';
      } else {
        liveTagBadge.classList.add('is-hidden');
        liveTagBadge.textContent = '';
      }
    }
    tagSelect.addEventListener('change', syncLiveTagBadge);
    syncLiveTagBadge();
  }

  /* 17. OTP Trigger Buttons: Lock Click & Show Spinner on Submit */
  document.querySelectorAll('form').forEach(function (form) {
    if (!form.querySelector('[data-otp-loading]')) return;

    form.addEventListener('submit', function (e) {
      if (form.dataset.otpSubmitting === 'true') {
        e.preventDefault();
        return;
      }

      const btn = e.submitter || form.querySelector('[data-otp-loading]');
      if (!btn || !btn.hasAttribute('data-otp-loading')) return;

      const skipValidation = btn.hasAttribute('formnovalidate');
      if (!skipValidation && typeof form.checkValidity === 'function' && !form.checkValidity()) {
        return;
      }

      form.dataset.otpSubmitting = 'true';
      const loadingText = btn.getAttribute('data-otp-loading') || 'Sending...';
      btn.classList.add('is-loading');
      btn.setAttribute('aria-busy', 'true');
      btn.innerHTML = '<span class="btn-spinner" aria-hidden="true"></span><span>' + loadingText + '</span>';

      setTimeout(function () {
        form.querySelectorAll('[data-otp-loading]').forEach(function (otherBtn) {
          otherBtn.disabled = true;
        });
      }, 0);
    });
  });

  /* 18. Optional Enroll Limit & Enroll Duration Toggles + Presets */
  function bindToggleSwitch(checkboxId, targetId, requiredInputId) {
    const cb = document.getElementById(checkboxId);
    const group = document.getElementById(targetId);
    if (!cb || !group) return;
    function sync() {
      group.classList.toggle('is-hidden', !cb.checked);
      if (requiredInputId) {
        const inp = document.getElementById(requiredInputId);
        if (inp) inp.required = cb.checked;
      }
    }
    cb.addEventListener('change', sync);
    sync();
  }
  bindToggleSwitch('createEnrollLimitToggle', 'createEnrollLimitGroup', 'createMaxStudentsInput');
  bindToggleSwitch('createEnrollDurationToggle', 'createEnrollDurationGroup', 'createEnrollDeadlineInput');
  bindToggleSwitch('settingsEnrollLimitToggle', 'settingsEnrollLimitGroup', 'settingsMaxStudentsInput');
  bindToggleSwitch('settingsEnrollDurationToggle', 'settingsEnrollDurationGroup', 'settingsEnrollDeadlineInput');

  /* Prevent selecting past dates/times on [data-future-only] datetime-local inputs */
  function getLocalNowIso(extraMinutes) {
    const dt = new Date(Date.now() + (extraMinutes || 0) * 60 * 1000);
    const pad = function (n) { return n < 10 ? '0' + n : '' + n; };
    return dt.getFullYear() + '-' + pad(dt.getMonth() + 1) + '-' + pad(dt.getDate())
      + 'T' + pad(dt.getHours()) + ':' + pad(dt.getMinutes());
  }
  document.querySelectorAll('input[type="datetime-local"][data-future-only="true"]').forEach(function (inp) {
    function syncMin() {
      const minVal = getLocalNowIso(1);
      inp.min = minVal;
      if (inp.value && inp.value < minVal) {
        inp.setCustomValidity('Please choose a future date and time.');
      } else {
        inp.setCustomValidity('');
      }
    }
    inp.addEventListener('focus', syncMin);
    inp.addEventListener('input', syncMin);
    inp.addEventListener('change', function () {
      const minVal = getLocalNowIso(1);
      inp.min = minVal;
      if (inp.value && inp.value < minVal) {
        inp.value = minVal;
        showToast('Past date/time is not allowed — adjusted to upcoming time.');
      }
      inp.setCustomValidity('');
    });
    syncMin();
  });

  document.addEventListener('click', function (e) {
    const presetBtn = e.target.closest('[data-deadline-preset]');
    if (presetBtn) {
      const hours = parseInt(presetBtn.getAttribute('data-deadline-preset'), 10);
      const targetId = presetBtn.getAttribute('data-deadline-target');
      const input = document.getElementById(targetId);
      if (input && !isNaN(hours)) {
        const dt = new Date(Date.now() + hours * 3600 * 1000);
        const pad = function (n) { return n < 10 ? '0' + n : '' + n; };
        const localIso = dt.getFullYear() + '-' + pad(dt.getMonth() + 1) + '-' + pad(dt.getDate())
          + 'T' + pad(dt.getHours()) + ':' + pad(dt.getMinutes());
        input.value = localIso;
      }
      return;
    }

    const toggleBtn = e.target.closest('[data-toggle-target]');
    if (toggleBtn) {
      const target = document.getElementById(toggleBtn.getAttribute('data-toggle-target'));
      if (target) {
        target.classList.toggle('is-hidden');
        if (!target.classList.contains('is-hidden')) {
          const inp = target.querySelector('input[type="text"], textarea');
          if (inp) setTimeout(function () { inp.focus(); }, 40);
        }
      }
    }
  });

  /* 19. Live FOMO Enrollment Countdown Timers ([data-fomo-countdown]) */
  const fomoNodes = document.querySelectorAll('[data-fomo-countdown]');
  if (fomoNodes.length > 0) {
    function updateFomoCountdowns() {
      const now = Date.now();
      fomoNodes.forEach(function (el) {
        const raw = el.getAttribute('data-fomo-countdown');
        if (!raw) return;
        const targetTime = new Date(raw).getTime();
        if (isNaN(targetTime)) return;
        const prefix = el.getAttribute('data-countdown-prefix') || 'Hurry! Enrollment ends in ';
        const expiredMsg = el.getAttribute('data-countdown-expired') || 'Enrollment Closed';
        const diff = targetTime - now;
        if (diff <= 0) {
          el.textContent = expiredMsg;
          return;
        }
        const totalSec = Math.floor(diff / 1000);
        const days = Math.floor(totalSec / 86400);
        const hours = Math.floor((totalSec % 86400) / 3600);
        const mins = Math.floor((totalSec % 3600) / 60);
        const secs = totalSec % 60;
        const parts = [];
        if (days > 0) parts.push(days + 'd');
        parts.push((hours < 10 ? '0' : '') + hours + 'h');
        parts.push((mins < 10 ? '0' : '') + mins + 'm');
        parts.push((secs < 10 ? '0' : '') + secs + 's');
        el.textContent = prefix + parts.join(' ');
      });
    }
    updateFomoCountdowns();
    setInterval(updateFomoCountdowns, 1000);
  }

  (function initArchivedClassroomReadOnly() {
    const banner = document.getElementById('archivedReadOnlyBanner');
    if (!banner) return;
    const main = document.querySelector('main.app-main') || document.body;
    main.querySelectorAll('form').forEach(function (form) {
      const action = form.getAttribute('action') || '';
      if (action.endsWith('/restore') || (form.method && form.method.toLowerCase() === 'get')) {
        return;
      }
      form.classList.add('is-hidden');
      form.querySelectorAll('input, textarea, select, button').forEach(function (el) {
        el.disabled = true;
      });
    });
    main.querySelectorAll('[data-open-modal], [data-toggle-target], [onclick*="toggle("]').forEach(function (btn) {
      const text = (btn.textContent || '').toLowerCase();
      if (text.includes('comment') || text.includes('preview')) return;
      btn.classList.add('is-hidden');
    });
  })();
})();
