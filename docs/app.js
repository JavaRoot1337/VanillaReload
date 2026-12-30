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
        text: "Пока смотришь в трубу на моба или игрока, снизу экрана появляется полоска здоровья и расстояние до цели. Для лошадей, ослов и мулов дополнительно видны точная скорость (м/с) и высота прыжка в блоках. Для жителей - профессия и уровень.",
        facts: ["дистанция: 48 бл.", "без спама в чат"]
      },
      {
        title: "3D-метка (пинг) для тимы",
        trigger: "Shift + ЛКМ или ЛКМ в прицеле",
        text: "Над выбранным мобом или блоком появляется светящаяся метка с названием и дистанцией, а сама цель подсвечивается контуром. Метку видят все игроки в радиусе 64 блоков (отключается в /vr settings).",
        facts: ["радиус: 64 бл.", "длительность: 8 с", "кулдаун: 5 с"]
      },
      {
        title: "Эхо-сканер",
        trigger: "Echo Shard в левой руке + ЛКМ с трубой",
        text: "Тратит 1 осколок эха, пускает вперёд луч частиц и подсвечивает враждебных мобов в конусе перед тобой. Заодно сообщает, если прямо по курсу за стеной есть сундук, алмазная руда, древние обломки или спавнер.",
        facts: ["дальность: 28 бл.", "кулдаун: 20 с", "расход: 1 осколок"]
      }
    ]
  },
  {
    id: "goat_horn",
    title: "Козьи рога",
    category: "scout",
    summary: "Каждая из 8 стандартных мелодий козьего рога получила своё отдельное действие, кольцо частиц и независимый кулдаун.",
    mechanics: [
      {
        title: "Как определить мелодию",
        trigger: "ПКМ рогом в основной руке",
        text: "Наведи на рог в инвентаре и посмотри на название мелодии под именем предмета. Просто подуй в него, чтобы запустить эффект. Если он ещё перезаряжается, в actionbar покажется остаток секунд.",
        facts: ["8 мелодий", "отдельный кулдаун на каждую"]
      }
    ],
    table: {
      headers: ["Мелодия", "Название", "Что делает простым языком", "КД"],
      rows: [
        ["Ponder", "Зов стаи", "Телепортирует к тебе твоих приручённых волков, кошек и лошадей в радиусе 48 блоков.", "25 с"],
        ["Sing", "Гимн бодрости", "Даёт тебе и игрокам в радиусе 18 блоков Регенерацию I и Скорость I на 20 секунд.", "35 с"],
        ["Seek", "Эхо охотника", "Подсвечивает контуром всех враждебных мобов в радиусе 40 блоков на 6 секунд.", "20 с"],
        ["Feel", "Дыхание покоя", "Успокаивает злых пчёл и пиглинов, ранит фантомов рядом и сбрасывает бессонницу.", "40 с"],
        ["Admire", "Маяк сбора", "Поднимает высокий столб искр в небо и шлёт игрокам в радиусе 180 блоков стрелку и дистанцию.", "30 с"],
        ["Call", "Штормовой рывок", "Даёт Скорость II игроку, а если ты верхом - ускорение и Прыгучесть I маунту на 12 секунд.", "30 с"],
        ["Yearn", "Шёпот рудника", "Ищет алмазы, древние обломки или спавнер рядом (12×8×12) и говорит сторону света.", "22 с"],
        ["Dream", "Песнь колыбели", "Сбрасывает таймер бессонницы у всех игроков рядом (18 бл.), чтобы не прилетали фантомы.", "45 с"]
      ]
    }
  },
  {
    id: "brush",
    title: "Кисть и археология",
    category: "world",
    summary: "Кистью можно не только сметать песок, но и чистить старые кирпичи, находя в них ресурсы, а также гладить мобов.",
    mechanics: [
      {
        title: "Реставрация блоков",
        trigger: "3 раза ПКМ кистью по блоку",
        text: "Работает на треснувших каменных, сланцевых, незерских и чернокаменных кирпичах, замшелом булыжнике, замшелых кирпичах и саманных кирпичах. После 3 махов блок становится целым и с шансом выпадает находка: в обычном мире - изумруд, аметист, медь или глина; в глубине - осколок эха, алмаз или железо; в Незере - золото, кварц или редкий древний обломок.",
        facts: ["взмахов: 3", "базовый шанс: 35%"]
      },
      {
        title: "Защита от фарма",
        trigger: "Работает автоматически",
        text: "Блоки, которые поставил игрок, запоминаются в базе данных. Почистить их обратно в целый вид можно, но лут с них не выпадет.",
        facts: ["SQLite-трекер", "обновляется при ломании"]
      },
      {
        title: "Уход за мобами",
        trigger: "ПКМ кистью по животному",
        text: "Погладь броненосца, черепаху, пчелу, кошку, овцу или кролика. Появляются сердечки, злые пчёлы успокаиваются, а с броненосца (15%) или черепахи (8%) можно аккуратно стряхнуть лишний щиток.",
        facts: ["кулдаун: 2 с", "успокаивает пчёл"]
      }
    ]
  },
  {
    id: "sniffer",
    title: "Нюхач-искатель",
    category: "world",
    summary: "Когда нюхач выкапывает обычные семена, плагин с хорошим шансом заменяет их на полезную находку под конкретный биом.",
    mechanics: [
      {
        title: "Биомные таблицы находок",
        trigger: "Нюхач копает землю сам",
        text: "В пустыне и бедлендсе приносит золото и глиняный осколок; в джунглях и болотах - изумруды, слизь и спороцвет; в тайге и снегах - аметист, синий лёд и ягоды; в лесах и на лугах - соты, светящиеся ягоды и изумруд. Если нюхач копает ниже уровня y = 0, появляется шанс найти осколок эха или алмаз.",
        facts: ["шанс замены: 65%", "глубина y < 0: 20%"]
      }
    ]
  },
  {
    id: "copper_tech",
    title: "Медь и громоотводы",
    category: "base",
    summary: "Простая энергетика без модов: гроза заряжает громоотводы, а медная лампа рядом с аметистом отгоняет фантомов.",
    mechanics: [
      {
        title: "Заряд молнии и рост урожая",
        trigger: "Молния бьёт в громоотвод",
        text: "Громоотвод сохраняет заряд на 3 минуты и сыплет искрами. Если в радиусе 4 блоков от него есть любой аметистовый блок, разряд сразу подращивает посевы в радиусе 8 блоков.",
        facts: ["заряд: 180 с", "радиус роста: 8 бл."]
      },
      {
        title: "Разряд медным слитком",
        trigger: "ПКМ Copper Ingot по заряженному громоотводу",
        text: "Забирает заряд и 1 медный слиток, выкидывает 2 пузырька опыта и даёт Скорость I на 15 секунд.",
        facts: ["расход: 1 медь + заряд", "награда: 2 пузырька XP"]
      },
      {
        title: "Анти-фантом лампа",
        trigger: "Включённая Copper Bulb + аметист рядом (3 бл.)",
        text: "Любой фантом в радиусе 20 блоков теряет цель и улетает в дымке фиолетовых частиц, если рядом горит медная лампа с аметистом.",
        facts: ["радиус: 20 бл.", "работает автоматически"]
      }
    ]
  },
  {
    id: "campfire",
    title: "Костры и привал",
    category: "base",
    summary: "Возле костра реально хочется остановиться отдохнуть, покрасить дым как маяк базы и быстро разложить еду.",
    mechanics: [
      {
        title: "Тёплый привал",
        trigger: "Постоять рядом с горящим костром",
        text: "В радиусе 6 блоков обычный костёр мягко включает Регенерацию I. Костёр душ дополнительно снимает отравление, замедление, слабость и иссушение.",
        facts: ["радиус: 6 бл.", "костёр душ очищает"]
      },
      {
        title: "Цветной дым",
        trigger: "ПКМ любым красителем по костру",
        text: "Расходует 1 краситель и поднимает в небо высокий столб цветных частиц. Удобно отмечать базу или лагерь без запоминания координат.",
        facts: ["16 цветов", "останавливается при тушении"]
      },
      {
        title: "Быстрая раскладка еды",
        trigger: "Shift + ПКМ сырым мясом, рыбой, картошкой или ламинарией",
        text: "Сразу заполняет все свободные слоты костра (до 4 штук) за одно нажатие.",
        facts: ["до 4 слотов разом"]
      }
    ]
  },
  {
    id: "bells_amethyst",
    title: "Колокол и аметист",
    category: "base",
    summary: "Колокол становится тревогой базы, а осколок аметиста запоминает к нему дорогу без команды /home.",
    mechanics: [
      {
        title: "Колокол-дозорный",
        trigger: "Ударить по колоколу",
        text: "Волна расходится на 40 блоков, подсвечивает контуром всех враждебных мобов на 6 секунд и предупреждает игроков рядом о количестве угроз.",
        facts: ["радиус: 40 бл.", "подсветка: 6 с", "кулдаун: 12 с"]
      },
      {
        title: "Аметистовый компас",
        trigger: "ПКМ обычным Amethyst Shard по колоколу",
        text: "Один осколок превращается в привязанный компас с координатами этого колокола. Нажимай ПКМ этим осколком в руке в любой момент - снизу появятся стрелка, сторона света и расстояние в метрах до базы.",
        facts: ["работает в том же мире", "без /home"]
      }
    ]
  },
  {
    id: "decor",
    title: "Магия декора",
    category: "base",
    summary: "Мелкие, но очень нужные удобства для строителей, магазинов и складов.",
    mechanics: [
      {
        title: "Невидимые рамки",
        trigger: "Shift + ПКМ ножницами по рамке с предметом",
        text: "Прячет саму рамку, оставляя только предмет. Работает и на светящихся рамках. Как только предмет выбьют, рамка снова становится видимой - ничего не потеряется.",
        facts: ["повторный клик возвращает вид"]
      },
      {
        title: "Копирование табличек",
        trigger: "ПКМ пером (копия) / Shift + ПКМ пером (вставка)",
        text: "Кликни обычным пером по нужной табличке, чтобы запомнить все 4 строки текста, затем с зажатым Shift кликни по другой табличке для вставки. Чужие приваты соблюдаются.",
        facts: ["все 4 строки", "уважает WorldGuard"]
      }
    ]
  },
  {
    id: "companions",
    title: "Питомцы и жители",
    category: "world",
    summary: "Меньше случайных смертей домашних животных и гораздо меньше нервов при перевозке жителей.",
    mechanics: [
      {
        title: "Поглаживание питомца",
        trigger: "Shift + ПКМ пустой рукой по приручённому питомцу",
        text: "Вокруг появляются сердечки, питомец получает короткий эффект регенерации, а в actionbar выводятся его текущее HP и ник владельца.",
        facts: ["кулдаун: 2.5 с"]
      },
      {
        title: "Защита от случайного удара",
        trigger: "Работает автоматически",
        text: "Хозяин не может случайно ударить или убить своего волка, кошку или лошадь - удар просто отменяется с коротким уведомлением.",
        facts: ["включается в config.yml"]
      },
      {
        title: "Поводок на жителя",
        trigger: "ПКМ поводком по жителю",
        text: "Позволяет спокойно довести жителя до нужной комнаты или деревни без лодок и рельсов. По умолчанию включено, но легко отключается параметром companions.villager-leash: false.",
        facts: ["расход: 1 поводок", "кулдаун: 2 с"]
      }
    ]
  },
  {
    id: "forgotten_mobs",
    title: "Забытые мобы и вещи",
    category: "world",
    summary: "Четыре полезные фишки для вещей и существ, про которых в выживании обычно забывают через час.",
    mechanics: [
      {
        title: "Кроличья лапка",
        trigger: "Держать Rabbit Foot в левой руке",
        text: "Снижает урон от падения на 25%, добавляет +15% к шансу редкой находки при чистке блоков кистью и слегка повышает шанс выловить послание в бутылке.",
        facts: ["-25% урона от падения", "+15% удачи кисти"]
      },
      {
        title: "Панцирь черепахи",
        trigger: "Надеть Turtle Helmet и зайти в воду",
        text: "Пока ты в воде, шлем регулярно продлевает эффект Грации дельфина I - плавать становится заметно быстрее и приятнее.",
        facts: ["работает автоматически"]
      },
      {
        title: "Парашют из мембраны фантома",
        trigger: "ПКМ Phantom Membrane в воздухе во время падения",
        text: "Если ты уже пролетел больше 6 блоков вниз, мембрана спасёт от разбивания: тратится 1 штука, появляется облако и даётся Плавное падение на 5 секунд.",
        facts: ["высота: > 6 бл.", "длительность: 5 с", "кулдаун: 4 с"]
      },
      {
        title: "Летучая мышь-разведчик",
        trigger: "ПКМ Glow Berries по летучей мыши",
        text: "Тратит 1 светящуюся ягоду. Мышь прокладывает дорожку частиц к ближайшему сундуку, алмазной руде, спавнеру или древним обломкам в радиусе 18 блоков.",
        facts: ["кулдаун: 10 с", "расход: 1 ягода"]
      }
    ]
  },
  {
    id: "ocean",
    title: "Тайны океана",
    category: "world",
    summary: "Рыбалка и морские прогулки приносят небольшие находки и ориентиры.",
    mechanics: [
      {
        title: "Послание в бутылке",
        trigger: "Ловить рыбу удочкой",
        text: "С шансом 8% (в грозу в 1.5 раза выше) вместе с уловом приходит подписанная книга с короткой морской историей и примерным ориентиром неподалёку.",
        facts: ["базовый шанс: 8%", "в грозу: ×1.5"]
      },
      {
        title: "Зов наутилуса",
        trigger: "ПКМ Nautilus Shell в руке",
        text: "Ищет ближайший океанский биом в радиусе до 512 блоков и показывает стрелку, сторону света и дистанцию в actionbar.",
        facts: ["радиус поиска: 512 бл.", "кулдаун: 15 с"]
      }
    ]
  },
  {
    id: "codex",
    title: "Кодекс /vr и настройки",
    category: "ui",
    summary: "Чтобы игрокам не нужно было открывать сайт или помнить все комбинации, встроенное меню всегда под рукой.",
    mechanics: [
      {
        title: "Интерактивный кодекс",
        trigger: "Команда /vr или /vanillareload",
        text: "Открывает меню со всеми 12 модулями. Левый клик открывает карточки с подсказками «как использовать» и «что даёт». Правый клик сразу включает или выключает модуль лично для тебя.",
        facts: ["не мешает другим игрокам"]
      },
      {
        title: "Личные и админ-переключатели",
        trigger: "Кнопка «Настройки» или /vr settings",
        text: "Каждый игрок сам решает, нужны ли ему подсказки в actionbar, звуки плагина и чужие 3D-пинги. Всё сохраняется в SQLite/MySQL. У операторов внутри каждого модуля есть кнопка мгновенного отключения на всём сервере.",
        facts: ["сохранение в БД", "админ-тумблер на лету"]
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
const copyTimers = new WeakMap();

let activeCategory = "all";

function escapeHtml(text) {
  return String(text)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function renderSidebarNav() {
  moduleNav.innerHTML = MODULES.map(
    (mod) => `<a href="#${mod.id}" class="nav-link" data-nav="${mod.id}">${escapeHtml(mod.title)}</a>`
  ).join("");
}

function renderModule(mod) {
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
      .map(
        (row) => `<tr>${row.map((cell, idx) => (idx === 0 ? `<td><code>${escapeHtml(cell)}</code></td>` : `<td>${escapeHtml(cell)}</td>`)).join("")}</tr>`
      )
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
    <section class="module-section" id="${mod.id}" data-category="${mod.category}">
      <div class="section-head">
        <h2>${escapeHtml(mod.title)}</h2>
        <span class="module-key">${escapeHtml(mod.id)}</span>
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

  modulesContainer.innerHTML = filtered.map(renderModule).join("");
  emptyState.hidden = filtered.length !== 0;
  resultCount.textContent = filtered.length === MODULES.length
    ? `${filtered.length} модулей`
    : `показано ${filtered.length} из ${MODULES.length}`;

  for (const link of moduleNav.querySelectorAll(".nav-link")) {
    const visible = filtered.some((m) => m.id === link.dataset.nav);
    link.style.opacity = visible ? "1" : "0.42";
  }

  observeSections();
}

let observer;

function observeSections() {
  if (observer) {
    observer.disconnect();
  }
  const targets = document.querySelectorAll(".intro, .module-section, .doc-section");
  const links = document.querySelectorAll(".sidebar .nav-link");
  observer = new IntersectionObserver(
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
    { rootMargin: "-18% 0px -68% 0px", threshold: 0 }
  );
  targets.forEach((t) => observer.observe(t));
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
