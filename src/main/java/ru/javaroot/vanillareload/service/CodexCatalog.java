package ru.javaroot.vanillareload.service;

import org.bukkit.Material;
import ru.javaroot.vanillareload.model.MechanicCard;
import ru.javaroot.vanillareload.model.ModuleId;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class CodexCatalog {

    private final Map<ModuleId, List<MechanicCard>> cards = new EnumMap<>(ModuleId.class);

    public CodexCatalog() {
        cards.put(ModuleId.SPYGLASS, List.of(
                new MechanicCard(Material.SPYGLASS, "&#7CC7E8Сканер целей",
                        "Смотри в подзорную трубу на моба или игрока",
                        "Показывает HP, дистанцию, статы лошади и уровень жителя",
                        List.of("&7Работает в actionbar без спама в чат")),
                new MechanicCard(Material.END_ROD, "&#7CC7E83D-пинг для тимы",
                        "Shift + ЛКМ в прицеле трубы",
                        "Ставит метку света с дистанцией и подсвечивает цель на 8 сек",
                        List.of("&7Видят все союзники в радиусе 64 блоков")),
                new MechanicCard(Material.ECHO_SHARD, "&#7CC7E8Эхо-сканер",
                        "Держи Echo Shard в левой руке и нажми ЛКМ в прицеле",
                        "Ищет врагов и ближайший сундук/руду перед тобой",
                        List.of("&7Тратит 1 осколок эха за скан"))
        ));
        cards.put(ModuleId.GOAT_HORN, List.of(
                new MechanicCard(Material.WOLF_SPAWN_EGG, "&#E6B450Ponder - Зов стаи",
                        "Используй рог Ponder",
                        "Подзывает твоих приручённых волков, кошек и лошадь",
                        List.of("&7Безопасный телепорт на точку рядом")),
                new MechanicCard(Material.GOLDEN_APPLE, "&#6DD17AЗов и Бодрость (Sing / Call)",
                        "Используй рог Sing или Call",
                        "Sing хилит и ускоряет союзников; Call даёт рывок маунту",
                        List.of("&7Поддерживает кольца частиц и кулдауны")),
                new MechanicCard(Material.SPECTRAL_ARROW, "&#7CC7E8Разведка (Seek / Yearn)",
                        "Используй рог Seek или Yearn",
                        "Seek подсвечивает врагов, Yearn слышит руду и спавнеры",
                        List.of("&7Подсказка тепло-холодно без X-ray")),
                new MechanicCard(Material.WHITE_BED, "&#E6B450Покой и сон (Feel / Admire / Dream)",
                        "Используй рог Feel, Admire или Dream",
                        "Feel усмиряет пчёл и отпугивает фантомов; Admire даёт маяк; Dream сбрасывает бессонницу",
                        List.of("&7У каждой из 8 мелодий своя способность"))
        ));
        cards.put(ModuleId.BRUSH, List.of(
                new MechanicCard(Material.CRACKED_STONE_BRICKS, "&#E6B450Реставрация и лут",
                        "ПКМ кистью по треснувшим/замшелым блокам",
                        "3 маха чистят блок и дают шанс выкопать реликвию",
                        List.of("&7Защита от абуза через трекер поставленных блоков")),
                new MechanicCard(Material.ARMADILLO_SCUTE, "&#6DD17AУход за мобами",
                        "ПКМ кистью по броненосцу, черепахе, пчеле или кошке",
                        "Сердечки, снятие агро пчелы и бонус к находке",
                        List.of("&7Работает на кроликах, овцах и питомцах"))
        ));
        cards.put(ModuleId.SNIFFER, List.of(
                new MechanicCard(Material.SNIFFER_EGG, "&#6DD17AБиомные реликвии",
                        "Дай нюхачу копать в разных биомах",
                        "Лес, пустыня, джунгли, тайга и глубина y < 0 дают редкий лут",
                        List.of("&7На глубине есть шанс выкопать Echo Shard")),
                new MechanicCard(Material.ECHO_SHARD, "&#7CC7E8Вспышка находки",
                        "Происходит автоматически при редком дропе",
                        "Звон, искры и уведомление игрокам рядом",
                        List.of("&7Стимулирует строить фермы нюхачей в разных биомах"))
        ));
        cards.put(ModuleId.COPPER_TECH, List.of(
                new MechanicCard(Material.LIGHTNING_ROD, "&#7CC7E8Заряд молнии",
                        "Дождись удара молнии в громоотвод",
                        "Ускоряет рост аметиста и посевов рядом, держит заряд 3 мин",
                        List.of("&7ПКМ слитком меди по заряду даёт опыт и рывок")),
                new MechanicCard(Material.COPPER_BULB, "&#E6B450Анти-фантом лампа",
                        "Включи Copper Bulb рядом с аметистом",
                        "Отпугивает фантомов в радиусе 20 блоков",
                        List.of("&7Тихие фиолетовые частицы без лагов"))
        ));
        cards.put(ModuleId.CAMPFIRE, List.of(
                new MechanicCard(Material.CAMPFIRE, "&#E6B450Тёплый привал",
                        "Постой рядом с горящим костром 4 сек",
                        "Плавный реген и сытость; костёр душ чистит дебаффы",
                        List.of("&7Shift + ПКМ едой раскладывает её на все слоты")),
                new MechanicCard(Material.LIGHT_BLUE_DYE, "&#7CC7E8Цветной дым",
                        "ПКМ любым красителем по костру",
                        "Поднимает цветной дым в небо как ориентир базы",
                        List.of("&7Работает со всеми 16 цветами красителей"))
        ));
        cards.put(ModuleId.BELLS_AMETHYST, List.of(
                new MechanicCard(Material.BELL, "&#E06C75Колокол-дозорный",
                        "Ударь по колоколу на базе или в деревне",
                        "Подсвечивает врагов и рейдеров в радиусе 40 блоков",
                        List.of("&7Тревога приходит всем игрокам рядом")),
                new MechanicCard(Material.AMETHYST_SHARD, "&#7CC7E8Аметистовый компас",
                        "ПКМ осколком аметиста по колоколу",
                        "Привязывает осколок и показывает стрелку до дома без /home",
                        List.of("&7Просто кликни осколком в руке"))
        ));
        cards.put(ModuleId.DECOR, List.of(
                new MechanicCard(Material.ITEM_FRAME, "&#6DD17AНевидимые рамки",
                        "Shift + ПКМ ножницами по рамке с предметом",
                        "Прячет рамку; при снятии предмета она возвращается",
                        List.of("&7Работает и для светящихся рамок")),
                new MechanicCard(Material.FEATHER, "&#7CC7E8Копирование табличек",
                        "ПКМ пером по табличке, Shift + ПКМ по другой",
                        "Мгновенно копирует и вставляет все 4 строки",
                        List.of("&7Уважает приваты WorldGuard"))
        ));
        cards.put(ModuleId.COMPANIONS, List.of(
                new MechanicCard(Material.BONE, "&#6DD17AПоглаживание и защита",
                        "Shift + ПКМ пустой рукой по питомцу",
                        "Сердечки, реген, инфо о HP и запрет случайного урона от хозяина",
                        List.of("&7Работает для волков, кошек и лошадей")),
                new MechanicCard(Material.LEAD, "&#E6B450Поводок на жителя",
                        "ПКМ поводком по жителю",
                        "Удобная перевозка без лодок и рельсов",
                        List.of("&7Отключается в config.yml при желании"))
        ));
        cards.put(ModuleId.FORGOTTEN_MOBS, List.of(
                new MechanicCard(Material.RABBIT_FOOT, "&#6DD17AКроличья лапка",
                        "Держи в левой руке",
                        "Бонус к редкой добыче и меньше урона от падения",
                        List.of("&7Синергия с кистью и рыбалкой")),
                new MechanicCard(Material.PHANTOM_MEMBRANE, "&#7CC7E8Экстренный парашют",
                        "ПКМ мембраной в воздухе при падении",
                        "Тратит 1 мембрану и даёт Slow Falling на 5 сек",
                        List.of("&7Спасает до получения элитр")),
                new MechanicCard(Material.GLOW_BERRIES, "&#E6B450Летучая мышь-разведчик",
                        "ПКМ светящимися ягодами по мыши",
                        "Оставляет след частиц к ближайшей руде или сундуку",
                        List.of("&7А у шлема черепахи бонус скорости в воде"))
        ));
        cards.put(ModuleId.OCEAN, List.of(
                new MechanicCard(Material.GLASS_BOTTLE, "&#7CC7E8Послание в бутылке",
                        "Рыбачь в открытом океане или в грозу",
                        "Редкая книга-свиток с историей и ориентиром",
                        List.of("&7В грозу шанс заметно выше")),
                new MechanicCard(Material.NAUTILUS_SHELL, "&#6DD17AЗов наутилуса",
                        "ПКМ раковиной в руке",
                        "Показывает направление и дистанцию до океана",
                        List.of("&7Идеально для экспедиций"))
        ));
        cards.put(ModuleId.CODEX, List.of(
                new MechanicCard(Material.COMPARATOR, "&#E6B450Личные настройки",
                        "Открой настройки через /vr toggle или кнопку внизу",
                        "Включай и выключай actionbar, звуки, пинги и отдельные модули",
                        List.of("&7Настройки сохраняются в SQLite / MySQL"))
        ));
    }

    public List<MechanicCard> cardsFor(ModuleId id) {
        return cards.getOrDefault(id, List.of());
    }
}
