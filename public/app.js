// AUREON EVENTS - Client-Side Catalogue & Booking Engine
// Synchronized with business models and pricing schemes

const CATEGORIES = [
  { id: 'all', name: 'All Collection' },
  { id: 'special_effects_equipment', name: 'Special Effects Equipment' },
  { id: 'stage_and_lighting', name: 'Stage & Lighting' },
  { id: 'neon_sign_boards', name: 'Neon Sign Boards' },
  { id: 'decoration_structures_and_frames', name: 'Decoration Structures & Frames' },
  { id: 'cake_and_display_furniture', name: 'Cake & Display Furniture' }
];

const PRODUCTS = [
  {
    id: 'aur_sfx_001',
    sku: 'AUR-SFX-001',
    name: 'Cold Fire Machine',
    categoryId: 'special_effects_equipment',
    categoryName: 'Special Effects Equipment',
    supplyType: 'Operator Incl.',
    pricingMethod: 'Per Event',
    rentalPrice: 3800,
    deposit: 1500,
    condition: 'Excellent',
    fireSafetyRequired: true,
    operatorRequired: true,
    image: '/assets/images/img_hero_celebration.jpg',
    specs: {
      'Safety': 'Trained operator provided',
      'Power': '230V AC / 500W',
      'Height': 'Adjustable 1-5m spark',
      'Clearance': '3m ceiling requirement'
    },
    description: 'Indoor cold spark generator producing safe pyrotechnic fountain effects for grand wedding entries and stage reveals.'
  },
  {
    id: 'aur_sfx_002',
    sku: 'AUR-SFX-002',
    name: 'Low Fog Machine',
    categoryId: 'special_effects_equipment',
    categoryName: 'Special Effects Equipment',
    supplyType: 'Operator Incl.',
    pricingMethod: 'Per Event',
    rentalPrice: 4200,
    deposit: 1800,
    condition: 'Excellent',
    fireSafetyRequired: false,
    operatorRequired: true,
    image: '/assets/images/img_setup_showcase.jpg',
    specs: {
      'Medium': 'Ultrasonic water & fluid',
      'Coverage': '1000+ sq ft floor carpet',
      'Dry Ice': 'Not required (non-toxic)',
      'Duration': 'Continuous stage feed'
    },
    description: 'Creates dense, ground-hugging theatrical clouds that stay low without rising into lighting rigs or camera lenses.'
  },
  {
    id: 'aur_dec_001',
    sku: 'AUR-DEC-001',
    name: 'Brushed Brass Arch Frame',
    categoryId: 'decoration_structures_and_frames',
    categoryName: 'Decoration Structures & Frames',
    supplyType: 'Owned',
    pricingMethod: 'Per Day',
    rentalPrice: 1600,
    deposit: 1000,
    condition: 'Excellent',
    fireSafetyRequired: false,
    operatorRequired: false,
    image: '/assets/images/img_catalogue_editorial.jpg',
    specs: {
      'Dimensions': '7.5 ft (H) x 5 ft (W)',
      'Material': 'Heavy gauge steel, brushed gold',
      'Assembly': 'Tool-free 4-section lock',
      'Base': 'Weighted dual stabilizing plates'
    },
    description: 'Architectural statement arch frame designed for floral installations, draping fabrics, and modern ceremonial backdrops.'
  },
  {
    id: 'aur_dec_002',
    sku: 'AUR-DEC-002',
    name: 'Geometric Hexagon Backdrop',
    categoryId: 'decoration_structures_and_frames',
    categoryName: 'Decoration Structures & Frames',
    supplyType: 'Owned',
    pricingMethod: 'Per Day',
    rentalPrice: 1800,
    deposit: 1200,
    condition: 'Excellent',
    fireSafetyRequired: false,
    operatorRequired: false,
    image: '/assets/images/img_empty_studio.jpg',
    specs: {
      'Dimensions': '7 ft x 7 ft diameter',
      'Material': 'Electroplated champagne brass',
      'Setup': 'Quick butterfly screw joints',
      'Capacity': 'Supports up to 25kg floral load'
    },
    description: 'Contemporary hexagonal geometric photo backdrop framework for engagement stages, receptions, and birthday zones.'
  },
  {
    id: 'aur_lit_001',
    sku: 'AUR-LIT-001',
    name: 'Warm White Pixel Flood Array',
    categoryId: 'stage_and_lighting',
    categoryName: 'Stage & Lighting',
    supplyType: 'Owned',
    pricingMethod: 'Per Event',
    rentalPrice: 2200,
    deposit: 1000,
    condition: 'Excellent',
    fireSafetyRequired: false,
    operatorRequired: false,
    image: '/assets/images/img_hero_celebration.jpg',
    specs: {
      'LED Count': '18x 12W Warm Amber LEDs',
      'Beam Angle': '25-degree soft wash',
      'Control': 'DMX-512 or auto-program',
      'Rating': 'Indoor / Covered outdoor'
    },
    description: 'Studio-grade warm ambient wash lighting units designed to complement gold textures, draping, and floral highlights.'
  },
  {
    id: 'aur_fur_001',
    sku: 'AUR-FUR-001',
    name: 'Round Fluted Cake Table Set (3-Piece)',
    categoryId: 'cake_and_display_furniture',
    categoryName: 'Cake & Display Furniture',
    supplyType: 'Owned',
    pricingMethod: 'Per Event',
    rentalPrice: 2400,
    deposit: 1500,
    condition: 'Excellent',
    fireSafetyRequired: false,
    operatorRequired: false,
    image: '/assets/images/img_catalogue_editorial.jpg',
    specs: {
      'Heights': '32 in, 28 in, 24 in',
      'Diameter': '18 in top platter',
      'Finish': 'Warm ivory fluted columns',
      'Weight Cap': '40 kg central loading'
    },
    description: 'Trio of luxury cylindrical fluted display pedestals for tiered celebration cakes, champagne towers, and floral urns.'
  },
  {
    id: 'aur_nen_001',
    sku: 'AUR-NEN-001',
    name: 'Better Together Silicone Neon Sign',
    categoryId: 'neon_sign_boards',
    categoryName: 'Neon Sign Boards',
    supplyType: 'Owned',
    pricingMethod: 'Per Day',
    rentalPrice: 1200,
    deposit: 800,
    condition: 'Excellent',
    fireSafetyRequired: false,
    operatorRequired: false,
    image: '/assets/images/img_setup_showcase.jpg',
    specs: {
      'Length': '36 in width script',
      'Illumination': 'Warm amber flex LED neon',
      'Backing': '5mm crystal acrylic transparent plate',
      'Mounting': 'Wire hanger + zip ties included'
    },
    description: 'High-lumen, shatter-resistant flexible silicone neon typography designed for backdrop frames, hedge walls, and wooden panels.'
  },
  {
    id: 'aur_stg_001',
    sku: 'AUR-STG-001',
    name: 'Modular Aluminium Riser Platform',
    categoryId: 'stage_and_lighting',
    categoryName: 'Stage & Lighting',
    supplyType: 'Partner',
    pricingMethod: 'Per Event',
    rentalPrice: 3200,
    deposit: 1500,
    condition: 'Excellent',
    fireSafetyRequired: false,
    operatorRequired: true,
    image: '/assets/images/img_empty_studio.jpg',
    specs: {
      'Dimensions': '8 ft x 4 ft per deck',
      'Height Range': '1 ft to 2.5 ft telescoping',
      'Surface': 'Non-slip textured black ply',
      'Skirting': 'Pleated black fabric included'
    },
    description: 'Heavy duty certified stage platform decks modularly expandable for band setups, solemnisation podia, and head tables.'
  }
];

// App State
const state = {
  activeCategory: 'all',
  selectedItems: [],
  deliveryPreference: 'DELIVERY',
  rentalDays: 1,
  deliveryChargeFlat: 750,
  taxPercent: 18
};

// DOM Elements
document.addEventListener('DOMContentLoaded', () => {
  renderCategories();
  renderProducts();
  updateQuoteSummary();
  setupEventListeners();
});

function renderCategories() {
  const container = document.getElementById('filter-categories');
  if (!container) return;

  container.innerHTML = CATEGORIES.map(cat => `
    <button class="filter-btn ${state.activeCategory === cat.id ? 'active' : ''}" 
            data-category="${cat.id}">
      ${cat.name}
    </button>
  `).join('');

  container.querySelectorAll('.filter-btn').forEach(btn => {
    btn.addEventListener('click', (e) => {
      const catId = e.currentTarget.dataset.category;
      state.activeCategory = catId;
      renderCategories();
      renderProducts();
    });
  });
}

function renderProducts() {
  const grid = document.getElementById('products-grid');
  if (!grid) return;

  const filtered = state.activeCategory === 'all'
    ? PRODUCTS
    : PRODUCTS.filter(p => p.categoryId === state.activeCategory);

  grid.innerHTML = filtered.map(prod => {
    const isSelected = state.selectedItems.some(i => i.id === prod.id);
    const badgeClass = prod.operatorRequired ? 'badge-operator' : 'badge-owned';

    return `
      <article class="product-card" id="card-${prod.id}">
        <div class="product-media">
          <img src="${prod.image}" alt="${prod.name}" class="product-img" loading="lazy" />
          <div class="product-badges">
            <span class="badge ${badgeClass}">${prod.supplyType}</span>
            ${prod.fireSafetyRequired ? '<span class="badge badge-operator">Safety Certified</span>' : ''}
          </div>
          <span class="badge-sku">${prod.sku}</span>
        </div>
        <div class="product-body">
          <span class="product-category">${prod.categoryName}</span>
          <h3 class="product-name">${prod.name}</h3>
          <p class="product-desc">${prod.description}</p>
          
          <div class="product-specs">
            ${Object.entries(prod.specs).slice(0, 2).map(([key, val]) => `
              <div class="spec-line">
                <span>${key}</span>
                <strong>${val}</strong>
              </div>
            `).join('')}
          </div>

          <div class="product-footer">
            <div class="product-price">
              <span class="price-label">${prod.pricingMethod}</span>
              <span class="price-val">₹${prod.rentalPrice.toLocaleString('en-IN')}</span>
            </div>
            <button class="btn-card-add" data-id="${prod.id}">
              ${isSelected ? '✓ In Enquiry' : '+ Add to Quote'}
            </button>
          </div>
        </div>
      </article>
    `;
  }).join('');

  grid.querySelectorAll('.btn-card-add').forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.stopPropagation();
      const id = e.currentTarget.dataset.id;
      toggleItem(id);
    });
  });

  // Card click opens detail modal
  grid.querySelectorAll('.product-card').forEach(card => {
    card.addEventListener('click', (e) => {
      if (e.target.closest('.btn-card-add')) return;
      const id = card.id.replace('card-', '');
      openProductModal(id);
    });
  });
}

function toggleItem(id) {
  const prod = PRODUCTS.find(p => p.id === id);
  if (!prod) return;

  const existingIdx = state.selectedItems.findIndex(i => i.id === id);
  if (existingIdx > -1) {
    state.selectedItems.splice(existingIdx, 1);
    showToast(`Removed "${prod.name}" from enquiry.`);
  } else {
    state.selectedItems.push({ ...prod, quantity: 1 });
    showToast(`Added "${prod.name}" to enquiry quote.`);
  }

  renderProducts();
  updateQuoteSummary();
}

function updateQuoteSummary() {
  const list = document.getElementById('selected-items-list');
  const countBadge = document.getElementById('cart-count');
  const emptyNotice = document.getElementById('empty-quote-notice');
  const subtotalEl = document.getElementById('calc-subtotal');
  const depositEl = document.getElementById('calc-deposit');
  const deliveryEl = document.getElementById('calc-delivery');
  const taxEl = document.getElementById('calc-tax');
  const totalEl = document.getElementById('calc-total');

  if (countBadge) countBadge.textContent = state.selectedItems.length;

  if (state.selectedItems.length === 0) {
    if (list) list.innerHTML = '';
    if (emptyNotice) emptyNotice.style.display = 'block';
    if (subtotalEl) subtotalEl.textContent = '₹0';
    if (depositEl) depositEl.textContent = '₹0';
    if (deliveryEl) deliveryEl.textContent = '₹0';
    if (taxEl) taxEl.textContent = '₹0';
    if (totalEl) totalEl.textContent = '₹0';
    return;
  }

  if (emptyNotice) emptyNotice.style.display = 'none';

  let subtotal = 0;
  let deposit = 0;

  state.selectedItems.forEach(item => {
    subtotal += item.rentalPrice * (item.pricingMethod === 'Per Day' ? state.rentalDays : 1);
    deposit += item.deposit;
  });

  const delivery = state.deliveryPreference === 'PICKUP' ? 0 : state.deliveryChargeFlat;
  const tax = Math.round((subtotal + delivery) * (state.taxPercent / 100));
  const finalTotal = subtotal + deposit + delivery + tax;

  if (list) {
    list.innerHTML = state.selectedItems.map(item => `
      <div class="selected-item-row">
        <span class="selected-item-name">${item.name}</span>
        <span class="selected-item-price">₹${item.rentalPrice.toLocaleString('en-IN')}</span>
        <button class="item-remove-btn" data-id="${item.id}" title="Remove">×</button>
      </div>
    `).join('');

    list.querySelectorAll('.item-remove-btn').forEach(btn => {
      btn.addEventListener('click', () => {
        toggleItem(btn.dataset.id);
      });
    });
  }

  if (subtotalEl) subtotalEl.textContent = `₹${subtotal.toLocaleString('en-IN')}`;
  if (depositEl) depositEl.textContent = `₹${deposit.toLocaleString('en-IN')}`;
  if (deliveryEl) deliveryEl.textContent = `₹${delivery.toLocaleString('en-IN')}`;
  if (taxEl) taxEl.textContent = `₹${tax.toLocaleString('en-IN')} (18%)`;
  if (totalEl) totalEl.textContent = `₹${finalTotal.toLocaleString('en-IN')}`;
}

function openProductModal(id) {
  const prod = PRODUCTS.find(p => p.id === id);
  if (!prod) return;

  const modal = document.getElementById('product-modal');
  const content = document.getElementById('modal-body');
  if (!modal || !content) return;

  content.innerHTML = `
    <div style="margin-bottom: 1.5rem;">
      <span style="font-family: var(--font-mono); font-size: 0.72rem; color: var(--champagne-gold);">${prod.sku} • ${prod.categoryName}</span>
      <h2 style="font-family: var(--font-display); font-size: 2rem; color: var(--warm-ivory); margin-top: 0.25rem;">${prod.name}</h2>
    </div>

    <img src="${prod.image}" alt="${prod.name}" style="width: 100%; height: 260px; object-fit: cover; border-radius: 3px; margin-bottom: 1.5rem; border: 1px solid var(--hairline-border);" />

    <p style="font-size: 0.92rem; color: var(--ivory-muted); line-height: 1.6; margin-bottom: 1.5rem;">${prod.description}</p>

    <h4 style="font-family: var(--font-mono); font-size: 0.76rem; text-transform: uppercase; color: var(--champagne-gold-light); margin-bottom: 0.75rem;">Technical & Operational Specifications</h4>
    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.8rem; background: var(--obsidian-elevated); padding: 1rem; border-radius: 3px; border: 1px solid var(--hairline-border); margin-bottom: 1.5rem;">
      ${Object.entries(prod.specs).map(([k, v]) => `
        <div>
          <span style="font-size: 0.7rem; color: var(--neutral-grey); display: block;">${k}</span>
          <strong style="font-family: var(--font-mono); font-size: 0.82rem; color: var(--warm-ivory);">${v}</strong>
        </div>
      `).join('')}
    </div>

    <div style="display: flex; justify-content: space-between; align-items: center; border-top: 1px solid var(--hairline-border); padding-top: 1.25rem;">
      <div>
        <span style="font-size: 0.7rem; color: var(--neutral-grey); display: block;">RENTAL RATE (${prod.pricingMethod})</span>
        <span style="font-family: var(--font-mono); font-size: 1.4rem; font-weight: 700; color: var(--champagne-gold);">₹${prod.rentalPrice.toLocaleString('en-IN')}</span>
      </div>
      <button class="btn-primary" onclick="toggleItem('${prod.id}'); document.getElementById('product-modal').style.display='none';">
        ${state.selectedItems.some(i => i.id === prod.id) ? 'Remove From Enquiry' : '+ Add To Booking Enquiry'}
      </button>
    </div>
  `;

  modal.style.display = 'flex';
}

function showToast(msg) {
  const toast = document.getElementById('toast-notice');
  if (!toast) return;
  toast.textContent = msg;
  toast.style.display = 'block';
  setTimeout(() => {
    toast.style.display = 'none';
  }, 2800);
}

function setupEventListeners() {
  const modal = document.getElementById('product-modal');
  const closeBtn = document.getElementById('modal-close-btn');

  if (closeBtn && modal) {
    closeBtn.addEventListener('click', () => {
      modal.style.display = 'none';
    });
  }

  if (modal) {
    modal.addEventListener('click', (e) => {
      if (e.target === modal) modal.style.display = 'none';
    });
  }

  // Delivery selector
  const deliverySelect = document.getElementById('form-delivery-pref');
  if (deliverySelect) {
    deliverySelect.addEventListener('change', (e) => {
      state.deliveryPreference = e.target.value;
      updateQuoteSummary();
    });
  }

  // Rental duration selector
  const durationInput = document.getElementById('form-rental-days');
  if (durationInput) {
    durationInput.addEventListener('change', (e) => {
      state.rentalDays = Math.max(1, parseInt(e.target.value, 10) || 1);
      updateQuoteSummary();
    });
  }

  // Booking Form Submission
  const form = document.getElementById('enquiry-form');
  if (form) {
    form.addEventListener('submit', (e) => {
      e.preventDefault();

      if (state.selectedItems.length === 0) {
        showToast('Please select at least one rental item or setup to generate an enquiry.');
        return;
      }

      const clientName = document.getElementById('form-client-name').value;
      const clientPhone = document.getElementById('form-client-phone').value;
      const eventDate = document.getElementById('form-event-date').value;
      const eventVenue = document.getElementById('form-event-venue').value;

      const refNo = `AUR-ENQ-${new Date().getFullYear()}-${Math.floor(1000 + Math.random() * 9000)}`;

      const submitContainer = document.getElementById('enquiry-form-container');
      if (submitContainer) {
        submitContainer.innerHTML = `
          <div style="text-align: center; padding: 2rem 1rem;">
            <div style="width: 50px; height: 50px; margin: 0 auto 1.5rem; border-radius: 50%; background: rgba(127, 168, 134, 0.15); border: 1px solid var(--status-positive); display: flex; align-items: center; justify-content: center; color: var(--status-positive); font-size: 1.5rem;">✓</div>
            <span style="font-family: var(--font-mono); font-size: 0.8rem; color: var(--champagne-gold); letter-spacing: 0.15em; text-transform: uppercase;">Enquiry Registered</span>
            <h3 style="font-family: var(--font-display); font-size: 2.2rem; color: var(--warm-ivory); margin: 0.5rem 0 1rem;">Booking Reference: ${refNo}</h3>
            <p style="font-size: 0.95rem; color: var(--ivory-muted); line-height: 1.6; max-width: 500px; margin: 0 auto 1.8rem;">
              Thank you, <strong>${clientName}</strong>. Your enquiry for <strong>${state.selectedItems.length} rental item(s)</strong> scheduled for <strong>${eventDate || 'your event date'}</strong> at <strong>${eventVenue || 'Pune'}</strong> has been submitted. Our studio coordinator will contact you via WhatsApp / phone (${clientPhone}) with inventory reservation confirmation and formal tax invoice.
            </p>
            <div style="display: flex; gap: 1rem; justify-content: center;">
              <button class="btn-outline" onclick="location.reload()">New Booking</button>
              <a href="#catalogue" class="btn-primary">Browse Catalogue</a>
            </div>
          </div>
        `;
      }

      showToast(`Enquiry ${refNo} successfully created!`);
    });
  }
}
