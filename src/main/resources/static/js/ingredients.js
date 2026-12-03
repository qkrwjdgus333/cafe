// 04 재료별 재고 화면
// GET /api/ingredients?status=ALL|SHORTAGE 를 호출해서 화면을 그린다.
// 공통 도우미(el, img, iconPath, formatNumber, formatMonthDay, statusPill)는 common.js에 있음

const listEl = document.getElementById('stock-list');
const bannerEl = document.getElementById('settlement-banner');
const bannerTextEl = document.getElementById('settlement-banner-text');
const filterButtons = document.querySelectorAll('.filters button');

let currentStatus = 'ALL';

loadIngredients();

// 탭 클릭 → 해당 status로 다시 조회
filterButtons.forEach((button) => {
  button.addEventListener('click', () => {
    currentStatus = button.dataset.status;
    updateTabs();
    loadIngredients();
  });
});

async function loadIngredients() {
  try {
    const response = await fetch(`/api/ingredients?status=${currentStatus}`);
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`);
    }
    const data = await response.json();
    renderBanner(data.lastSettlement);
    renderList(data.ingredients);
  } catch (error) {
    console.error(error);
    showMessage('재고를 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.');
  }
}

// "11.03 마감 정산 완료" 배너. 정산 기록이 없으면(null) 숨김
function renderBanner(lastSettlement) {
  if (!lastSettlement) {
    bannerEl.classList.add('hidden');
    return;
  }
  bannerTextEl.textContent = `${formatMonthDay(lastSettlement.settlementDate)} 마감 정산 완료`;
  bannerEl.classList.remove('hidden');
}

function renderList(ingredients) {
  listEl.replaceChildren();

  if (ingredients.length === 0) {
    showMessage(currentStatus === 'SHORTAGE' ? '부족한 재료가 없습니다' : '등록된 재료가 없습니다');
    return;
  }
  ingredients.forEach((ingredient) => listEl.appendChild(createRow(ingredient)));
}

function createRow(ingredient) {
  const isShortage = ingredient.status === 'SHORTAGE';

  const symbol = el('div', 'material-symbol');
  symbol.appendChild(img(iconPath(ingredient.ingredientName)));

  const nameStatus = el('div', 'name-status');
  nameStatus.append(el('span', 'material-name', ingredient.ingredientName), statusPill(ingredient.status));

  const stockLine = el('div', 'stock-line');
  stockLine.append(
    el('span', isShortage ? 'stock-amount shortage' : 'stock-amount',
      `${formatNumber(ingredient.amount)} ${ingredient.unit}`),
    el('span', 'stock-safe', `안전 ${ingredient.safeAmount}${ingredient.unit}`),
  );

  const details = el('div', 'material-details');
  details.append(nameStatus, stockLine);

  const row = el('div', 'stock-row');
  row.append(symbol, details);
  return row;
}

function updateTabs() {
  filterButtons.forEach((button) => {
    const active = button.dataset.status === currentStatus;
    button.classList.toggle('pill-green', active);
    button.classList.toggle('pill-gray', !active);
  });
}

function showMessage(text) {
  listEl.replaceChildren(el('p', 'empty-message', text));
}
