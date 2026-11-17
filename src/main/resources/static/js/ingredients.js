// 04 재료별 재고 화면
// GET /api/ingredients?status=ALL|SHORTAGE 를 호출해서 화면을 그린다.

// 재료 이름 → 아이콘 파일 (목록에 없으면 circle)
const ICONS = {
  '원두': 'bean',
  '우유': 'milk',
  '포장 컵': 'cup-soda',
  '포장 리드': 'circle',
};

const listEl = document.getElementById('stock-list');
const bannerEl = document.getElementById('settlement-banner');
const bannerTextEl = document.getElementById('settlement-banner-text');
const filterButtons = document.querySelectorAll('.filters button');

let currentStatus = 'ALL';

// 화면이 열리면 전체 목록부터 불러오기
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
  const [, month, day] = lastSettlement.settlementDate.split('-'); // "2026-11-03"
  bannerTextEl.textContent = `${month}.${day} 마감 정산 완료`;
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

  const row = el('div', 'stock-row');

  // 왼쪽 아이콘
  const symbol = el('div', 'material-symbol');
  const icon = document.createElement('img');
  icon.src = `/icons/${ICONS[ingredient.ingredientName] ?? 'circle'}.svg`;
  icon.alt = '';
  symbol.appendChild(icon);

  // 이름 + 정상/부족 배지
  const nameStatus = el('div', 'name-status');
  nameStatus.append(
    el('span', 'material-name', ingredient.ingredientName),
    el('span', isShortage ? 'pill pill-orange' : 'pill pill-green', isShortage ? '부족' : '정상'),
  );

  // 현재 재고 + 안전 재고
  const stockLine = el('div', 'stock-line');
  stockLine.append(
    el('span', isShortage ? 'stock-amount shortage' : 'stock-amount',
      `${ingredient.amount.toLocaleString('ko-KR')} ${ingredient.unit}`),
    el('span', 'stock-safe', `안전 ${ingredient.safeAmount}${ingredient.unit}`),
  );

  const details = el('div', 'material-details');
  details.append(nameStatus, stockLine);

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

// 태그 + 클래스 + 글자로 요소 만드는 작은 도우미 (textContent라서 데이터가 HTML로 해석되지 않음)
function el(tag, className, text) {
  const node = document.createElement(tag);
  node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}
