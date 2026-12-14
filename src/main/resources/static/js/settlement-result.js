// 03 재고 차감 완료 및 부족 알림
// 02 화면이 저장해 둔 POST /api/settlements 응답(sessionStorage)으로 화면을 그린다. API를 다시 부르지 않는다.

const RESULT_KEY = 'settlementResult';

const result = readResult();
if (result) {
  render(result);
} else {
  document.getElementById('no-result').classList.remove('hidden');
}

function readResult() {
  try {
    const saved = sessionStorage.getItem(RESULT_KEY);
    return saved ? JSON.parse(saved) : null;
  } catch (error) {
    console.error(error);
    return null;
  }
}

function render(data) {
  // "11월 3일 판매량 70잔 반영" = settlementDate + totalQuantity
  document.getElementById('completion-sub').textContent =
    `${formatKoreanMonthDay(data.settlementDate)} 판매량 ${formatNumber(data.totalQuantity)}잔 반영`;

  renderShortages(data.shortages);
  document.getElementById('result').classList.remove('hidden');
}

function renderShortages(shortages) {
  const card = document.getElementById('alert-card');
  const list = document.getElementById('shortage-list');
  list.replaceChildren();

  // 부족한 재료가 없으면 초록 테두리 + 안내 문구만
  if (shortages.length === 0) {
    card.classList.add('ok');
    document.getElementById('alert-icon').classList.add('hidden');
    document.getElementById('alert-title').textContent = '부족한 재료가 없습니다';
    document.getElementById('alert-desc').textContent = '모든 재료가 안전 재고 이상입니다.';
    return;
  }

  document.getElementById('alert-title').textContent = `부족한 재료 ${shortages.length}종`;
  document.getElementById('alert-desc').textContent = '현재 안전 재고 미만인 재료입니다.';

  shortages.forEach((s) => list.appendChild(createShortageItem(s)));

  // 원두가 부족할 때만 원두 1팩 안내
  // 명세서 고정: DB 재료명이 정확히 '원두'여야 한다. 이름이 바뀌면 에러 없이 안내만 사라진다 (common.js ICONS도 같은 전제)
  const beanShort = shortages.some((s) => s.ingredientName === '원두');
  document.getElementById('bean-guidance').classList.toggle('hidden', !beanShort);
}

function createShortageItem(s) {
  const nameLine = el('div', 'shortage-name-line');
  nameLine.append(el('span', 'shortage-name', s.ingredientName), statusPill('SHORTAGE'));

  const amountLine = el('div', 'shortage-amount-line');
  amountLine.append(
    el('span', 'shortage-amount', `${formatNumber(s.amount)} ${s.unit}`),
    el('span', 'shortage-safe', `안전 재고 ${formatNumber(s.safeAmount)} ${s.unit}`),
  );

  const item = el('div', 'shortage-item');
  item.append(
    nameLine,
    amountLine,
    el('p', 'shortage-lack', `안전 재고까지 ${formatNumber(s.lackAmount)} ${s.unit} 부족`),
  );
  return item;
}
