const GITHUB_REPO = "JavaRoot1337/VanillaReload";
const RELEASES_API = `https://api.github.com/repos/${GITHUB_REPO}/releases?per_page=15`;
const RELEASES_PAGE = `https://github.com/${GITHUB_REPO}/releases`;
const RELEASES_LATEST_URL = `https://github.com/${GITHUB_REPO}/releases/latest`;
const CACHE_KEY = "vr_github_releases_v1";
const CACHE_TTL_MS = 5 * 60 * 1000;

const TEX = (name) => `assets/tex/${name}.png`;
const PLURAL_RU = new Intl.PluralRules("ru-RU");

function pluralRu(count, one, few, many) {
  const rule = PLURAL_RU.select(count);
  if (rule === "one") {
    return one;
  }
  if (rule === "few") {
    return few;
  }
  return many;
}

const TEX_NAMES = {
  spyglass: "Подзорная труба",
  goat_horn: "Козий рог",
  brush: "Кисть",
  sniffer_egg: "Яйцо нюхача",
  lightning_rod: "Громоотвод",
  campfire: "Костёр",
  soul_campfire: "Костёр душ",
  bell: "Колокол",
  glow_item_frame: "Светящаяся рамка",
  item_frame: "Рамка",
  lead: "Поводок",
  rabbit_foot: "Кроличья лапка",
  nautilus_shell: "Раковина наутилуса",
  book: "Книга",
  written_book: "Книга с пером",
  echo_shard: "Осколок эха",
  amethyst_shard: "Осколок аметиста",
  copper_ingot: "Медный слиток",
  feather: "Перо",
  shears: "Ножницы",
  phantom_membrane: "Мембрана фантома",
  turtle_helmet: "Черепаший панцирь",
  glow_berries: "Светящиеся ягоды",
  experience_bottle: "Пузырёк опыта",
  emerald: "Изумруд",
  diamond: "Алмаз",
  name_tag: "Бирка",
  light_blue_dye: "Голубой краситель",
  beef: "Сырая говядина",
  comparator: "Компаратор",
  armadillo_scute: "Щиток броненосца",
  turtle_scute: "Черепаший щиток",
  fishing_rod: "Удочка",
  oak_sign: "Дубовая табличка",
  bone: "Кость",
  ender_eye: "Око Края",
  ancient_debris: "Древние обломки",
  glass_bottle: "Пузырёк",
  cracked_stone_bricks: "Треснувшие кирпичи",
  stone_bricks: "Каменные кирпичи",
  copper_bulb_lit: "Горящая медная лампа",
  amethyst_block: "Блок аметиста"
};

const KNOWN_TEX = new Set(Object.keys(TEX_NAMES));

const HUD_SIMS = {
  spyglass: {
    img: "spyglass",
    glow: "rgba(105, 200, 224, 0.22)",
    spark: "#7ad7ee",
    level: 24,
    xp: 0.68,
    hearts: 9,
    hotbar: ["spyglass", "echo_shard", "torch", null, null, null, null, null, "beef"],
    bar: `<span class="ab-gold">Эхо-поиск:</span> угроз: <span class="ab-green">2</span>, сундук <span class="ab-echo">(12&nbsp;м)</span>`,
    caption: "Держишь осколок эха в левой руке, смотришь в трубу и жмёшь ЛКМ - сразу видно врагов и тайник за стеной."
  },
  horn: {
    img: "goat_horn",
    glow: "rgba(230, 180, 80, 0.22)",
    spark: "#f0c05a",
    level: 19,
    xp: 0.42,
    hearts: 10,
    hotbar: ["goat_horn", "bone", null, null, null, null, null, "lead", "beef"],
    bar: `<span class="ab-green">Отозвалось питомцев:</span> 3 <span class="ab-muted">|</span> <span class="ab-gold">Зов стаи</span>`,
    caption: "Подул в рог «Размышление» - твои приручённые волки, кошки и лошадь безопасно прибегают к тебе (до 48\u00a0блоков)."
  },
  campfire: {
    img: "soul_campfire",
    glow: "rgba(105, 200, 224, 0.24)",
    spark: "#69c8e0",
    level: 30,
    xp: 0.85,
    hearts: 8,
    hotbar: ["soul_campfire", "light_blue_dye", "beef", null, null, null, null, null, "torch"],
    bar: `<span class="ab-gold">Тёплый привал</span> <span class="ab-muted">|</span> <span class="ab-echo">лечение и очищение</span>`,
    caption: "Встал рядом с костром душ - снимаются отравление, замедление, слабость и иссушение."
  },
  compass: {
    img: "amethyst_shard",
    glow: "rgba(179, 120, 240, 0.2)",
    spark: "#c89af2",
    level: 12,
    xp: 0.34,
    hearts: 10,
    hotbar: ["amethyst_shard", "bell", null, null, null, null, null, "oak_sign", "spyglass"],
    bar: `<span class="ab-echo">Дом:</span> ↗ 142&nbsp;м <span class="ab-muted">(северо-восток)</span>`,
    caption: "Один раз кликнул осколком аметиста по колоколу базы - теперь он всегда покажет дорогу обратно."
  }
};

const MODULES = [
  {
    id: "spyglass",
    short: "Труба",
    title: "Подзорная труба",
    icon: "spyglass",
    category: "scout",
    summary: "Обычная труба превращается в сканер мобов, метку для команды и эхо-радар через стену.",
    mechanics: [
      {
        title: "Сканер цели",
        trigger: "Зажать ПКМ с трубой и навести",
        text: "Показывает здоровье и дистанцию над хотбаром. Для лошадей, ослов и мулов выводит скорость (м/с) и высоту прыжка. Для жителей - профессию и уровень.",
        recipe: ["spyglass", "+", "ender_eye", "→", "Здоровье и статы"],
        facts: ["48 бл.", "без спама"]
      },
      {
        title: "Метка для команды",
        trigger: "Shift + ЛКМ или ЛКМ в прицеле",
        text: "Ставит светящуюся метку над мобом или блоком и подсвечивает цель контуром. Видят все игроки в радиусе 64 блоков (отключается в /vr settings).",
        recipe: ["spyglass", "→", "Метка 8 с"],
        facts: ["64 бл.", "откат 5 с"]
      },
      {
        title: "Эхо-радар",
        trigger: "Осколок эха в левой руке + ЛКМ",
        text: "Тратит 1 осколок эха, подсвечивает врагов в конусе впереди и сообщает, если по курсу есть сундук, алмазная руда, древние обломки или спавнер.",
        recipe: ["echo_shard", "+", "spyglass", "→", "Радар"],
        facts: ["28 бл.", "откат 20 с"]
      }
    ]
  },
  {
    id: "goat_horn",
    title: "Козьи рога",
    short: "Рога",
    icon: "goat_horn",
    category: "scout",
    summary: "Все 8 обычных мелодий козьего рога получили отдельные способности, волну частиц и свою перезарядку.",
    mechanics: [
      {
        title: "Как использовать",
        trigger: "ПКМ рогом в руке",
        text: "Посмотри название мелодии под именем рога в инвентаре и подуй в него. Если ещё перезаряжается - строка над хотбаром покажет остаток секунд.",
        recipe: ["goat_horn", "→", "8 эффектов"],
        facts: ["своя перезарядка"]
      }
    ],
    horns: [
      { key: "Размышление", name: "Зов стаи", desc: "Подзывает твоих волков, кошек и лошадей в радиусе 48 бл.", cd: "25 с" },
      { key: "Песнь", name: "Гимн бодрости", desc: "Регенерация I и Скорость I игрокам рядом (18 бл.) на 20 с.", cd: "35 с" },
      { key: "Поиск", name: "Эхо охотника", desc: "Подсвечивает враждебных мобов в радиусе 40 бл. на 6 с.", cd: "20 с" },
      { key: "Чувство", name: "Дыхание покоя", desc: "Успокаивает пчёл и пиглинов, ранит фантомов, сбрасывает сон.", cd: "40 с" },
      { key: "Восхищение", name: "Маяк сбора", desc: "Столб искр в небо и стрелка с дистанцией игрокам в 180 бл.", cd: "30 с" },
      { key: "Зов", name: "Штормовой рывок", desc: "Скорость II игроку и рывок с Прыгучестью I скакуну на 12 с.", cd: "30 с" },
      { key: "Стремление", name: "Шёпот рудника", desc: "Ищет алмазы, древние обломки и спавнер рядом (12×8×12).", cd: "22 с" },
      { key: "Мечта", name: "Песнь колыбели", desc: "Сбрасывает таймер бессонницы всем игрокам рядом (18 бл.).", cd: "45 с" }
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
        text: "Треснувшие каменные, сланцевые, незерские и чернокаменные кирпичи, замшелый булыжник и саман. Дают шанс найти изумруд, алмаз, осколок эха или древний обломок. Блоки игроков учитываются в базе SQLite.",
        recipe: ["cracked_stone_bricks", "+", "brush", "→", "stone_bricks"],
        facts: ["3 взмаха", "35% находка"]
      },
      {
        title: "Уход за животными",
        trigger: "ПКМ кистью по животному",
        text: "Гладь броненосца, черепаху, пчелу, кошку, овцу или кролика. Злые пчёлы успокаиваются, а с броненосца (15%) и черепахи (8%) падает щиток.",
        recipe: ["brush", "+", "armadillo_scute", "→", "turtle_scute"],
        facts: ["откат 2 с", "мирит пчёл"]
      }
    ]
  },
  {
    id: "sniffer",
    title: "Нюхач-искатель",
    short: "Нюхач",
    icon: "sniffer_egg",
    category: "world",
    summary: "Вместо обычных семян нюхач выкапывает награду под биом, а ниже y = 0 может принести осколок эха.",
    mechanics: [
      {
        title: "Биомные находки",
        trigger: "Нюхач копает землю сам",
        text: "Пустыня и бесплодные земли - золото и осколок вазы; джунгли и болота - изумруды, слизь и спороцвет; тайга - аметист и синий лёд; лес и луг - соты и ягоды. Ниже y = 0 есть шанс на осколок эха или алмаз.",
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
        recipe: ["lightning_rod", "+", "amethyst_block", "→", "Рост 8 бл."],
        facts: ["180 с заряд"]
      },
      {
        title: "Разряд медным слитком",
        trigger: "ПКМ медью по заряду",
        text: "Тратит заряд и 1 слиток меди, выдаёт 2 пузырька опыта и Скорость I на 15 секунд.",
        recipe: ["copper_ingot", "+", "lightning_rod", "→", "experience_bottle"],
        facts: ["×2 опыта", "Скорость 15 с"]
      },
      {
        title: "Лампа против фантомов",
        trigger: "Горящая медная лампа + аметист",
        text: "Фантомы в радиусе 20 блоков теряют цель и отлетают в фиолетовых искрах.",
        recipe: ["copper_bulb_lit", "+", "amethyst_block", "→", "Щит 20 бл."],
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
        facts: ["40 бл.", "откат 12 с"]
      },
      {
        title: "Аметистовый компас",
        trigger: "ПКМ осколком аметиста по колоколу",
        text: "Один осколок запоминает координаты колокола. Кликай им в руке - снизу появятся стрелка, сторона света и дистанция до дома.",
        recipe: ["amethyst_shard", "+", "bell", "→", "Компас дома"],
        facts: ["без /home"]
      }
    ]
  },
  {
    id: "decor",
    title: "Декор и таблички",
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
        facts: ["учитывает приваты"]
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
        text: "Даёт сердечки, короткую регенерацию и показывает здоровье с владельцем. Хозяин не может случайно ударить своего волка, кошку или лошадь.",
        recipe: ["bone", "→", "Лечение и защита"],
        facts: ["откат 2.5 с"]
      },
      {
        title: "Поводок на жителя",
        trigger: "ПКМ поводком по жителю",
        text: "Позволяет спокойно перевести жителя без лодок и рельсов. Отключается параметром companions.villager-leash: false.",
        recipe: ["lead", "→", "Перевозка"],
        facts: ["откат 2 с"]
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
        trigger: "Кроличья лапка в левой руке",
        text: "Снижает урон от падения на 25%, даёт +15% удачи при чистке блоков кистью и повышает шанс бутылки на рыбалке.",
        recipe: ["rabbit_foot", "→", "-25% падение"],
        facts: ["+15% находки"]
      },
      {
        title: "Шлем черепахи и мембрана",
        trigger: "Вода / ПКМ в падении (от 6 бл.)",
        text: "Шлем черепахи продлевает Грацию дельфина I в воде. Мембрана фантома в воздухе срабатывает как парашют на 5 секунд.",
        recipe: ["phantom_membrane", "→", "Парашют 5 с"],
        facts: ["шлем черепахи"]
      },
      {
        title: "Летучая мышь-разведчик",
        trigger: "ПКМ светящимися ягодами по мыши",
        text: "Прокладывает след частиц к ближайшему сундуку, алмазам, спавнеру или древним обломкам (18 бл.).",
        recipe: ["glow_berries", "→", "diamond"],
        facts: ["откат 10 с"]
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
        trigger: "ПКМ раковиной наутилуса в руке",
        text: "Ищет ближайший океанский биом до 512 блоков и показывает стрелку, сторону света и дистанцию.",
        recipe: ["nautilus_shell", "→", "Компас моря"],
        facts: ["512 бл.", "откат 15 с"]
      }
    ]
  },
  {
    id: "codex",
    title: "Команда /vr",
    short: "Команда",
    icon: "book",
    category: "ui",
    summary: "Вся эта справка открывается прямо внутри игры, вместе с личными и серверными переключателями.",
    mechanics: [
      {
        title: "Игровое меню и настройки",
        trigger: "/vr или /vr settings",
        text: "ЛКМ открывает карточки возможностей модуля, ПКМ включает или выключает модуль лично для тебя. У администратора внутри есть переключатель на весь сервер.",
        recipe: ["comparator", "→", "SQLite / MySQL"],
        facts: ["без рестарта"]
      }
    ]
  }
];

const xpFill = document.getElementById("xpFill");
const heroAtlasGrid = document.getElementById("heroAtlasGrid");
const heroAtlasTitle = document.getElementById("heroAtlasTitle");
const heroAtlasDesc = document.getElementById("heroAtlasDesc");
const hudTabs = document.getElementById("hudTabs");
const hudIndicator = document.getElementById("hudIndicator");
const hudSceneBg = document.getElementById("hudSceneBg");
const hudSceneImg = document.getElementById("hudSceneImg");
const hudCenterBadge = document.getElementById("hudCenterBadge");
const hudBurstLayer = document.getElementById("hudBurstLayer");
const hudReplayBtn = document.getElementById("hudReplayBtn");
const hudActionbar = document.getElementById("hudActionbar");
const hudHearts = document.getElementById("hudHearts");
const hudFood = document.getElementById("hudFood");
const hudLevel = document.getElementById("hudLevel");
const hudXpFill = document.getElementById("hudXpFill");
const hudHotbar = document.getElementById("hudHotbar");
const hudCaption = document.getElementById("hudCaption");
const invGrid = document.getElementById("invGrid");
const inspector = document.getElementById("inspector");
const manualGrid = document.getElementById("manualGrid");
const searchInput = document.getElementById("searchInput");
const emptyMsg = document.getElementById("emptyMsg");
const consoleTabs = document.getElementById("consoleTabs");
const consoleIndicator = document.getElementById("consoleIndicator");
const cfgToggles = document.getElementById("cfgToggles");
const cfgCount = document.getElementById("cfgCount");
const cfgResetBtn = document.getElementById("cfgResetBtn");
const cfgCodeBlock = document.getElementById("cfgCodeBlock");
const cfgCopyBtn = document.getElementById("cfgCopyBtn");
const itemTooltip = document.getElementById("itemTooltip");
const toast = document.getElementById("toast");
const toastTitle = document.getElementById("toastTitle");
const toastCmd = document.getElementById("toastCmd");
const copyTimers = new WeakMap();
const prefersReduced = window.matchMedia("(prefers-reduced-motion: reduce)");

const urlParams = new URLSearchParams(window.location.search);
const initialModule = urlParams.get("module");
let selectedId = MODULES.some((m) => m.id === initialModule) ? initialModule : MODULES[0].id;
let activeHudKey = "spyglass";
let activeCategory = "all";
let toastTimer;
let tooltipTimer;
let tooltipWasOpen = false;
let releasesCache = null;
let releasesLoading = false;
const cfgState = Object.fromEntries(MODULES.map((m) => [m.id, true]));

function escapeHtml(value) {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function formatBytesRu(bytes) {
  if (!Number.isFinite(bytes) || bytes <= 0) {
    return "";
  }
  if (bytes < 1024 * 1024) {
    return `${Math.max(1, Math.round(bytes / 1024))}\u00a0КБ`;
  }
  return `${(bytes / (1024 * 1024)).toFixed(1)}\u00a0МБ`;
}

function formatDateRu(iso) {
  if (!iso) {
    return "";
  }
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) {
    return "";
  }
  return new Intl.DateTimeFormat("ru-RU", {
    day: "numeric",
    month: "short",
    year: "numeric"
  }).format(date).replace(/\.?\s*г\.?$/i, "").replace(/\./g, "").trim();
}

function pickJarAsset(release) {
  if (!release || !Array.isArray(release.assets)) {
    return null;
  }
  return release.assets.find((a) => typeof a.name === "string" && a.name.toLowerCase().endsWith(".jar")) || null;
}

function normalizeReleases(raw) {
  if (!Array.isArray(raw)) {
    return [];
  }
  return raw
    .filter((r) => r && !r.draft)
    .map((r) => {
      const asset = pickJarAsset(r);
      return {
        tag: String(r.tag_name || r.name || "release"),
        prerelease: Boolean(r.prerelease),
        publishedAt: r.published_at || "",
        url: asset ? asset.browser_download_url : (r.html_url || RELEASES_PAGE),
        size: asset ? asset.size : 0,
        downloads: asset ? asset.download_count : 0,
        hasJar: Boolean(asset)
      };
    });
}

function readCachedReleases() {
  try {
    const raw = sessionStorage.getItem(CACHE_KEY);
    if (!raw) {
      return null;
    }
    const parsed = JSON.parse(raw);
    if (!parsed || Date.now() - parsed.ts > CACHE_TTL_MS || !Array.isArray(parsed.data)) {
      return null;
    }
    return parsed.data;
  } catch {
    return null;
  }
}

function writeCachedReleases(data) {
  try {
    sessionStorage.setItem(CACHE_KEY, JSON.stringify({ ts: Date.now(), data }));
  } catch {
    return;
  }
}

function getLatestRelease(list) {
  if (!list || !list.length) {
    return null;
  }
  return list.find((r) => !r.prerelease && r.hasJar)
    || list.find((r) => !r.prerelease)
    || list[0];
}

function applyLatestDownloadLinks(list) {
  const latest = getLatestRelease(list);
  const href = latest ? latest.url : RELEASES_LATEST_URL;
  document.querySelectorAll(".js-dl-latest").forEach((link) => {
    link.href = href;
  });
}

function renderDownloadMenus(state) {
  document.querySelectorAll("[data-dl-widget] .dl-menu").forEach((menu) => {
    if (state === "loading") {
      menu.innerHTML = `
        <div class="dl-menu-head"><span>Версии с GitHub</span></div>
        <div class="dl-state">Загружаю список релизов…</div>`;
      return;
    }
    if (state === "error") {
      menu.innerHTML = `
        <div class="dl-menu-head"><span>Версии с GitHub</span></div>
        <div class="dl-state">Не удалось загрузить версии.</div>
        <a class="dl-menu-foot" href="${RELEASES_PAGE}" target="_blank" rel="noopener">Открыть релизы на GitHub →</a>`;
      return;
    }
    if (!releasesCache || !releasesCache.length) {
      menu.innerHTML = `
        <div class="dl-menu-head"><span>Версии с GitHub</span></div>
        <div class="dl-state">Релизов пока нет.</div>
        <a class="dl-menu-foot" href="${RELEASES_PAGE}" target="_blank" rel="noopener">Открыть GitHub →</a>`;
      return;
    }

    const latest = getLatestRelease(releasesCache);
    const countLabel = `${releasesCache.length} ${pluralRu(releasesCache.length, "версия", "версии", "версий")}`;
    const rows = releasesCache.map((rel) => {
      const isLatest = latest && rel.tag === latest.tag && rel.url === latest.url;
      const metaParts = [formatDateRu(rel.publishedAt)];
      const sizeText = formatBytesRu(rel.size);
      if (sizeText) {
        metaParts.push(sizeText);
      }
      if (rel.downloads > 0) {
        metaParts.push(`${rel.downloads} ${pluralRu(rel.downloads, "скачивание", "скачивания", "скачиваний")}`);
      }
      const badge = isLatest
        ? `<span class="dl-badge dl-badge-latest">Последний</span>`
        : (rel.prerelease ? `<span class="dl-badge dl-badge-pre">Тест</span>` : "");
      return `
        <div class="dl-item-row">
          <a class="dl-item" role="menuitem" href="${escapeHtml(rel.url)}" ${rel.hasJar ? "" : `target="_blank" rel="noopener"`}>
            <span class="dl-dot ${rel.prerelease ? "is-pre" : ""}" aria-hidden="true"></span>
            <span class="dl-item-body">
              <span class="dl-item-top">
                <strong translate="no">${escapeHtml(rel.tag)}</strong>
                ${badge}
              </span>
              <span class="dl-item-meta">${escapeHtml(metaParts.filter(Boolean).join(" · "))}</span>
            </span>
            <svg class="dl-item-ico" viewBox="0 0 16 16" width="14" height="14" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="square" aria-hidden="true">
              <path d="M8 2v8M4.5 7L8 10.5 11.5 7M3 13.5h10"/>
            </svg>
          </a>
          <button type="button" class="dl-copy-link" data-copy-url="${escapeHtml(rel.url)}" aria-label="Скопировать ссылку на ${escapeHtml(rel.tag)}" title="Скопировать прямую ссылку">
            <svg viewBox="0 0 16 16" width="13" height="13" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="square" aria-hidden="true">
              <rect x="5" y="5" width="8" height="8"/>
              <path d="M3 11V3h8"/>
            </svg>
          </button>
        </div>`;
    }).join("");

    menu.innerHTML = `
      <div class="dl-menu-head">
        <span>Версии</span>
        <span class="dl-menu-count">${escapeHtml(countLabel)}</span>
      </div>
      <div class="dl-list">${rows}</div>
      <a class="dl-menu-foot" href="${RELEASES_PAGE}" target="_blank" rel="noopener">Все релизы на GitHub →</a>`;
  });
}

async function loadReleases() {
  if (releasesCache) {
    applyLatestDownloadLinks(releasesCache);
    renderDownloadMenus("ready");
    return;
  }
  const cached = readCachedReleases();
  if (cached) {
    releasesCache = cached;
    applyLatestDownloadLinks(releasesCache);
    renderDownloadMenus("ready");
    return;
  }
  if (releasesLoading) {
    return;
  }
  releasesLoading = true;
  renderDownloadMenus("loading");
  try {
    const response = await fetch(RELEASES_API, {
      headers: { Accept: "application/vnd.github+json" }
    });
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`);
    }
    const json = await response.json();
    releasesCache = normalizeReleases(json);
    writeCachedReleases(releasesCache);
    applyLatestDownloadLinks(releasesCache);
    renderDownloadMenus("ready");
  } catch {
    renderDownloadMenus("error");
  } finally {
    releasesLoading = false;
  }
}

function closeAllDownloadMenus() {
  document.querySelectorAll("[data-dl-widget]").forEach((widget) => {
    const btn = widget.querySelector(".dl-caret");
    const menu = widget.querySelector(".dl-menu");
    if (btn) {
      btn.setAttribute("aria-expanded", "false");
    }
    if (menu) {
      menu.setAttribute("aria-hidden", "true");
    }
    widget.classList.remove("is-open");
  });
}

function setupDownloadWidgets() {
  document.querySelectorAll("[data-dl-widget]").forEach((widget) => {
    const btn = widget.querySelector(".dl-caret");
    const menu = widget.querySelector(".dl-menu");
    if (!btn || !menu) {
      return;
    }
    btn.addEventListener("click", (event) => {
      event.stopPropagation();
      const willOpen = !widget.classList.contains("is-open");
      closeAllDownloadMenus();
      if (willOpen) {
        widget.classList.add("is-open");
        btn.setAttribute("aria-expanded", "true");
        menu.setAttribute("aria-hidden", "false");
        loadReleases();
      }
    });
  });

  document.addEventListener("click", (event) => {
    const copyUrlBtn = event.target.closest("[data-copy-url]");
    if (copyUrlBtn) {
      const url = copyUrlBtn.dataset.copyUrl;
      navigator.clipboard?.writeText(url).catch(() => {});
      showToast("Ссылка скопирована", url);
      return;
    }
    if (!event.target.closest("[data-dl-widget]") || event.target.closest(".dl-item")) {
      closeAllDownloadMenus();
    }
  });
}

function updateXpBar() {
  const maxScroll = Math.max(1, document.documentElement.scrollHeight - window.innerHeight);
  const ratio = Math.min(1, Math.max(0, window.scrollY / maxScroll));
  xpFill.style.transform = `scaleX(${ratio.toFixed(4)})`;
}

window.addEventListener("scroll", updateXpBar, { passive: true });
updateXpBar();

function moveIndicator(container, indicator, activeEl) {
  if (!container || !indicator || !activeEl) {
    return;
  }
  const cRect = container.getBoundingClientRect();
  const aRect = activeEl.getBoundingClientRect();
  const x = aRect.left - cRect.left;
  const y = aRect.bottom - cRect.top - 2;
  const scale = aRect.width / Math.max(1, cRect.width);
  indicator.style.width = `${cRect.width}px`;
  indicator.style.transform = `translate3d(${x.toFixed(1)}px, ${y.toFixed(1)}px, 0) scaleX(${scale.toFixed(4)})`;
  indicator.style.opacity = "1";
}

function renderHeroAtlas() {
  if (!heroAtlasGrid) {
    return;
  }
  heroAtlasGrid.innerHTML = MODULES.map((mod) => `
    <button type="button" class="atlas-slot ${mod.id === selectedId ? "is-active" : ""}" data-atlas="${mod.id}" aria-label="${escapeHtml(mod.title)}">
      <img class="pix" src="${TEX(mod.icon)}" alt="" width="34" height="34">
      <span>${escapeHtml(mod.short)}</span>
    </button>
  `).join("");

  const previewModule = (id) => {
    const mod = MODULES.find((m) => m.id === id);
    if (!mod) {
      return;
    }
    heroAtlasTitle.textContent = mod.title;
    heroAtlasDesc.textContent = mod.summary;
    heroAtlasGrid.querySelectorAll(".atlas-slot").forEach((slot) => {
      slot.classList.toggle("is-active", slot.dataset.atlas === id);
    });
  };

  heroAtlasGrid.addEventListener("pointerover", (event) => {
    const slot = event.target.closest("[data-atlas]");
    if (slot) {
      previewModule(slot.dataset.atlas);
    }
  });

  heroAtlasGrid.addEventListener("focusin", (event) => {
    const slot = event.target.closest("[data-atlas]");
    if (slot) {
      previewModule(slot.dataset.atlas);
    }
  });

  heroAtlasGrid.addEventListener("click", (event) => {
    const slot = event.target.closest("[data-atlas]");
    if (slot) {
      selectModule(slot.dataset.atlas, { scroll: true, animate: true });
    }
  });
}

function fireHudBurst(color) {
  if (!hudBurstLayer || prefersReduced.matches) {
    return;
  }
  hudBurstLayer.innerHTML = "";
  const count = 10;
  for (let i = 0; i < count; i += 1) {
    const angle = (Math.PI * 2 * i) / count + (i % 2 === 0 ? 0.14 : -0.14);
    const dist = 42 + (i % 3) * 18;
    const dx = Math.round(Math.cos(angle) * dist);
    const dy = Math.round(Math.sin(angle) * dist);
    const spark = document.createElement("span");
    spark.className = "hud-spark";
    spark.style.backgroundColor = color;
    spark.style.setProperty("--dx", `${dx}px`);
    spark.style.setProperty("--dy", `${dy}px`);
    spark.style.animationDelay = `${(i % 4) * 24}ms`;
    hudBurstLayer.appendChild(spark);
  }
}

function renderHudSim(key, withBurst) {
  activeHudKey = key;
  const sim = HUD_SIMS[key] || HUD_SIMS.spyglass;
  hudSceneBg.style.backgroundImage = `radial-gradient(circle at 50% 42%, ${sim.glow} 0%, transparent 56%), url("assets/tex/deepslate.png")`;
  hudCaption.textContent = sim.caption;
  hudLevel.textContent = String(sim.level);
  hudXpFill.style.transform = `scaleX(${sim.xp})`;

  hudHearts.innerHTML = Array.from({ length: 10 }, (_, idx) => `<span class="px-heart ${idx < sim.hearts ? "" : "is-empty"}"></span>`).join("");
  hudFood.innerHTML = Array.from({ length: 10 }, () => `<span class="px-food"></span>`).join("");
  hudHotbar.innerHTML = sim.hotbar.map((item, idx) => {
    const inner = item ? `<img class="pix" src="${TEX(item)}" alt="" width="24" height="24">` : "";
    return `<span class="${idx === 0 ? "is-held" : ""}">${inner}</span>`;
  }).join("");

  if (withBurst && !prefersReduced.matches) {
    hudCenterBadge.classList.add("is-pop");
    hudActionbar.classList.add("is-swap");
    setTimeout(() => {
      hudSceneImg.src = TEX(sim.img);
      hudActionbar.innerHTML = sim.bar;
      hudCenterBadge.classList.remove("is-pop");
      hudActionbar.classList.remove("is-swap");
    }, 90);
    fireHudBurst(sim.spark);
  } else {
    hudSceneImg.src = TEX(sim.img);
    hudActionbar.innerHTML = sim.bar;
  }

  const activeTab = hudTabs.querySelector(".hud-tab.is-active");
  moveIndicator(hudTabs, hudIndicator, activeTab);
}

for (const tab of document.querySelectorAll(".hud-tab")) {
  tab.addEventListener("click", () => {
    document.querySelectorAll(".hud-tab").forEach((t) => {
      const active = t === tab;
      t.classList.toggle("is-active", active);
      t.setAttribute("aria-selected", String(active));
    });
    renderHudSim(tab.dataset.sim, true);
  });
}

if (hudReplayBtn) {
  hudReplayBtn.addEventListener("click", () => renderHudSim(activeHudKey, true));
}

function renderRecipe(tokens) {
  if (!tokens || !tokens.length) {
    return "";
  }
  const html = tokens
    .map((tok) => {
      if (tok === "+" || tok === "→") {
        return `<span class="r-op" aria-hidden="true">${tok}</span>`;
      }
      if (KNOWN_TEX.has(tok)) {
        const label = TEX_NAMES[tok] || tok;
        return `<span class="r-slot" data-item="${tok}" tabindex="0" aria-label="${escapeHtml(label)}"><img class="pix" src="${TEX(tok)}" alt="${escapeHtml(label)}" width="24" height="24" loading="lazy"></span>`;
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
        <img class="pix" src="${TEX(mod.icon)}" alt="" width="36" height="36" loading="lazy">
        <span class="inv-slot-name">${escapeHtml(mod.short)}</span>
      </button>`;
  }).join("");
}

function renderInspector(animate) {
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
      <div class="insp-left">
        <div class="insp-pedestal">
          <img class="pix" src="${TEX(mod.icon)}" alt="" width="52" height="52">
        </div>
        <div class="insp-meta">
          <h2>${escapeHtml(mod.title)}</h2>
          <p>${escapeHtml(mod.summary)}</p>
          <span class="insp-id" translate="no">modules.${escapeHtml(mod.id)}</span>
        </div>
      </div>
      <div class="insp-arrows">
        <button type="button" class="step-btn" data-step="-1" aria-label="Предыдущий модуль">← Пред.</button>
        <button type="button" class="step-btn" data-step="1" aria-label="Следующий модуль">След. →</button>
      </div>
    </div>
    <div class="insp-cards">${cardsHtml}</div>
    ${hornsHtml}
  `;

  inspector.classList.remove("is-animated");
  if (animate && !prefersReduced.matches) {
    void inspector.offsetWidth;
    inspector.classList.add("is-animated");
  }
}

function matchesQuery(mod, query) {
  if (!query) {
    return true;
  }
  const haystack = [
    mod.id, mod.title, mod.short, mod.summary,
    ...mod.mechanics.flatMap((m) => [m.title, m.trigger, m.text, ...(m.facts || [])]),
    ...(mod.horns ? mod.horns.flatMap((h) => [h.key, h.name, h.desc]) : [])
  ]
    .join(" ")
    .toLowerCase();
  return haystack.includes(query);
}

function renderManual() {
  const query = searchInput.value.trim().toLowerCase();
  const list = MODULES.filter((mod) => (activeCategory === "all" || mod.category === activeCategory) && matchesQuery(mod, query));
  manualGrid.innerHTML = list
    .map((mod) => {
      const items = mod.mechanics.map((m) => `<li>${escapeHtml(m.title)}</li>`).join("");
      const extra = mod.horns ? `<li>8 отдельных мелодий и перезарядок</li>` : "";
      return `
        <button type="button" class="manual-card" data-open="${mod.id}">
          <div class="manual-card-head">
            <div class="manual-icon-box">
              <img class="pix" src="${TEX(mod.icon)}" alt="" width="30" height="30" loading="lazy">
            </div>
            <div>
              <h3>${escapeHtml(mod.title)}</h3>
              <span translate="no">${escapeHtml(mod.id)}</span>
            </div>
          </div>
          <p>${escapeHtml(mod.summary)}</p>
          <ul class="manual-list">${items}${extra}</ul>
          <span class="manual-open">Открыть в инвентаре →</span>
        </button>`;
    })
    .join("");
  emptyMsg.hidden = list.length !== 0;
  if (query && list.length > 0 && !list.some((m) => m.id === selectedId)) {
    selectedId = list[0].id;
    renderSlots();
    renderInspector(false);
  }
}

function syncModuleUrl(id) {
  try {
    const nextUrl = new URL(window.location.href);
    nextUrl.searchParams.set("module", id);
    window.history.replaceState(null, "", nextUrl);
  } catch {
    return;
  }
}

function selectModule(id, options = {}) {
  const { scroll = false, animate = true } = options;
  selectedId = id;
  syncModuleUrl(id);
  renderSlots();
  renderInspector(animate);
  if (scroll) {
    document.getElementById("workbench").scrollIntoView({ behavior: prefersReduced.matches ? "auto" : "smooth", block: "start" });
  }
}

function renderConfigBuilder() {
  if (!cfgToggles || !cfgCodeBlock) {
    return;
  }
  const enabledCount = MODULES.filter((m) => cfgState[m.id]).length;
  cfgCount.textContent = `${enabledCount} / ${MODULES.length}`;

  cfgToggles.innerHTML = MODULES.map((mod) => {
    const on = Boolean(cfgState[mod.id]);
    return `
      <button type="button" class="cfg-toggle ${on ? "is-on" : ""}" data-cfg-mod="${mod.id}" aria-pressed="${on}">
        <img class="pix" src="${TEX(mod.icon)}" alt="" width="18" height="18" loading="lazy">
        <span>${escapeHtml(mod.short)}</span>
        <span class="cfg-toggle-dot" aria-hidden="true"></span>
      </button>`;
  }).join("");

  const modLinesHtml = MODULES.map((mod) => {
    const val = cfgState[mod.id] ? "true" : "false";
    const cls = cfgState[mod.id] ? "yml-b" : "yml-f";
    return `  <span class="yml-k">${mod.id}</span>: <span class="${cls}">${val}</span>`;
  }).join("\n");

  cfgCodeBlock.innerHTML = `<span class="yml-k">storage</span>:
  <span class="yml-k">type</span>: <span class="yml-s">"sqlite"</span> <span class="yml-c"># или mysql</span>
  <span class="yml-k">sqlite-file</span>: <span class="yml-s">"vanillareload.db"</span>

<span class="yml-k">modules</span>:
${modLinesHtml}`;

  const plainYaml = [
    "storage:",
    '  type: "sqlite"',
    '  sqlite-file: "vanillareload.db"',
    "",
    "modules:",
    ...MODULES.map((mod) => `  ${mod.id}: ${cfgState[mod.id] ? "true" : "false"}`)
  ].join("\n");
  cfgCopyBtn.dataset.copy = plainYaml;
}

function setupItemTooltips() {
  if (!itemTooltip) {
    return;
  }
  const showFor = (el) => {
    const key = el.dataset.item;
    const text = TEX_NAMES[key];
    if (!text) {
      return;
    }
    clearTimeout(tooltipTimer);
    const rect = el.getBoundingClientRect();
    itemTooltip.textContent = text;
    itemTooltip.style.left = `${Math.round(rect.left + rect.width / 2)}px`;
    itemTooltip.style.top = `${Math.round(rect.top - 8)}px`;
    itemTooltip.classList.toggle("is-instant", tooltipWasOpen);
    itemTooltip.classList.add("is-open");
    itemTooltip.setAttribute("aria-hidden", "false");
    tooltipWasOpen = true;
  };
  const hide = () => {
    itemTooltip.classList.remove("is-open");
    itemTooltip.setAttribute("aria-hidden", "true");
    clearTimeout(tooltipTimer);
    tooltipTimer = setTimeout(() => {
      tooltipWasOpen = false;
    }, 240);
  };

  document.addEventListener("pointerover", (event) => {
    const target = event.target.closest("[data-item]");
    if (target) {
      showFor(target);
    }
  });
  document.addEventListener("pointerout", (event) => {
    const target = event.target.closest("[data-item]");
    if (target) {
      hide();
    }
  });
  document.addEventListener("focusin", (event) => {
    const target = event.target.closest("[data-item]");
    if (target) {
      showFor(target);
    }
  });
  document.addEventListener("focusout", (event) => {
    const target = event.target.closest("[data-item]");
    if (target) {
      hide();
    }
  });
  window.addEventListener("scroll", hide, { passive: true });
}

function showToast(title, value) {
  toastTitle.textContent = title;
  toastCmd.textContent = value;
  toast.classList.add("is-open");
  if (toastTimer) {
    clearTimeout(toastTimer);
  }
  toastTimer = setTimeout(() => toast.classList.remove("is-open"), 2000);
}

function setupReveals() {
  const nodes = document.querySelectorAll(".reveal");
  if (prefersReduced.matches || !("IntersectionObserver" in window)) {
    nodes.forEach((n) => n.classList.add("is-visible"));
    return;
  }
  const io = new IntersectionObserver(
    (entries) => {
      for (const entry of entries) {
        if (entry.isIntersecting) {
          entry.target.classList.add("is-visible");
          io.unobserve(entry.target);
        }
      }
    },
    { threshold: 0.06, rootMargin: "0px 0px -24px 0px" }
  );
  nodes.forEach((n) => io.observe(n));
}

invGrid.addEventListener("click", (event) => {
  const slot = event.target.closest(".inv-slot");
  if (slot) {
    selectModule(slot.dataset.id, { animate: true });
  }
});

inspector.addEventListener("click", (event) => {
  const btn = event.target.closest(".step-btn");
  if (!btn) {
    return;
  }
  const delta = Number(btn.dataset.step);
  const idx = MODULES.findIndex((m) => m.id === selectedId);
  selectModule(MODULES[(idx + delta + MODULES.length) % MODULES.length].id, { animate: true });
});

if (cfgToggles) {
  cfgToggles.addEventListener("click", (event) => {
    const btn = event.target.closest("[data-cfg-mod]");
    if (!btn) {
      return;
    }
    const id = btn.dataset.cfgMod;
    cfgState[id] = !cfgState[id];
    renderConfigBuilder();
  });
}

if (cfgResetBtn) {
  cfgResetBtn.addEventListener("click", () => {
    MODULES.forEach((m) => { cfgState[m.id] = true; });
    renderConfigBuilder();
  });
}

document.addEventListener("click", (event) => {
  const openCard = event.target.closest("[data-open]");
  if (openCard) {
    selectModule(openCard.dataset.open, { scroll: true, animate: true });
    return;
  }
  const conTab = event.target.closest(".con-tab");
  if (conTab) {
    document.querySelectorAll(".con-tab").forEach((t) => {
      const active = t === conTab;
      t.classList.toggle("is-active", active);
      t.setAttribute("aria-selected", String(active));
    });
    document.querySelectorAll(".con-panel").forEach((p) => { p.hidden = p.id !== `con-${conTab.dataset.con}`; });
    moveIndicator(consoleTabs, consoleIndicator, conTab);
    return;
  }
  const copyBtn = event.target.closest(".copy-btn");
  if (copyBtn) {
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
    showToast("Скопировано", cmd.includes("\n") ? "config.yml" : cmd);
    copyTimers.set(copyBtn, setTimeout(() => {
      copyBtn.textContent = copyBtn.dataset.label;
      copyBtn.classList.remove("copied");
      copyTimers.delete(copyBtn);
    }, 1500));
  }
});

for (const chip of document.querySelectorAll(".tab-chip")) {
  chip.addEventListener("click", () => {
    activeCategory = chip.dataset.filter;
    document.querySelectorAll(".tab-chip").forEach((c) => c.classList.toggle("is-active", c === chip));
    renderManual();
  });
}

searchInput.addEventListener("input", renderManual);

document.addEventListener("keydown", (event) => {
  if (event.key === "Escape") {
    closeAllDownloadMenus();
    if (document.activeElement === searchInput) {
      searchInput.value = "";
      searchInput.blur();
      renderManual();
    }
    return;
  }
  if (event.key === "/" && document.activeElement !== searchInput) {
    event.preventDefault();
    searchInput.focus();
    return;
  }
  if (document.activeElement === searchInput) {
    return;
  }
  if (event.key === "ArrowRight" || event.key === "ArrowLeft") {
    const idx = MODULES.findIndex((m) => m.id === selectedId);
    const delta = event.key === "ArrowRight" ? 1 : -1;
    selectModule(MODULES[(idx + delta + MODULES.length) % MODULES.length].id, { animate: false });
  }
});

window.addEventListener("resize", () => {
  moveIndicator(hudTabs, hudIndicator, hudTabs.querySelector(".hud-tab.is-active"));
  moveIndicator(consoleTabs, consoleIndicator, consoleTabs.querySelector(".con-tab.is-active"));
}, { passive: true });

renderHeroAtlas();
renderHudSim("spyglass", false);
renderSlots();
renderInspector(false);
renderManual();
renderConfigBuilder();
setupDownloadWidgets();
setupItemTooltips();
loadReleases();
setupReveals();

requestAnimationFrame(() => {
  moveIndicator(hudTabs, hudIndicator, hudTabs.querySelector(".hud-tab.is-active"));
  moveIndicator(consoleTabs, consoleIndicator, consoleTabs.querySelector(".con-tab.is-active"));
});
