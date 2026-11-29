// 01 재고 현황 대시보드
// GET /api/dashboard 한 번으로 화면 전체를 그린다.

loadDashboard();

async function loadDashboard() {
  try {
    const response = await fetch('/api/dashboard');
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`);
    }
    const data = await response.json();
    renderOverview(data);
    renderTodayBadge(data.todaySettled);
    renderPreview(data.ingredients);
    renderLastApplied(data.lastSettledAt, data.todaySettled);
  } catch (error) {
    console.error(error);
    document.getElementById('overview-title').textContent = '재고를 불러오지 못했습니다';
    document.getElementById('overview-sub').textContent = '잠시 후 다시 시도해 주세요.';
  }
}

// 초록(정상) / 주황(부족) 상태 카드
function renderOverview(data) {
  const isShortage = data.stockStatus === 'SHORTAGE';
  document.getElementById('overview').classList.toggle('shortage', isShortage);
  document.getElementById('overview-icon').classList.toggle('hidden', isShortage);
  document.getElementById('overview-title').textContent = isShortage ? '재고 부족 확인 필요' : '재고 상태 정상';
  document.getElementById('overview-sub').textContent = `안전 재고 미만 ${data.shortageCount}종`;
  document.getElementById('ingredient-count').textContent = `${data.ingredientCount}종`;
  document.getElementById('shortage-count').textContent = `${data.shortageCount}종`;
}

// 오늘 마감 정산: 미완료(회색) / 완료(초록)
function renderTodayBadge(todaySettled) {
  const badge = document.getElementById('today-badge');
  badge.textContent = todaySettled ? '완료' : '미완료';
  badge.className = todaySettled ? 'pill pill-green' : 'pill pill-gray';
}

function renderPreview(ingredients) {
  const list = document.getElementById('preview-list');
  list.replaceChildren();

  if (ingredients.length === 0) {
    list.appendChild(el('p', 'empty-message', '등록된 재료가 없습니다'));
    return;
  }
  ingredients.forEach((ingredient) => list.appendChild(createPreviewRow(ingredient)));
}

function createPreviewRow(ingredient) {
  const isShortage = ingredient.status === 'SHORTAGE';

  const symbol = el('div', 'material-symbol');
  symbol.appendChild(img(iconPath(ingredient.ingredientName)));

  const nameLine = el('div', 'space-between');
  nameLine.append(el('span', 'material-name', ingredient.ingredientName), statusPill(ingredient.status));

  const amountLine = el('div', 'preview-amount-line');
  amountLine.append(
    el('span', isShortage ? 'stock-amount shortage' : 'stock-amount',
      `${formatNumber(ingredient.amount)}${ingredient.unit}`),
    el('span', 'stock-safe', `안전 ${formatNumber(ingredient.safeAmount)}${ingredient.unit}`),
  );

  const bar = el('div', 'level-bar');
  const fill = el('div', isShortage ? 'level-fill shortage' : 'level-fill');
  fill.style.width = `${levelPercent(ingredient.amount, ingredient.safeAmount)}%`;
  bar.appendChild(fill);

  const details = el('div', 'preview-details');
  details.append(nameLine, amountLine, bar);

  const row = el('div', 'preview-row');
  row.append(symbol, details);
  return row;
}

// 막대 길이: 안전 재고의 2배를 100%로 본다.
// → 막대가 절반(50%)보다 짧으면 안전 재고 미만(부족)이라는 뜻
function levelPercent(amount, safeAmount) {
  if (safeAmount <= 0) return 100;
  return Math.min(100, Math.round((amount / (safeAmount * 2)) * 100));
}

// "최근 반영 11.02 21:00 · 오늘 판매량 미반영"
function renderLastApplied(lastSettledAt, todaySettled) {
  const text = document.getElementById('last-applied');
  if (!lastSettledAt) {
    text.textContent = '아직 반영된 정산 없음';
    return;
  }
  const todayText = todaySettled ? '오늘 정산 완료' : '오늘 판매량 미반영';
  text.textContent = `최근 반영 ${formatMonthDayTime(lastSettledAt)} · ${todayText}`;
}
