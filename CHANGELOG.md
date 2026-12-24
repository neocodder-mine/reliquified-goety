# Changelog

## 0.5

- Добавлен **Подводный хлыст** на основе Water Whip из Goety. Работает из любой руки по ПКМ; удержание кнопки повторяет взмахи. Не расходует души.
- Прокачка хлыста: урон **4→8**, длина **4→8 блоков**, перезарядка **1,5→1 сек.** Максимальный уровень — **35**, рангов — **5**.
- Модификаторы хлыста: **I ранг** — +2 блока длины под водой; **III ранг** — замедление на 30% на 1,5 сек.; **V ранг** — один дополнительный взмах с 50% урона после успешного подводного попадания.
- Добавлен **Защитный пояс** для слота пояса Curios. Создаёт **3→8 щитов Goety**, которые не исчезают со временем, пока пояс надет. После разрушения последнего щита запас восстанавливается через **120→90 сек.** Не расходует души.
- Максимальный уровень пояса — **35**, рангов — **5**. **I ранг** даёт 3 души за каждый щит, разрушенный атакой существа; огонь и падение души не дают. **III ранг** повышает порог расходования дополнительных щитов на 5 ед. урона. **V ранг** даёт Сопротивление I на 3 сек. после разрушения последнего щита.
- Восстановление пояса сохраняется после перезахода и смерти. Снятие пояса или отключение способности убирает его щиты и запускает восстановление. Щиты от обычного Bulwark Focus не заменяются и не получают бонусы пояса.

## 0.4

- Added support for **Relics 0.12.13**.
- Adapted progression to the new automatic ability scaling system.
- Set the maximum level of **Boots of Swiftness to 35** and **Ghost Cloak to 70**.
- Equipped copies of the same relic now use **the best value for each stat**.
- Replaced the Ghost Breath and Torment mode switches with the standard Relics ability toggle.
- Added migration for existing enabled/disabled settings. Torment continues to charge while its release is disabled.
- Added the **Scalk Mask model**.
- Updated dependencies: **OctoLib 0.6.3.3+** and **NeoForge 21.1.265+** are now required.
