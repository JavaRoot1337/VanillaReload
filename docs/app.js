const TEX = (name) => `assets/tex/${name}.png`;

const MODULES = [
  {
    id: "spyglass",
    short: "Труба",
    title: "Подзорная труба",
    icon: "spyglass",
    category: "scout",
    summary: "Обычная труба превращается в сканер мобов, 3D-метку для друзей и эхо-радар через стену.",
    mechanics: [
      {
        title: "Сканер цели",
        trigger: "Зажать ПКМ с трубой и навести",
        text: "Показывает полоску HP и дистанцию в actionbar. Для лошадей, ослов и мулов выводит скорость (м/с) и высоту прыжка. Для жителей - профессию и уровень.",
        recipe: ["spyglass", "+", "ender_eye", "→", "HP / статы"],
        facts: ["48 бл.", "без спама"]
      },
      {
        title: "3D-пинг для тимы",
        trigger: "Shift + ЛКМ или ЛКМ в прицеле",
        text: "Ставит светящуюся метку над мобом или блоком и подсвечивает цель контуром. Видят все игроки в радиусе 64 блоков (отключается в /vr settings).",
        recipe: ["spyglass", "→", "Метка 8с"],
        facts: ["64 бл.", "КД 5 с"]
      },
      {
        title: "Эхо-сканер",
        trigger: "Echo Shard в левой руке + ЛКМ",
        text: "Тратит 1 осколок эха, подсвечивает врагов в конусе впереди и сообщает, если по курсу есть сундук, алмазная руда, древние обломки или спавнер.",
        recipe: ["echo_shard", "+", "spyglass", "→", "Радар"],
        facts: ["28 бл.", "КД 20 с"]
      }
    ]
  },
  {
    id: "goat_horn",
    title: "Козьи рога",
    short: "Рога",
    icon: "goat_horn",
    category: "scout",
    summary: "Все 8 стандартных мелодий козьего рога получили отдельные способности, волну частиц и свой кулдаун.",
    mechanics: [
      {
        title: "Как использовать",
        trigger: "ПКМ рогом в руке",
        text: "Просто посмотри название мелодии под именем рога в инвентаре и подуй в него. Если ещё перезаряжается - actionbar подскажет остаток секунд.",
        recipe: ["goat_horn", "→", "8 эффектов"],
        facts: ["свой КД у каждой"]
      }
    ],
    horns: [
      { key: "Ponder", name: "Зов стаи", desc: "Подзывает твоих волков, кошек и лошадей в радиусе 48 бл.", cd: "25 с" },
      { key: "Sing", name: "Гимн бодрости", desc: "Регенерация I и Скорость I игрокам рядом (18 бл.) на 20 с.", cd: "35 с" },
      { key: "Seek", name: "Эхо охотника", desc: "Подсвечивает враждебных мобов в радиусе 40 бл. на 6 с.", cd: "20 с" },
      { key: "Feel", name: "Дыхание покоя", desc: "Успокаивает пчёл и пиглинов, ранит фантомов, сбрасывает сон.", cd: "40 с" },
      { key: "Admire", name: "Маяк сбора", desc: "Столб искр в небо и стрелка с дистанцией игрокам в 180 бл.", cd: "30 с" },
      { key: "Call", name: "Штормовой рывок", desc: "Скорость II игроку и рывок с Прыгучестью I маунту на 12 с.", cd: "30 с" },
      { key: "Yearn", name: "Шёпот рудника", desc: "Ищет алмазы, древние обломки и спавнер рядом (12×8×12).", cd: "22 с" },
      { key: "Dream", name: "Песнь колыбели", desc: "Сбрасывает таймер бессонницы всем игрокам рядом (18 бл.).", cd: "45 с" }
    ]
  },
  {
    id: "brush",
    title: "Кисть и археология",
    short: "Кисть",
    icon: "brush",
    category: "world",
    summary: "Чистка треснувших и замшелых кирпичей с наградами и заботливый уход за животными.",
    mechanics: [
      {
        title: "Реставрация блоков",
        trigger: "3 раза ПКМ кистью по блоку",
        text: "Треснувшие каменные, сланцевые, незерские и чернокаменные кирпичи, замшелый булыжник и саман. Становятся целыми и дают шанс выкопать изумруд, алмаз, Echo Shard или древний обломок. Блоки игроков трекаются в SQLite.",
        recipe: ["cracked_stone_bricks", "+", "brush", "→", "stone_bricks"],
        facts: ["3 взмаха", "35% лут"]
      },
      {
        title: "Уход за мобами",
        trigger: "ПКМ кистью по животному",
        text: "Гладь броненосца, черепаху, пчелу, кошку, овцу или кролика. Злые пчёлы успокаиваются, а с броненосца (15%) и черепахи (8%) падает щиток.",
        recipe: ["brush", "+", "armadillo_scute", "→", "turtle_scute"],
        facts: ["КД 2 с", "мирит пчёл"]
      }
    ]
  },
  {
    id: "sniffer",
    title: "Нюхач-искатель",
    short: "Нюхач",
    icon: "sniffer_egg",
    category: "world",
    summary: "Вместо скучных семян нюхач выкапывает награду под биом, а ниже y = 0 может принести Echo Shard.",
    mechanics: [
      {
        title: "Биомные реликвии",
        trigger: "Нюхач копает землю сам",
        text: "Пустыня и бедлендс - золото и осколок вазы; джунгли и болота - изумруды, слизь и спороцвет; тайга - аметист и синий лёд; лес и луг - соты и ягоды. Ниже y = 0 есть шанс на Echo Shard или алмаз.",
        recipe: ["sniffer_egg", "→", "echo_shard"],
        facts: ["замена 65%", "y < 0: 20%"]
      }
    ]
  },
  {
    id: "copper_tech",
    title: "Медь и молнии",
    short: "Медь",
    icon: "lightning_rod",
    category: "base",
    summary: "Гроза заряжает громоотводы, а горящая медная лампа рядом с аметистом отгоняет фантомов.",
    mechanics: [
      {
        title: "Заряд молнии и урожай",
        trigger: "Молния бьёт в громоотвод",
        text: "Держит заряд 3 минуты и сыплет искрами. Если рядом (до 4 бл.) есть любой аметистовый блок, молния подращивает посевы в радиусе 8 блоков.",
        recipe: ["lightning_rod", "+", "amethyst_block", "→", "Рост 8бл"],
        facts: ["180 с заряд"]
      },
      {
        title: "Разряд медным слитком",
        trigger: "ПКМ медью по заряду",
        text: "Тратит заряд и 1 слиток меди, выдаёт 2 пузырька опыта и Скорость I на 15 секунд.",
        recipe: ["copper_ingot", "+", "lightning_rod", "→", "experience_bottle"],
        facts: ["×2 XP", "Скорость 15с"]
      },
      {
        title: "Анти-фантом лампа",
        trigger: "Горящая Copper Bulb + аметист",
        text: "Фантомы в радиусе 20 блоков теряют цель и отлетают в фиолетовых искрах.",
        recipe: ["copper_bulb_lit", "+", "amethyst_block", "→", "Щит 20бл"],
        facts: ["автоматически"]
      }
    ]
  },
  {
    id: "campfire",
    title: "Костры и привал",
    short: "Костёр",
    icon: "campfire",
    category: "base",
    summary: "Регенерация у огня, очищение у костра душ, цветной дым как маяк и быстрая раскладка еды.",
    mechanics: [
      {
        title: "Тёплый привал",
        trigger: "Постоять рядом с огнём (6 бл.)",
        text: "Обычный костёр мягко лечит (Регенерация I). Костёр душ ещё и снимает отравление, замедление, слабость и иссушение.",
        recipe: ["soul_campfire", "→", "Очищение"],
        facts: ["6 бл."]
      },
      {
        title: "Цветной дым",
        trigger: "ПКМ красителем по костру",
        text: "Поднимает высокий столб цветных частиц - удобно находить базу без координат. Работает со всеми 16 цветами.",
        recipe: ["campfire", "+", "light_blue_dye", "→", "Дым-маяк"],
        facts: ["16 цветов"]
      },
      {
        title: "Раскладка еды",
        trigger: "Shift + ПКМ едой по костру",
        text: "Сразу кладёт сырое мясо, рыбу, картошку или ламинарию на все 4 свободных слота.",
        recipe: ["campfire", "+", "beef", "→", "4 слота"],
        facts: ["за 1 клик"]
      }
    ]
  },
  {
    id: "bells_amethyst",
    title: "Колокол и аметист",
    short: "Колокол",
    icon: "bell",
    category: "base",
    summary: "Тревога базы с подсветкой угроз и привязываемый аметистовый компас домой без /home.",
    mechanics: [
      {
        title: "Колокол-дозорный",
        trigger: "Ударить по колоколу",
        text: "Звуковая волна на 40 блоков подсвечивает враждебных мобов на 6 секунд и предупреждает игроков рядом.",
        recipe: ["bell", "→", "Подсветка"],
        facts: ["40 бл.", "КД 12 с"]
      },
      {
        title: "Аметистовый компас",
        trigger: "ПКМ Amethyst Shard по колоколу",
        text: "Один осколок запоминает координаты колокола. Кликай им в руке - снизу появятся стрелка, сторона света и дистанция до дома.",
        recipe: ["amethyst_shard", "+", "bell", "→", "Компас дома"],
        facts: ["без /home"]
      }
    ]
  },
  {
    id: "decor",
    title: "Магия декора",
    short: "Декор",
    icon: "glow_item_frame",
    category: "base",
    summary: "Удобства для строителей, магазинов и аккуратных складов.",
    mechanics: [
      {
        title: "Невидимые рамки",
        trigger: "Shift + ПКМ ножницами",
        text: "Прячет рамку с предметом (включая светящуюся). Когда предмет выбьют, рамка снова становится видимой.",
        recipe: ["shears", "+", "item_frame", "→", "Невидимая"],
        facts: ["без потери"]
      },
      {
        title: "Копирование табличек",
        trigger: "ПКМ / Shift + ПКМ пером",
        text: "Клик пером копирует все 4 строки, Shift + клик вставляет их на другую табличку. Приваты соблюдаются.",
        recipe: ["feather", "+", "oak_sign", "→", "Копия 4 строк"],
        facts: ["WorldGuard OK"]
      }
    ]
  },
  {
    id: "companions",
    title: "Питомцы и жители",
    short: "Питомцы",
    icon: "lead",
    category: "world",
    summary: "Забота о приручённых животных, защита от случайного удара и поводок на жителя.",
    mechanics: [
      {
        title: "Поглаживание и защита",
        trigger: "Shift + ПКМ пустой рукой",
        text: "Даёт сердечки, короткий реген и показывает HP с владельцем. Хозяин не может случайно ударить своего волка, кошку или лошадь.",
        recipe: ["bone", "→", "Реген + щит"],
        facts: ["КД 2.5 с"]
      },
      {
        title: "Поводок на жителя",
        trigger: "ПКМ поводком по жителю",
        text: "Позволяет спокойно перевести жителя без лодок и рельсов. Отключается параметром companions.villager-leash: false.",
        recipe: ["lead", "→", "Перевозка"],
        facts: ["КД 2 с"]
      }
    ]
  },
  {
    id: "forgotten_mobs",
    title: "Забытые мобы и вещи",
    short: "Мобы",
    icon: "rabbit_foot",
    category: "world",
    summary: "Полезные эффекты для предметов и мобов, о которых обычно забывают.",
    mechanics: [
      {
        title: "Кроличья лапка",
        trigger: "Rabbit Foot в левой руке",
        text: "Режет урон от падения на 25%, даёт +15% удачи при чистке блоков кистью и слегка повышает шанс бутылки на рыбалке.",
        recipe: ["rabbit_foot", "→", "-25% падение"],
        facts: ["+15% лут"]
      },
      {
        title: "Шлем черепахи и мембрана",
        trigger: "Вода / ПКМ в падении (>6 бл.)",
        text: "Шлем черепахи продлевает Грацию дельфина I в воде. Мембрана фантома в воздухе срабатывает как парашют на 5 секунд.",
        recipe: ["phantom_membrane", "→", "Парашют 5с"],
        facts: ["turtle_helmet OK"]
      },
      {
        title: "Летучая мышь-разведчик",
        trigger: "ПКМ Glow Berries по мыши",
        text: "Прокладывает след частиц к ближайшему сундуку, алмазам, спавнеру или древним обломкам (18 бл.).",
        recipe: ["glow_berries", "→", "diamond"],
        facts: ["КД 10 с"]
      }
    ]
  },
  {
    id: "ocean",
    title: "Тайны океана",
    short: "Океан",
    icon: "nautilus_shell",
    category: "world",
    summary: "Морские находки на рыбалке и поиск океана по раковине наутилуса.",
    mechanics: [
      {
        title: "Послание в бутылке",
        trigger: "Ловить рыбу удочкой",
        text: "Шанс 8% (в грозу в 1.5 раза выше) выловить подписанную книгу с короткой историей и ориентиром неподалёку.",
        recipe: ["fishing_rod", "→", "written_book"],
        facts: ["8%", "гроза ×1.5"]
      },
      {
        title: "Зов наутилуса",
        trigger: "ПКМ Nautilus Shell в руке",
        text: "Ищет ближайший океанский биом до 512 блоков и показывает стрелку, сторону света и дистанцию.",
        recipe: ["nautilus_shell", "→", "Компас моря"],
        facts: ["512 бл.", "КД 15 с"]
      }
    ]
  },
  {
    id: "codex",
    title: "Кодекс /vr",
    short: "Кодекс",
    icon: "book",
    category: "ui",
    summary: "Вся эта шпаргалка есть прямо внутри игры - вместе с личными и админ-тумблерами.",
    mechanics: [
      {
        title: "Игровое меню и настройки",
        trigger: "/vr или /vr settings",
        text: "ЛКМ открывает карточки фишек модуля, ПКМ включает или выключает модуль лично для тебя. У админа внутри есть переключатель на весь сервер.",
        recipe: ["comparator", "→", "SQLite / MySQL"],
        facts: ["без рестарта"]
      }
    ]
  }
];

const invGrid = document.getElementById("invGrid");
const inspector = document.getElementById("inspector");
const manualGrid = document.getElementById("manualGrid");
const searchInput = document.getElementById("searchInput");
const emptyMsg = document.getElementById("emptyMsg");
const filterChips = Array.from(document.querySelectorAll(".tab-chip"));
const toast = document.getElementById("toast");
const toastCmd = document.getElementById("toastCmd");
const copyTimers = new WeakMap();

let selectedId = MODULES[0].id;
let activeCategory = "all";
let toastTimer;

const KNOWN_TEX = new Set([
  "spyglass", "goat_horn", "brush", "sniffer_egg", "lightning_rod", "campfire",
  "soul_campfire", "bell", "glow_item_frame", "item_frame", "lead", "rabbit_foot",
  "nautilus_shell", "book", "written_book", "echo_shard", "amethyst_shard",
  "copper_ingot", "feather", "shears", "phantom_membrane", "turtle_helmet",
  "glow_berries", "experience_bottle", "emerald", "diamond", "name_tag",
  "light_blue_dye", "beef", "comparator", "armadillo_scute", "turtle_scute",
  "fishing_rod", "oak_sign", "bone", "ender_eye", "ancient_debris", "glass_bottle",
  "cracked_stone_bricks", "stone_bricks", "copper_bulb_lit", "amethyst_block"
]);

function escapeHtml(value) {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function renderRecipe(tokens) {
  if (!tokens || !tokens.length) {
    return "";
  }
  const html = tokens
    .map((tok) => {
      if (tok === "+" || tok === "→") {
        return `<span class="r-op">${tok}</span>`;
      }
      if (KNOWN_TEX.has(tok)) {
        return `<span class="r-slot"><img class="pix" src="${TEX(tok)}" alt="" width="24" height="24"></span>`;
      }
      return `<span class="r-out">${escapeHtml(tok)}</span>`;
    })
    .join("");
  return `<div class="recipe-bar">${html}</div>`;
}

function renderSlots() {
  invGrid.innerHTML = MODULES.map((mod) => {
    const selected = mod.id === selectedId;
    return `
      <button type="button" role="tab" aria-selected="${selected}" class="inv-slot ${selected ? "is-selected" : ""}" data-id="${mod.id}">
        <img class="pix" src="${TEX(mod.icon)}" alt="" width="36" height="36">
        <span class="inv-slot-name">${escapeHtml(mod.short)}</span>
      </button>`;
  }).join("");
}

function renderInspector() {
  const mod = MODULES.find((m) => m.id === selectedId) || MODULES[0];
  const cardsHtml = mod.mechanics
    .map((m) => {
      const facts = (m.facts || []).map((f) => `<span>${escapeHtml(f)}</span>`).join("");
      return `
        <article class="mech-card">
          ${renderRecipe(m.recipe)}
          <h3>${escapeHtml(m.title)}</h3>
          <div class="mech-trigger">${escapeHtml(m.trigger)}</div>
          <p>${escapeHtml(m.text)}</p>
          <div class="fact-line">${facts}</div>
        </article>`;
    })
    .join("");

  let hornsHtml = "";
  if (mod.horns) {
    hornsHtml = `<div class="horn-grid">${mod.horns
      .map(
        (h) => `
          <div class="horn-row">
            <div>
              <strong><code>${escapeHtml(h.key)}</code> - ${escapeHtml(h.name)}</strong>
              <p>${escapeHtml(h.desc)}</p>
            </div>
            <span class="horn-cd">${escapeHtml(h.cd)}</span>
          </div>`
      )
      .join("")}</div>`;
  }

  inspector.innerHTML = `
    <div class="insp-header">
      <div class="insp-pedestal">
        <img class="pix" src="${TEX(mod.icon)}" alt="" width="52" height="52">
      </div>
      <div class="insp-meta">
        <h2>${escapeHtml(mod.title)}</h2>
        <p>${escapeHtml(mod.summary)}</p>
        <span class="insp-id">modules.${escapeHtml(mod.id)}</span>
      </div>
    </div>
    <div class="insp-cards">${cardsHtml}</div>
    ${hornsHtml}
  `;
  inspector.style.animation = "none";
  void inspector.offsetWidth;
  inspector.style.animation = "";
}

function matchesQuery(mod, query) {
  if (!query) {
    return true;
  }
  const haystack = [
    mod.id,
    mod.title,
    mod.short,
    mod.summary,
    ...mod.mechanics.flatMap((m) => [m.title, m.trigger, m.text, ...(m.facts || [])]),
    ...(mod.horns ? mod.horns.flatMap((h) => [h.key, h.name, h.desc]) : [])
  ]
    .join(" ")
    .toLowerCase();
  return haystack.includes(query);
}

function renderManual() {
  const query = searchInput.value.trim().toLowerCase();
  const list = MODULES.filter((mod) => {
    const catOk = activeCategory === "all" || mod.category === activeCategory;
    return catOk && matchesQuery(mod, query);
  });

  manualGrid.innerHTML = list
    .map((mod) => {
      const items = mod.mechanics.map((m) => `<li>${escapeHtml(m.title)}</li>`).join("");
      const extra = mod.horns ? `<li>8 отдельных мелодий и кулдаунов</li>` : "";
      return `
        <article class="manual-card" data-open="${mod.id}">
          <div class="manual-card-head">
            <div class="manual-icon-box">
              <img class="pix" src="${TEX(mod.icon)}" alt="" width="30" height="30">
            </div>
            <div>
              <h3>${escapeHtml(mod.title)}</h3>
              <span>${escapeHtml(mod.id)}</span>
            </div>
          </div>
          <p>${escapeHtml(mod.summary)}</p>
          <ul class="manual-list">${items}${extra}</ul>
          <span class="manual-open">Открыть в инвентаре →</span>
        </article>`;
    })
    .join("");

  emptyMsg.hidden = list.length !== 0;

  if (query && list.length > 0 && !list.some((m) => m.id === selectedId)) {
    selectedId = list[0].id;
    renderSlots();
    renderInspector();
  }
}

function selectModule(id, shouldScroll) {
  selectedId = id;
  renderSlots();
  renderInspector();
  if (shouldScroll) {
    document.getElementById("workbench").scrollIntoView({ behavior: "smooth", block: "start" });
  }
}

function showToast(cmd) {
  toastCmd.textContent = cmd;
  toast.classList.add("is-open");
  if (toastTimer) {
    clearTimeout(toastTimer);
  }
  toastTimer = setTimeout(() => {
    toast.classList.remove("is-open");
  }, 1900);
}

invGrid.addEventListener("click", (event) => {
  const slot = event.target.closest(".inv-slot");
  if (slot) {
    selectModule(slot.dataset.id, false);
  }
});

manualGrid.addEventListener("click", (event) => {
  const card = event.target.closest(".manual-card");
  if (card) {
    selectModule(card.dataset.open, true);
  }
});

for (const chip of filterChips) {
  chip.addEventListener("click", () => {
    activeCategory = chip.dataset.filter;
    filterChips.forEach((c) => c.classList.toggle("is-active", c === chip));
    renderManual();
  });
}

searchInput.addEventListener("input", renderManual);

document.addEventListener("keydown", (event) => {
  if (event.key === "/" && document.activeElement !== searchInput) {
    event.preventDefault();
    searchInput.focus();
    return;
  }
  if (event.key === "Escape" && document.activeElement === searchInput) {
    searchInput.value = "";
    searchInput.blur();
    renderManual();
    return;
  }
  if (document.activeElement === searchInput) {
    return;
  }
  if (event.key === "ArrowRight" || event.key === "ArrowLeft") {
    const idx = MODULES.findIndex((m) => m.id === selectedId);
    const next = event.key === "ArrowRight"
      ? (idx + 1) % MODULES.length
      : (idx - 1 + MODULES.length) % MODULES.length;
    selectModule(MODULES[next].id, false);
  }
});

document.addEventListener("click", (event) => {
  const copyBtn = event.target.closest(".copy-btn");
  if (!copyBtn) {
    return;
  }
  const cmd = copyBtn.dataset.copy;
  navigator.clipboard?.writeText(cmd).catch(() => {});
  if (!copyBtn.dataset.label) {
    copyBtn.dataset.label = copyBtn.textContent;
  }
  const prev = copyTimers.get(copyBtn);
  if (prev) {
    clearTimeout(prev);
  }
  copyBtn.textContent = "Скопировано";
  copyBtn.classList.add("copied");
  showToast(cmd);
  const timer = setTimeout(() => {
    copyBtn.textContent = copyBtn.dataset.label;
    copyBtn.classList.remove("copied");
    copyTimers.delete(copyBtn);
  }, 1500);
  copyTimers.set(copyBtn, timer);
});

renderSlots();
renderInspector();
renderManual();
