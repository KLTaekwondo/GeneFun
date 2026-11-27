# GeneFun

让玩家用基因改造作物，再把变异作物做成材料。

一个 Paper 服务端的基因插件：基因直接带效果，没有中间数值层。

## 当前状态

**MVP 已可玩**：毒素基因 → 种下 → 长出来 → 收获 → 吃下中毒。

已验证的数据闭环：

```
物品(PDC) ──种下──> 区块(PDC) ──收获──> 物品(PDC) ──再种──> …
```

## 已实现

| 模块 | 内容 |
|---|---|
| 基因 | 基因组 = 3 位点 × 2 等位，带版本号序列化 |
| 基因库 | 常态 / 剧毒 / 烈毒 / 致幻 |
| 种植 | 右键耕地种下，基因写入区块 PDC |
| 生长 | 取消原版生长，由插件每 2 秒推进一阶段 |
| 收获 | 掉落带同样基因的胡萝卜，数据可继承 |
| 食用 | `PlayerItemConsumeEvent` 里现算效果，命中则施加药水 |
| 命令 | `/genefun give <基因> [数量]` |

## 设计文档

- 已确认规则：[docs/confirm.md](docs/confirm.md)
- 早期设计（含已废止的因子体系）：[docs/design.md](docs/design.md)

> 注意：`confirm.md` 顶部已注明因子体系取消，第 2、4 节仅作历史记录。

## 技术栈

| 项 | 版本 |
|---|---|
| 服务端 | Paper 26.3 |
| Java | 25 |
| 构建 | Maven + shade |

## 构建

```bash
mvn clean package
```

产物：`target/GeneFun-1.0-SNAPSHOT.jar`

## 本地测试

`server/` 目录（已 gitignore）里放了一个本地 Paper 测试服：

```bash
cd server
java -Xms1G -Xmx2G -jar paper-26.3-263.jar nogui
```

插件包复制到 `server/plugins/GeneFun.jar`。

## 许可

待定。
