# ZClient — мод-клиент для Minecraft 1.21.11 (Fabric)

Современный визуальный чит-клиент в стиле PulseVisuals: красивое меню на **Right Shift**, 29 рабочих модулей, HUD, конфиг с сохранением всех настроек и биндов.

> Клиент-only мод (Fabric Loader + Fabric API). Нужна Java 21.

## Как собрать и запустить

### Требования
- JDK 21 (например, Temurin 21) — проверьте: `java -version`
- Minecraft 1.21.11

### Сборка (.jar)
```bash
./gradlew build
```
Готовый мод: `build/libs/zclient-1.0.0.jar` — положите его в папку `mods/` рядом с Fabric API для 1.21.11.

### Запуск в игре для тестов
```bash
./gradlew runClient
```
На Windows используйте `gradlew.bat`.

## Управление

| Клавиша / действие | Что делает |
|---|---|
| **Right Shift** | Открыть / закрыть меню ZClient |
| ЛКМ по карточке модуля | Вкл / выкл модуль |
| ПКМ по карточке или стрелка `>` | Раскрыть настройки модуля |
| Слайдеры | Тянуть мышью; ПКМ по Mode-пилюле — цикл назад |
| Точка в шапке меню | Сменить акцентный цвет темы (фиолетовый, циан, розовый, зелёный, оранжевый, красный) |
| Кнопка **Reset** | Выключить все модули |
| Перетаскивание шапки | Двигать окно меню (позиция сохраняется) |
| Колесо мыши | Прокрутка списка модулей |
| **Bind** в настройках модуля | Кликнуть → нажать любую клавишу (Esc — сбросить бинд). Бинды работают в игре |

## Модули (29)

**Combat**
- **KillAura** — атака ближайшей сущности: Range, CPS, Only Players, Rotate, Swing, Cooldown
- **TriggerBot** — атака того, что под прицелом
- **AutoClicker** — автоклик Attack/Use при зажатой кнопке

**Movement**
- **Sprint**, **Speed** (Only Ground, Jump Boost), **Fly** (Jetpack / Creative), **NoFall**, **Step**, **AutoJump**

**Player**
- **AutoTotem** — тотем в оффхэнд при низком HP
- **AutoEat** — еда из хотбара при голоде/уроне
- **AutoTool** — лучший инструмент под добываемый блок
- **FastBreak** — ускоренная добыча блоков
- **ChestStealer** — быстрый лут из сундуков

**Render (визуалы как в PulseVisuals)**
- **ESP** — полупрозрачные боксы игроков/мобов сквозь стены + опциональный Glow, цвета и прозрачность настраиваются
- **Tracers** — пунктирные линии к сущностям
- **StorageESP** — подсветка сундуков, шалкеров, печей и др. (у каждого типа свой цвет)
- **ItemESP** — подсветка дропа
- **FullBright**, **NoHurtCam** (без тряски камеры при уроне)
- **Watermark** (FPS / пинг / координаты), **ArrayList**, **ArmorHUD**, **PotionsHUD**, **Crosshair**

**Misc**
- **AntiAFK**, **AutoRespawn**, **Scaffold** (ставит блоки под ногами)

## Конфиг

Все настройки, бинды, тема и позиция окна сохраняются в `config/zclient.json` и подгружаются при запуске.

## Технологии

- Minecraft 1.21.11, Fabric Loader 0.20.1, Fabric API 0.141.7+1.21.11, Loom 1.19-SNAPSHOT
- Официальные Mojang mappings, Java 21
- Рендер визуалов — через `WorldRenderEvents.BEFORE_TRANSLUCENT` и стабильный `RenderTypes.debugFilledBox()`
- Меню — собственный ClickGUI на `GuiGraphics` (скруглённые панели, анимированные свитчи, градиенты, RGB-пикеры)

## Структура кода

```
src/main/java/ru/zclient/
  ZClient.java            — инициализация, тики, рендер-хуки
  core/                   — Module, ModuleManager, Setting (Bool/Slider/Mode/Color)
  gui/ZClientScreen.java  — ClickGUI
  config/ConfigManager    — сохранение/загрузка (Gson)
  modules/{combat,movement,player,render,misc}/
  mixin/NoHurtCamMixin    — отключение тряски камеры
  util/                   — RenderUtil (2D/3D), PlayerUtil
```
