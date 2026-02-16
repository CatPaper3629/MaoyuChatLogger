# MaoyuChatLogger

一个功能完整的 Minecraft 服务器聊天记录插件，支持 Spigot/Paper 1.21.11，具有热重载功能和多种数据库支持。

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/java-17-orange.svg)](https://www.oracle.com/java/)
[![Spigot](https://img.shields.io/badge/spigot-1.21.11-red.svg)](https://www.spigotmc.org/)

---

## ✨ 功能特性

- 📝 **聊天记录**: 自动记录玩家所有聊天消息
- 🔄 **热重载**: 支持运行时重载配置，无需重启服务器
- 💾 **多数据库支持**: 支持 MySQL 和 SQLite 两种数据库
- 🔍 **查询功能**: 按玩家名称查询历史聊天记录
- 📊 **统计信息**: 查看总记录数和玩家统计
- 🎨 **彩色消息**: 完全自定义的消息颜色和格式
- 🔐 **权限系统**: 完善的权限管理
- ⚡ **异步处理**: 异步记录，不影响服务器性能
- 🌍 **多服务器**: 支持区分不同服务器的聊天记录

---

## 📦 安装方法

### 方式一：下载安装

1. 从 Releases 下载最新版本的 JAR 文件
2. 将 JAR 文件放入服务器的 `plugins/` 文件夹
3. 重启服务器或使用插件管理器加载插件
4. 配置 `plugins/MaoyuChatLogger/config.yml`
5. 重载插件: `/maoyu reload`

### 方式二：自行编译

```bash
# Windows
mvnw.cmd clean package

# Linux/Mac
./mvnw clean package
```

编译完成后，JAR 文件位于 `target/MaoyuChatLogger-1.0.0.jar`

---

## ⚙️ 配置说明

### config.yml

```yaml
# 数据库配置
database:
  type: "sqlite"  # 数据库类型: mysql 或 sqlite
  mysql:
    host: "localhost"        # MySQL 主机地址
    port: 3306               # MySQL 端口
    database: "minecraft"    # 数据库名称
    username: "root"         # 用户名
    password: ""             # 密码
    pool-size: 10            # 连接池大小
  sqlite:
    file: "plugins/MaoyuChatLogger/chat.db"  # SQLite 文件路径

# 插件设置
settings:
  log-public-chat: true       # 是否记录公共聊天
  log-private-messages: true  # 是否记录私聊消息
  log-commands: false         # 是否记录命令
  max-log-days: 30           # 最大保留天数
  auto-cleanup: true          # 是否自动清理过期记录

# 查询设置
query:
  max-results: 100            # 查询最大结果数
  time-format: "yyyy-MM-dd HH:mm:ss"  # 时间显示格式
```

### messages.yml

自定义所有插件消息，支持颜色代码（`&` 前缀）和占位符。

---

## 🎮 命令使用

### 主命令

| 命令 | 说明 | 权限 |
|------|------|------|
| `/maoyu help` | 显示帮助信息 | `maoyuchatlogger.use` |
| `/maoyu reload` | 重载插件配置 | `maoyuchatlogger.reload` |
| `/maoyu query <玩家> [数量]` | 查询聊天记录 | `maoyuchatlogger.query` |
| `/maoyu stats` | 显示统计信息 | `maoyuchatlogger.stats` |

### 别名

- `/mcl`
- `/chatlog`

### 命令示例

```
# 查看帮助
/maoyu help

# 重载配置
/maoyu reload

# 查询玩家聊天记录（默认 100 条）
/maoyu query Steve

# 查询玩家聊天记录（指定 50 条）
/maoyu query Steve 50

# 查看统计信息
/maoyu stats
```

---

## 🔐 权限说明

| 权限节点 | 说明 | 默认 |
|----------|------|------|
| `maoyuchatlogger.*` | 所有权限 | - |
| `maoyuchatlogger.use` | 使用主命令 | true |
| `maoyuchatlogger.reload` | 重载配置 | op |
| `maoyuchatlogger.query` | 查询聊天记录 | op |
| `maoyuchatlogger.stats` | 查看统计信息 | true |

---

## 💾 数据库配置

### MySQL 配置

1. 创建数据库:
```sql
CREATE DATABASE minecraft CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 创建用户（可选）:
```sql
CREATE USER 'minecraft'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON minecraft.* TO 'minecraft'@'localhost';
FLUSH PRIVILEGES;
```

3. 修改 config.yml:
```yaml
database:
  type: "mysql"
  mysql:
    host: "localhost"
    port: 3306
    database: "minecraft"
    username: "minecraft"
    password: "your_password"
```

### SQLite 配置

SQLite 是默认配置，无需额外设置，插件会自动创建数据库文件。

---

## 📊 数据库表结构

```sql
CREATE TABLE chat_logs (
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    player_uuid VARCHAR(36) NOT NULL,
    player_name VARCHAR(32) NOT NULL,
    message TEXT NOT NULL,
    chat_type VARCHAR(20) DEFAULT 'PUBLIC',
    server_name VARCHAR(64),
    world_name VARCHAR(64),
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- MySQL 索引
CREATE INDEX idx_player ON chat_logs(player_uuid);
CREATE INDEX idx_time ON chat_logs(timestamp);
```

---

## 🛠️ 开发构建

### 前置要求

- Java 17 或更高版本
- Maven 3.6+（或使用 Maven Wrapper）

### 构建步骤

```bash
# 克隆仓库
git clone https://github.com/CatPaper3629/maoyuchat-logger.git
cd maoyuchat-logger

# 使用 Maven Wrapper 构建（推荐）
./mvnw.cmd clean package

# 或使用系统 Maven
mvn clean package
```

构建产物位于 `target/MaoyuChatLogger-1.0.0.jar`

---

## 📝 依赖项

- Spigot API 1.21.11-R0.1-SNAPSHOT
- MySQL Connector Java 8.0.33

---

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

### 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

---

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

---

## 📞 联系方式

- **项目主页**: [GitHub Repository](https://github.com/CatPaper3629/maoyuchat-logger)
- **问题反馈**: [Issues](https://github.com/CatPaper3629/maoyuchat-logger/issues)

---

## 🙏 致谢

感谢以下开源项目：

- [SpigotMC](https://www.spigotmc.org/)
- [PaperMC](https://papermc.io/)

---

<div align="center">

**如果这个插件对你有帮助，请给一个 ⭐️ Star！**

Made with ❤️ by MaoYu Team

</div>