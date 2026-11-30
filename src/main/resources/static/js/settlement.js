// 02 마감 정산 판매량 입력
// GET /api/menus 로 메뉴 카드를 그리고, 수량·날짜·포장 여부를 입력받는다.
// 정산 저장(POST /api/settlements) 연결은 PR #6에서 한다.

const MAX_QUANTITY = 9999;

const dateValueEl = document.getElementById('date-value');
const dateInputEl = document.getElementById('date-input');
const menuListEl = document.getElementById('menu-list');
const menuCountEl = document.getElementById('menu-count');
const takeoutEl = document.getElementById('takeout');
const takeoutTitleEl = document.getElementById('takeout-title');
const submitEl = document.getElementById('submit');
const submitHintEl = document.getElementById('submit-hint');

// 메뉴별 판매량 { menuId: quantity }
const quantities = {};

initDate();
loadMenus();

submitEl.addEventListener('click', () => {
  const request = buildSettlementRequest();
  console.log('POST /api/settlements 요청 바디(미리보기)', request);
  submitHintEl.textContent = '정산 저장은 다음 단계(PR #6)에서 연결됩니다.';
});

// ----- 날짜 -----

function initDate() {
  const today = todayString();
  dateInputEl.value = today;
  dateInputEl.max = today;            // 미래 날짜 선택 막기
  renderDate();

  document.getElementById('date-action').addEventListener('click', () => {
    if (typeof dateInputEl.showPicker === 'function') {
      dateInputEl.showPicker();
    } else {
      dateInputEl.focus();
    }
  });
  dateInputEl.addEventListener('change', () => {
    if (!dateInputEl.value) dateInputEl.value = today;
    renderDate();
  });
}

function renderDate() {
  dateValueEl.textContent = dateInputEl.value.replaceAll('-', '.');   // 2026-11-03 → 2026.11.03
}

// 브라우저 기준 오늘 날짜 "yyyy-MM-dd"
function todayString() {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${now.getFullYear()}-${month}-${day}`;
}

// ----- 메뉴 -----

async function loadMenus() {
  try {
    const response = await fetch('/api/menus');
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`);
    }
    const menus = await response.json();
    renderMenus(menus);
  } catch (error) {
    console.error(error);
    menuListEl.replaceChildren(el('p', 'empty-message', '메뉴를 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.'));
  }
}

function renderMenus(menus) {
  menuCountEl.textContent = `${menus.length}종`;
  menuListEl.replaceChildren();

  if (menus.length === 0) {
    menuListEl.appendChild(el('p', 'empty-message', '등록된 메뉴가 없습니다'));
    updateSummary();
    return;
  }

  menus.forEach((menu) => {
    quantities[menu.menuId] = 0;        // 화면 기본값 0
    menuListEl.appendChild(createMenuCard(menu));
  });
  updateSummary();
}

function createMenuCard(menu) {
  const photo = menu.imageUrl ? img(menu.imageUrl) : el('div');
  photo.className = 'menu-photo';

  const details = el('div', 'menu-details');
  details.append(el('span', 'menu-name', menu.menuName), el('span', 'menu-recipe', recipeText(menu.recipes)));

  const info = el('div', 'menu-info');
  info.append(photo, details);

  const row = el('div', 'quantity-row');
  row.append(el('span', 'quantity-label', '수량'), createStepper(menu.menuId));

  const card = el('div', 'menu-card');
  card.append(info, row);
  return card;
}

// [{원두, g, 12}, {우유, ml, 180}] → "원두 12 g + 우유 180 ml / 잔"
function recipeText(recipes) {
  const parts = recipes.map((r) => `${r.ingredientName} ${formatNumber(r.consumeAmount)} ${r.unit}`);
  return `${parts.join(' + ')} / 잔`;
}

function createStepper(menuId) {
  const input = document.createElement('input');
  input.type = 'number';
  input.min = '0';
  input.max = String(MAX_QUANTITY);
  input.inputMode = 'numeric';
  input.value = '0';
  input.setAttribute('aria-label', '판매 수량');

  const setQuantity = (value) => {
    const n = Number.isFinite(value) ? Math.trunc(value) : 0;
    const clamped = Math.min(MAX_QUANTITY, Math.max(0, n));
    quantities[menuId] = clamped;
    input.value = String(clamped);
    updateSummary();
  };

  input.addEventListener('change', () => setQuantity(Number(input.value)));

  const minus = el('button', 'stepper-button');
  minus.type = 'button';
  minus.setAttribute('aria-label', '수량 줄이기');
  minus.appendChild(img('/icons/minus.svg'));
  minus.addEventListener('click', () => setQuantity(quantities[menuId] - 1));

  const plus = el('button', 'stepper-button');
  plus.type = 'button';
  plus.setAttribute('aria-label', '수량 늘리기');
  plus.appendChild(img('/icons/plus.svg'));
  plus.addEventListener('click', () => setQuantity(quantities[menuId] + 1));

  const value = el('div', 'stepper-value');
  value.append(input, el('span', 'stepper-unit', '잔'));

  const stepper = el('div', 'stepper');
  stepper.append(minus, value, plus);
  return stepper;
}

// ----- 합계 / 버튼 -----

function totalQuantity() {
  return Object.values(quantities).reduce((sum, q) => sum + q, 0);
}

// 전체 잔 수를 포장 문구에 반영하고, 0잔이면 버튼 비활성화 (명세서: 판매량 전부 0이면 EMPTY_SETTLEMENT)
function updateSummary() {
  const total = totalQuantity();
  takeoutTitleEl.textContent = `전체 ${formatNumber(total)}잔을 포장으로 계산`;
  submitEl.disabled = total === 0;
}

// POST /api/settlements 요청 바디 (명세서 4장 형식)
function buildSettlementRequest() {
  return {
    settlementDate: dateInputEl.value,
    takeout: takeoutEl.checked,
    items: Object.entries(quantities).map(([menuId, quantity]) => ({ menuId, quantity })),
  };
}
