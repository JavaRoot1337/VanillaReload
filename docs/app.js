const ICONS = {
  spyglass: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="3" y="10" width="3" height="3" fill="#a86d3b"/><rect x="5" y="8" width="3" height="3" fill="#c98d57"/><rect x="7" y="6" width="3" height="3" fill="#e6b450"/><rect x="9" y="3" width="4" height="4" fill="#69c8e0"/><rect x="10" y="4" width="2" height="2" fill="#dff8ff"/></svg>`,
  goat_horn: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="3" y="10" width="3" height="3" fill="#dfd4bf"/><rect x="5" y="9" width="3" height="3" fill="#c6b89e"/><rect x="7" y="7" width="3" height="3" fill="#a9997c"/><rect x="9" y="5" width="3" height="3" fill="#8d7d63"/><rect x="11" y="3" width="2" height="3" fill="#6e604b"/><rect x="3" y="11" width="1" height="2" fill="#4f4334"/></svg>`,
  brush: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="10" y="2" width="3" height="3" fill="#b8763e"/><rect x="8" y="4" width="3" height="3" fill="#c98d57"/><rect x="6" y="6" width="3" height="3" fill="#e6b450"/><rect x="4" y="8" width="4" height="4" fill="#69c8e0"/><rect x="2" y="10" width="4" height="4" fill="#d9cbb0"/></svg>`,
  sniffer: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="4" y="4" width="8" height="9" fill="#3a7d5c"/><rect x="5" y="3" width="6" height="1" fill="#52a535"/><rect x="5" y="5" width="2" height="2" fill="#b04a3d"/><rect x="9" y="7" width="2" height="2" fill="#b04a3d"/><rect x="6" y="10" width="2" height="2" fill="#62bd43"/></svg>`,
  copper_tech: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="6" y="2" width="4" height="4" fill="#d97b43"/><rect x="7" y="6" width="2" height="8" fill="#c96b34"/><rect x="6" y="12" width="4" height="2" fill="#9c4f24"/><rect x="4" y="3" width="1" height="2" fill="#69c8e0"/><rect x="11" y="4" width="1" height="2" fill="#69c8e0"/></svg>`,
  campfire: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="3" y="11" width="10" height="2" fill="#6f4a2b"/><rect x="4" y="10" width="8" height="1" fill="#8d603a"/><rect x="5" y="6" width="6" height="4" fill="#e67e22"/><rect x="6" y="4" width="4" height="5" fill="#e6b450"/><rect x="7" y="6" width="2" height="3" fill="#fff2b2"/></svg>`,
  bells_amethyst: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="6" y="2" width="4" height="2" fill="#8d7d63"/><rect x="4" y="4" width="8" height="6" fill="#e6b450"/><rect x="3" y="10" width="10" height="2" fill="#c9932c"/><rect x="7" y="12" width="2" height="2" fill="#9c6c19"/><rect x="5" y="5" width="2" height="4" fill="#fff0b3"/></svg>`,
  decor: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="2" y="2" width="12" height="12" fill="#7a5230"/><rect x="4" y="4" width="8" height="8" fill="#c99d66"/><rect x="6" y="6" width="4" height="4" fill="#69c8e0"/><rect x="2" y="2" width="2" height="2" fill="#e6b450"/><rect x="12" y="12" width="2" height="2" fill="#e6b450"/></svg>`,
  companions: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="4" y="3" width="3" height="2" fill="#c98d57"/><rect x="9" y="3" width="3" height="2" fill="#c98d57"/><rect x="3" y="5" width="10" height="2" fill="#c98d57"/><rect x="4" y="7" width="8" height="4" fill="#a86d3b"/><rect x="6" y="11" width="4" height="2" fill="#a86d3b"/></svg>`,
  forgotten_mobs: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="6" y="2" width="4" height="5" fill="#d9c6a5"/><rect x="5" y="7" width="6" height="4" fill="#c2ab84"/><rect x="4" y="11" width="8" height="2" fill="#a8916b"/><rect x="7" y="4" width="2" height="2" fill="#52a535"/></svg>`,
  ocean: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="5" y="3" width="6" height="2" fill="#dfd4bf"/><rect x="3" y="5" width="10" height="5" fill="#c9b69a"/><rect x="4" y="10" width="8" height="3" fill="#b39b78"/><rect x="6" y="6" width="4" height="3" fill="#2c7fa3"/><rect x="7" y="7" width="2" height="1" fill="#69c8e0"/></svg>`,
  codex: `<svg viewBox="0 0 16 16" shape-rendering="crispEdges"><rect x="3" y="2" width="10" height="12" fill="#52a535"/><rect x="4" y="3" width="8" height="10" fill="#3a7d25"/><rect x="5" y="4" width="6" height="8" fill="#efe6d2"/><rect x="6" y="6" width="4" height="1" fill="#7a5230"/><rect x="6" y="8" width="4" height="1" fill="#7a5230"/></svg>`
};

const MODULES = [
  {
    id: "spyglass",
    title: "Подзорная труба",
    category: "scout",
    summary: "Обычная труба превращается в сканер мобов, инструмент меток для друзей и эхо-радар.",
    mechanics: [
      {
        title: "Сканер цели",
        trigger: "Зажать ПКМ с трубой и навести",
        text: "Пока смотришь в трубу на моба или игрока, снизу экрана появляется полоска HP и расстояние. Для лошадей, ослов и мулов видны скорость (м/с) и высота прыжка в блоках. Для жителей - профессия и уровень.",
        facts: ["дистанция: 48 бл.", "actionbar"]
      },
      {
        title: "3D-пинг для тимы",
        trigger: "Shift + ЛКМ или ЛКМ в прицеле",
        text: "Над мобом или блоком всплывает светящаяся метка с названием и дистанцией, а сама цель подсвечивается контуром. Видно всем союзникам в радиусе 64 блоков (отключается в /vr settings).",
        facts: ["радиус: 64 бл.", "8 сек", "КД: 5 с"]
      },
      {
        title: "Эхо-сканер",
        trigger: "Echo Shard в левой руке + ЛКМ",
        text: "Тратит 1 осколок эха, пускает вперёд луч частиц и подсвечивает врагов в конусе перед тобой. Заодно подскажет, если за стеной прямо по курсу есть сундук, алмазы, древние обломки или спавнер.",
        facts: ["дальность: 28 бл.", "КД: 20 с", "1 осколок"]
      }
    ]
  },
  {
    id: "goat_horn",
    title: "Козьи рога",
    category: "scout",
    summary: "Каждая из 8 мелодий получила свою способность, кольцо частиц и отдельный кулдаун.",
    mechanics: [
      {
        title: "Как выбрать мелодию",
        trigger: "ПКМ рогом в основной руке",
        text: "Посмотри название мелодии под именем рога в инвентаре и просто подуй в него. Если способность ещё перезаряжается, в actionbar покажется остаток секунд.",
        facts: ["8 мелодий", "отдельный КД"]
      }
    ],
    table: {
      headers: ["Мелодия", "Способность", "Что происходит в игре", "КД"],
      rows: [
        ["Ponder", "Зов стаи", "Телепортирует к тебе твоих волков, кошек и лошадей в радиусе 48 блоков.", "25 с", "#e6b450"],
        ["Sing", "Гимн бодрости", "Даёт тебе и игрокам рядом (18 бл.) Регенерацию I и Скорость I на 20 с.", "35 с", "#62bd43"],
        ["Seek", "Эхо охотника", "Подсвечивает контуром всех враждебных мобов в радиусе 40 блоков на 6 с.", "20 с", "#69c8e0"],
        ["Feel", "Дыхание покоя", "Успокаивает пчёл и пиглинов, ранит фантомов рядом и сбрасывает бессонницу.", "40 с", "#e6b450"],
        ["Admire", "Маяк сбора", "Запускает столб искр в небо и шлёт игрокам в радиусе 180 бл. стрелку и дистанцию.", "30 с", "#e6b450"],
        ["Call", "Штормовой рывок", "Скорость II игроку, а верхом - ускорение и Прыгучесть I маунту на 12 с.", "30 с", "#e6b450"],
        ["Yearn", "Шёпот рудника", "Ищет алмазы, древние обломки или спавнер рядом (12×8×12) и говорит сторону света.", "22 с", "#69c8e0"],
        ["Dream", "Песнь колыбели", "Сбрасывает таймер бессонницы у всех игроков рядом (18 бл.).", "45 с", "#62bd43"]
      ]
    }
  },
  {
    id: "brush",
    title: "Кисть и археология",
    category: "world",
    summary: "Чисти старые кирпичи и выкапывай из них реликвии, а заодно ухаживай за мобами.",
    mechanics: [
      {
        title: "Реставрация блоков",
        trigger: "3 раза ПКМ кистью по блоку",
        text: "Работает на треснувших каменных, сланцевых, незерских и чернокаменных кирпичах, замшелом булыжнике, замшелых и саманных кирпичах. После 3 махов блок становится целым и может дать лут: изумруд, аметист, медь, осколок эха, алмаз или редкий древний обломок в Незере.",
        facts: ["3 взмаха", "шанс: 35%"]
      },
      {
        title: "Анти-абуз трекер",
        trigger: "Работает сам",
        text: "Блоки, которые поставил игрок, пишутся в базу. Почистить их обратно в красивый вид можно, но халявный лут с них не выпадет.",
        facts: ["SQLite-трекер"]
      },
      {
        title: "Уход за мобами",
        trigger: "ПКМ кистью по мобу",
        text: "Сердечки для броненосца, черепахи, пчелы, кошки, овцы и кролика. Злые пчёлы успокаиваются, а с броненосца (15%) и черепахи (8%) можно стряхнуть лишний щиток.",
        facts: ["КД: 2 с", "мирит пчёл"]
      }
    ]
  },
  {
    id: "sniffer",
    title: "Нюхач-искатель",
    category: "world",
    summary: "Вместо двух бесполезных семян нюхач выкапывает награды под свой биом.",
    mechanics: [
      {
        title: "Биомные находки",
        trigger: "Нюхач копает сам",
        text: "Пустыня и бедлендс - золото и осколок вазы; джунгли и болота - изумруды, слизь и спороцвет; тайга и снега - аметист, синий лёд и ягоды; лес и луг - соты, светящиеся ягоды и изумруд. Ниже y = 0 есть шанс на Echo Shard или алмаз.",
        facts: ["замена: 65%", "ниже y=0: 20%"]
      }
    ]
  },
  {
    id: "copper_tech",
    title: "Медь и громоотводы",
    category: "base",
    summary: "Гроза заряжает громоотводы, а медная лампа рядом с аметистом отгоняет фантомов.",
    mechanics: [
      {
        title: "Заряд молнии и урожай",
        trigger: "Молния бьёт в громоотвод",
        text: "Держит заряд 3 минуты и сыплет искрами. Если рядом (до 4 бл.) стоит любой блок аметиста, молния сразу подращивает посевы в радиусе 8 блоков.",
        facts: ["заряд: 180 с", "рост: 8 бл."]
      },
      {
        title: "Разряд медным слитком",
        trigger: "ПКМ медью по заряду",
        text: "Забирает заряд и 1 медный слиток, выкидывает 2 пузырька опыта и даёт Скорость I на 15 секунд.",
        facts: ["1 слиток", "2 XP-бутылки"]
      },
      {
        title: "Анти-фантом лампа",
        trigger: "Горящая Copper Bulb + аметист (3 бл.)",
        text: "Фантомы в радиусе 20 блоков теряют цель и отлетают в облаке фиолетовых искр.",
        facts: ["радиус: 20 бл."]
      }
    ]
  },
  {
    id: "campfire",
    title: "Костры и привал",
    category: "base",
    summary: "Уютный отдых с регеном, цветной дым как ориентир базы и быстрая готовка.",
    mechanics: [
      {
        title: "Тёплый привал",
        trigger: "Постоять у горящего костра",
        text: "В радиусе 6 блоков обычный костёр включает Регенерацию I. Костёр душ ещё и снимает отравление, замедление, слабость и иссушение.",
        facts: ["радиус: 6 бл.", "чистит дебаффы"]
      },
      {
        title: "Цветной дым",
        trigger: "ПКМ красителем по костру",
        text: "Тратит 1 краситель и поднимает в небо цветной столб частиц - удобно отмечать лагерь без координат.",
        facts: ["16 цветов"]
      },
      {
        title: "Быстрая раскладка",
        trigger: "Shift + ПКМ едой по костру",
        text: "За одно нажатие заполняет все 4 слота костра сырым мясом, рыбой, картошкой или ламинарией.",
        facts: ["до 4 слотов"]
      }
    ]
  },
  {
    id: "bells_amethyst",
    title: "Колокол и аметист",
    category: "base",
    summary: "Колокол работает тревогой, а осколок аметиста запоминает к нему путь без /home.",
    mechanics: [
      {
        title: "Колокол-дозорный",
        trigger: "Ударить по колоколу",
        text: "Звуковая волна на 40 блоков подсвечивает враждебных мобов на 6 секунд и шлёт предупреждение игрокам рядом.",
        facts: ["радиус: 40 бл.", "6 с", "КД: 12 с"]
      },
      {
        title: "Аметистовый компас",
        trigger: "ПКМ Amethyst Shard по колоколу",
        text: "Один осколок запоминает координаты колокола. Нажимай ПКМ этим осколком в руке - снизу появятся стрелка, сторона света и дистанция до дома.",
        facts: ["в том же мире", "без /home"]
      }
    ]
  },
  {
    id: "decor",
    title: "Магия декора",
    category: "base",
    summary: "Быстрые удобства для строителей, магазинов и складов.",
    mechanics: [
      {
        title: "Невидимые рамки",
        trigger: "Shift + ПКМ ножницами по рамке",
        text: "Прячет рамку с предметом (работает и для светящихся). Если предмет выбить, рамка снова становится видимой - ничего не потеряется.",
        facts: ["возврат при снятии"]
      },
      {
        title: "Копирование табличек",
        trigger: "ПКМ пером / Shift + ПКМ пером",
        text: "Обычный клик запоминает все 4 строки, Shift + клик вставляет их на другую табличку. Уважает приваты WorldGuard.",
        facts: ["4 строки"]
      }
    ]
  },
  {
    id: "companions",
    title: "Питомцы и жители",
    category: "world",
    summary: "Бережное отношение к своим животным и нормальная перевозка жителей.",
    mechanics: [
      {
        title: "Поглаживание",
        trigger: "Shift + ПКМ пустой рукой",
        text: "Сердечки, короткий реген и показ HP + хозяина в actionbar для приручённых волков, кошек и лошадей.",
        facts: ["КД: 2.5 с"]
      },
      {
        title: "Защита от удара хозяина",
        trigger: "Работает само",
        text: "Ты больше не убьёшь случайно своего питомца - удар отменяется с предупреждением.",
        facts: ["в config.yml"]
      },
      {
        title: "Поводок на жителя",
        trigger: "ПКМ поводком по жителю",
        text: "Спокойно доводи жителя до нужной комнаты без лодок и рельсов. При желании отключается в конфиге.",
        facts: ["1 поводок", "КД: 2 с"]
      }
    ]
  },
  {
    id: "forgotten_mobs",
    title: "Забытые мобы и вещи",
    category: "world",
    summary: "Полезные эффекты для вещей, о которых обычно забывают через час игры.",
    mechanics: [
      {
        title: "Кроличья лапка",
        trigger: "Rabbit Foot в левой руке",
        text: "Режет урон от падения на 25%, даёт +15% удачи при чистке блоков кистью и слегка повышает шанс послания в бутылке.",
        facts: ["-25% падение", "+15% лут"]
      },
      {
        title: "Панцирь черепахи",
        trigger: "Turtle Helmet в воде",
        text: "Во время плавания регулярно продлевает Грацию дельфина I.",
        facts: ["автоматически"]
      },
      {
        title: "Парашют из мембраны",
        trigger: "ПКМ Phantom Membrane в падении",
        text: "При падении глубже 6 блоков тратит 1 мембрану и даёт Плавное падение на 5 секунд с облаком.",
        facts: ["> 6 бл.", "5 с", "КД: 4 с"]
      },
      {
        title: "Летучая мышь-разведчик",
        trigger: "ПКМ Glow Berries по мыши",
        text: "Рисует след частиц к ближайшему сундуку, алмазной руде, спавнеру или древним обломкам в радиусе 18 блоков.",
        facts: ["1 ягода", "КД: 10 с"]
      }
    ]
  },
  {
    id: "ocean",
    title: "Тайны океана",
    category: "world",
    summary: "Небольшие находки на рыбалке и морской компас.",
    mechanics: [
      {
        title: "Послание в бутылке",
        trigger: "Ловить рыбу удочкой",
        text: "С шансом 8% (в грозу в 1.5 раза чаще) приходит подписанная книга с историей и ориентиром неподалёку.",
        facts: ["шанс: 8%", "в грозу: ×1.5"]
      },
      {
        title: "Зов наутилуса",
        trigger: "ПКМ Nautilus Shell",
        text: "Ищет ближайший океанский биом в радиусе до 512 блоков и показывает стрелку, сторону света и дистанцию.",
        facts: ["до 512 бл.", "КД: 15 с"]
      }
    ]
  },
  {
    id: "codex",
    title: "Кодекс /vr и настройки",
    category: "ui",
    summary: "Вся шпаргалка прямо в игре - не нужно выходить в браузер.",
    mechanics: [
      {
        title: "Игровое меню",
        trigger: "Команда /vr",
        text: "Показывает все 12 модулей. ЛКМ открывает карточки фишек, ПКМ включает или выключает модуль лично для тебя.",
        facts: ["не мешает другим"]
      },
      {
        title: "Настройки и админ-тумблеры",
        trigger: "/vr settings или кнопка внутри",
        text: "Личные тумблеры actionbar, звуков и 3D-пингов хранятся в SQLite/MySQL. Операторы могут выключать модули на всём сервере без рестарта.",
        facts: ["сохранение в БД"]
      }
    ]
  }
];

const modulesContainer = document.getElementById("modulesContainer");
const moduleNav = document.getElementById("moduleNav");
const searchInput = document.getElementById("searchInput");
const resultCount = document.getElementById("resultCount");
const emptyState = document.getElementById("emptyState");
const chips = Array.from(document.querySelectorAll(".chip"));
const sidebar = document.getElementById("sidebar");
const navToggle = document.getElementById("navToggle");
const drawerClose = document.getElementById("drawerClose");
const backdrop = document.getElementById("backdrop");
const toast = document.getElementById("toast");
const toastSub = document.getElementById("toastSub");
const copyTimers = new WeakMap();
let toastTimer;

let activeCategory = "all";

function escapeHtml(text) {
  return String(text)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function showToast(cmd) {
  toastSub.textContent = cmd;
  toast.classList.add("is-open");
  if (toastTimer) {
    clearTimeout(toastTimer);
  }
  toastTimer = setTimeout(() => {
    toast.classList.remove("is-open");
  }, 1900);
}

function renderSidebarNav() {
  moduleNav.innerHTML = MODULES.map(
    (mod) => `<a href="#${mod.id}" class="nav-link" data-nav="${mod.id}">${ICONS[mod.id] || ""}<span>${escapeHtml(mod.title)}</span></a>`
  ).join("");
}

function renderModule(mod, index) {
  const mechanicsHtml = mod.mechanics
    .map((m) => {
      const facts = m.facts && m.facts.length
        ? `<ul class="mech-facts">${m.facts.map((f) => `<li>${escapeHtml(f)}</li>`).join("")}</ul>`
        : "";
      return `
        <article class="mechanic-row">
          <div class="mech-left">
            <div class="mech-title">${escapeHtml(m.title)}</div>
            <div class="mech-trigger">${escapeHtml(m.trigger)}</div>
          </div>
          <div class="mech-right">
            <p>${escapeHtml(m.text)}</p>
            ${facts}
          </div>
        </article>`;
    })
    .join("");

  let tableHtml = "";
  if (mod.table) {
    const head = mod.table.headers.map((h) => `<th>${escapeHtml(h)}</th>`).join("");
    const body = mod.table.rows
      .map((row) => {
        const dotColor = row[4] || "#e6b450";
        return `<tr>
          <td><span class="horn-dot" style="background:${dotColor}"></span><code>${escapeHtml(row[0])}</code></td>
          <td>${escapeHtml(row[1])}</td>
          <td>${escapeHtml(row[2])}</td>
          <td><code>${escapeHtml(row[3])}</code></td>
        </tr>`;
      })
      .join("");
    tableHtml = `
      <div class="table-scroll">
        <table class="data-table">
          <thead><tr>${head}</tr></thead>
          <tbody>${body}</tbody>
        </table>
      </div>`;
  }

  return `
    <section class="slab module-section reveal" id="${mod.id}" data-category="${mod.category}" style="transition-delay:${Math.min(index * 35, 140)}ms">
      <div class="slab-head">
        <div class="slab-title-wrap">
          <div class="pixel-badge" aria-hidden="true">${ICONS[mod.id] || ""}</div>
          <div>
            <h2>${escapeHtml(mod.title)}</h2>
            <span class="module-key">${escapeHtml(mod.id)}</span>
          </div>
        </div>
      </div>
      <p class="module-summary">${escapeHtml(mod.summary)}</p>
      <div class="mechanics-list">${mechanicsHtml}</div>
      ${tableHtml}
    </section>`;
}

function matchesQuery(mod, query) {
  if (!query) {
    return true;
  }
  const haystack = [
    mod.id,
    mod.title,
    mod.summary,
    ...mod.mechanics.flatMap((m) => [m.title, m.trigger, m.text, ...(m.facts || [])]),
    ...(mod.table ? mod.table.rows.flat() : [])
  ]
    .join(" ")
    .toLowerCase();
  return haystack.includes(query);
}

function renderList() {
  const query = searchInput.value.trim().toLowerCase();
  const filtered = MODULES.filter((mod) => {
    const catOk = activeCategory === "all" || mod.category === activeCategory;
    return catOk && matchesQuery(mod, query);
  });

  modulesContainer.innerHTML = filtered.map((mod, idx) => renderModule(mod, idx)).join("");
  emptyState.hidden = filtered.length !== 0;
  resultCount.textContent = filtered.length === MODULES.length
    ? `${filtered.length} модулей`
    : `найдено ${filtered.length} из ${MODULES.length}`;

  for (const link of moduleNav.querySelectorAll(".nav-link")) {
    const visible = filtered.some((m) => m.id === link.dataset.nav);
    link.style.opacity = visible ? "1" : "0.35";
  }

  observeReveals();
  observeSections();
}

let revealObserver;
let sectionObserver;

function observeReveals() {
  if (revealObserver) {
    revealObserver.disconnect();
  }
  const nodes = document.querySelectorAll(".reveal");
  if (!("IntersectionObserver" in window)) {
    nodes.forEach((n) => n.classList.add("is-visible"));
    return;
  }
  revealObserver = new IntersectionObserver(
    (entries) => {
      for (const entry of entries) {
        if (entry.isIntersecting) {
          entry.target.classList.add("is-visible");
          revealObserver.unobserve(entry.target);
        }
      }
    },
    { threshold: 0.06, rootMargin: "0px 0px -24px 0px" }
  );
  nodes.forEach((n) => revealObserver.observe(n));
}

function observeSections() {
  if (sectionObserver) {
    sectionObserver.disconnect();
  }
  const targets = document.querySelectorAll(".hero, .module-section, .doc-section");
  const links = document.querySelectorAll(".sidebar .nav-link");
  sectionObserver = new IntersectionObserver(
    (entries) => {
      for (const entry of entries) {
        if (!entry.isIntersecting) {
          continue;
        }
        const id = entry.target.id;
        for (const link of links) {
          link.classList.toggle("active", link.getAttribute("href") === `#${id}`);
        }
      }
    },
    { rootMargin: "-16% 0px -70% 0px", threshold: 0 }
  );
  targets.forEach((t) => sectionObserver.observe(t));
}

function setDrawer(open) {
  sidebar.classList.toggle("is-open", open);
  backdrop.hidden = !open;
  navToggle.setAttribute("aria-expanded", String(open));
}

for (const chip of chips) {
  chip.addEventListener("click", () => {
    activeCategory = chip.dataset.filter;
    chips.forEach((c) => c.classList.toggle("is-active", c === chip));
    renderList();
  });
}

searchInput.addEventListener("input", renderList);

document.addEventListener("keydown", (event) => {
  if (event.key === "/" && document.activeElement !== searchInput && document.activeElement.tagName !== "INPUT") {
    event.preventDefault();
    searchInput.focus();
  } else if (event.key === "Escape") {
    if (sidebar.classList.contains("is-open")) {
      setDrawer(false);
    } else if (document.activeElement === searchInput) {
      searchInput.value = "";
      searchInput.blur();
      renderList();
    }
  }
});

document.addEventListener("click", (event) => {
  const copyBtn = event.target.closest(".copy-btn");
  if (copyBtn) {
    const text = copyBtn.dataset.copy;
    navigator.clipboard?.writeText(text).catch(() => {});
    if (!copyBtn.dataset.label) {
      copyBtn.dataset.label = copyBtn.textContent;
    }
    const prevTimer = copyTimers.get(copyBtn);
    if (prevTimer) {
      clearTimeout(prevTimer);
    }
    copyBtn.textContent = "Скопировано";
    copyBtn.classList.add("copied");
    showToast(text);
    const timer = setTimeout(() => {
      copyBtn.textContent = copyBtn.dataset.label;
      copyBtn.classList.remove("copied");
      copyTimers.delete(copyBtn);
    }, 1500);
    copyTimers.set(copyBtn, timer);
    return;
  }

  const navLink = event.target.closest(".sidebar .nav-link");
  if (navLink && window.innerWidth <= 960) {
    setDrawer(false);
  }
});

navToggle.addEventListener("click", () => setDrawer(!sidebar.classList.contains("is-open")));
drawerClose.addEventListener("click", () => setDrawer(false));
backdrop.addEventListener("click", () => setDrawer(false));

renderSidebarNav();
renderList();
