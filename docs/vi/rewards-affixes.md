---
title: Phần thưởng & Affixes
description: Thưởng theo tier thời gian, RouletteGUI, RewardSessionGUI và Mythic+ Affixes.
en_url: /rewards-affixes.html
---

## Hệ thống Phần thưởng theo Tier

```yaml
rewards:
  solo-tiers:
    300: 3   # Hoàn thành <= 300s -> 3 lượt quay/rương
    600: 2
    1200: 1
  party-tiers:
    240: 3
    500: 2
    1000: 1
  pool:
    diamonds:
      type: "ITEM"
      value: "DIAMOND:3-8"
      chance: 50.0
      name: "<yellow>Kim Cương Lấp Lánh</yellow>"
    lance:
      type: "MMOITEM"
      value: "SWORD:SILVER_LANCE:1"
      chance: 10.0
      name: "<aqua>Thương Bạc</aqua>"
    cash:
      type: "COMMAND"
      value: "eco give %player% 1000"
      chance: 100.0
      name: "<green>$1,000</green>"
```

- Khi `roulette.enabled: true` trong `config.yml`, người chơi sẽ quay thưởng qua **RouletteGUI** có hiệu ứng trượt slot.
- Khi `roulette.enabled: false`, người chơi mở **RewardSessionGUI** (Rương Bí Ẩn); nếu đóng GUI sớm, toàn bộ rương còn lại sẽ tự động được nhận vào túi đồ.
- `party.reward-share-mode` quy định chia đều (`EQUAL`) hoặc chỉ trưởng nhóm (`LEADER_ONLY`).

### Các `type` phần thưởng hỗ trợ
`ITEM`, `VANILLA_ITEM`, `MMOITEM`, `MYTHIC_ITEM`, `EXP`, `VAULT`, `COMMAND`, `LIFE_ITEM`, `COOLDOWN_RESET`, `COOLDOWN_REDUCE`, và mọi `RewardProvider` tự đăng ký qua API.

## Mythic+ Affixes

Gắn affix trực tiếp trong `arenas/<id>.yml`:

```yaml
affixes:
  - "VOLCANIC"
  - "VAMPIRIC"
```

- `VOLCANIC`: Tỉ lệ tạo vòng lửa cảnh báo dưới chân người chơi và phát nổ sau `delay-ticks`.
- `VAMPIRIC`: Quái hồi máu theo `heal-percentage` sát thương gây ra cho người chơi.
- Có thể đăng ký thêm affix mới qua `DungeonAPI.getAffixRegistry()`.
