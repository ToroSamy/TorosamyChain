# TorosamyChain

连锁挖矿、连锁伐木、连锁收获与连锁种植插件，每种玩法都可独立开关并单独配置权限。

## 功能特性

- 四类连锁互不干扰：伐木（斧）、挖矿（镐）、收获（锄）、种植（种子）。
- 每种玩法可独立开关：`/chain logging`、`/chain mining`、`/chain farming`、`/chain plant`。
- 每种玩法可单独配置是否启用、所需权限、禁用世界、是否需要潜行触发。
- 方块与工具分别做权限前缀校验，支持按材质/工具精确授权，或用 `*` 放行全部。
- 连锁任务由后台任务分片执行（每 tick 最多处理约 3 毫秒），避免一次破坏大量方块造成卡顿。
- 伐木会连带清理树叶，并支持红树、绯红/诡异菌柄等特殊树干。
- 收获只处理成熟作物（甘蔗单独处理），并保留耕地。
- 种植只识别 `seed` 列表中的种子，并按株消耗手持种子。
- `/chain disable` 可一次性关闭所有玩家的连锁开关。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（使用 paper-api 编译） |
| 前置插件 | TorosamyCore（必需） |

## 安装

1. 将 TorosamyCore 放入 `plugins/` 并启动一次服务端。
2. 将 `TorosamyChain.jar` 放入 `plugins/`。
3. 启动服务端，插件会在 `plugins/TorosamyChain/` 生成 `config.yml` 与 `lang.yml`。
4. 为玩家分配玩法权限与方块/工具权限前缀（见下方权限表）。

## 指令

| 指令 | 说明 | 所需权限 |
| --- | --- | --- |
| `/chain logging` | 开关连锁伐木 | `torosamychain.logging` |
| `/chain mining` | 开关连锁挖矿 | `torosamychain.mining` |
| `/chain farming` | 开关连锁收获 | `torosamychain.farming` |
| `/chain plant` | 开关连锁种植 | `torosamychain.plant` |
| `/chain reload` | 重载配置文件 | `torosamychain.reload` |
| `/chain disable` | 关闭所有玩家的连锁开关 | `torosamychain.disable` |

## 权限

| 权限节点 | 说明 | 默认 |
| --- | --- | --- |
| `torosamychain.logging` | 使用连锁伐木（同时是 `logging` 段的启用权限） | `op` |
| `torosamychain.mining` | 使用连锁挖矿（同时是 `mining` 段的启用权限） | `op` |
| `torosamychain.farming` | 使用连锁收获（同时是 `farming` 段的启用权限） | `op` |
| `torosamychain.plant` | 使用连锁种植（同时是 `plant` 段的启用权限） | `op` |
| `torosamychain.reload` | 重载配置文件 | `op` |
| `torosamychain.disable` | 关闭所有玩家的连锁开关 | `op` |
| `torosamychain.block.<材质>` / `torosamychain.block.*` | 允许连锁破坏该材质方块（前缀由 `block-break-permission-prefix` 决定） | `op` |
| `torosamychain.tool.<工具>` / `torosamychain.tool.*` | 允许使用该工具触发连锁（前缀由 `use-tool-permission-prefix` 决定） | `op` |
| `torosamychain.seed.<方块>` / `torosamychain.seed.*` | 允许点击该方块触发连锁种植（前缀由 `plant-seed-permission-prefix` 决定） | `op` |

以上权限均未在 `plugin.yml` 中声明，因此默认仅 OP 拥有，请通过权限组插件显式分配。

## 配置文件

插件运行时生成的文件：

- `plugins/TorosamyChain/config.yml`：连锁玩法与权限前缀
- `plugins/TorosamyChain/lang.yml`：开关与重载提示文本

`config.yml` 示例：

```yaml
mining:
  enable: true
  permission: torosamychain.mining
  disable-world: []
  sneaking: false

block-break-permission-prefix: torosamychain.block
use-tool-permission-prefix: torosamychain.tool
plant-seed-permission-prefix: torosamychain.seed

special-trees:
  - "MANGROVE_WOOD"
  - "MANGROVE_LOG"
seed:
  - "WHEAT_SEEDS"
  - "CARROT"
  - "POTATO"
  - "BEETROOT_SEEDS"
```

- `farming` / `mining` / `logging` / `plant` 四段的字段一致：`enable` 是否启用、`permission` 触发所需权限、`disable-world` 禁用世界列表、`sneaking` 是否必须潜行才能触发。
- `special-trees`：额外识别为树干的材质（默认值之外）。
- `seed`：允许触发连锁种植的种子材质。
- `stone`：石类方块列表，当前版本未参与连锁判定，属于保留配置。

## 常见问题

**Q：开关都开了还是没连锁？**
需要同时满足：该玩法 `enable: true`；玩家拥有玩法权限（如 `torosamychain.mining`）、方块权限 `torosamychain.block.<方块名小写>` 与工具权限 `torosamychain.tool.<工具名小写>`；所在世界不在 `disable-world` 中；`sneaking: true` 时需要潜行。

**Q：为什么需要两组额外权限？**
触发前代码会分别校验方块权限前缀和手持工具权限前缀，任一不通过都不会连锁，用 `torosamychain.block.*` 与 `torosamychain.tool.*` 可一次性放行。

**Q：重启后玩家的开关会保留吗？**
不会。开关只保存在内存中，玩家进服时四类玩法默认全部关闭，需要重新用指令开启。

**Q：连锁种植为什么总是长小麦？**
当前实现的种植逻辑固定放置小麦作物，`seed` 列表只决定哪些手持物品可以触发连锁。

**Q：收获会破坏未成熟的作物吗？**
不会，只有达到最大生长阶段的作物会被收获，甘蔗按固定规则处理。
