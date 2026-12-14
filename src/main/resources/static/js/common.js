// 여러 화면에서 같이 쓰는 도우미 함수

// 재료 이름 → 아이콘 파일 (목록에 없으면 circle)
const ICONS = {
  '원두': 'bean',
  '우유': 'milk',
  '포장 컵': 'cup-soda',
  '포장 리드': 'circle',
};

function iconPath(ingredientName) {
  return `/icons/${ICONS[ingredientName] ?? 'circle'}.svg`;
}

// 1600 → "1,600"
function formatNumber(value) {
  return value.toLocaleString('ko-KR');
}

// "2026-11-03" → "11.03"
function formatMonthDay(date) {
  const [, month, day] = date.split('-');
  return `${month}.${day}`;
}

// "2026-11-03" → "11월 3일"
function formatKoreanMonthDay(date) {
  const [, month, day] = date.split('-');
  return `${Number(month)}월 ${Number(day)}일`;
}

// "2026-11-02T21:00:00" → "11.02 21:00"
function formatMonthDayTime(dateTime) {
  const [date, time] = dateTime.split('T');
  return `${formatMonthDay(date)} ${time.slice(0, 5)}`;
}

// 태그 + 클래스 + 글자로 요소 만들기 (textContent라서 데이터가 HTML로 해석되지 않음)
function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

function img(src) {
  const node = document.createElement('img');
  node.src = src;
  node.alt = '';
  return node;
}

// 정상/부족 배지
function statusPill(status) {
  const isShortage = status === 'SHORTAGE';
  return el('span', isShortage ? 'pill pill-orange' : 'pill pill-green', isShortage ? '부족' : '정상');
}
