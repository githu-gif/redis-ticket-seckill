# Redis 项目长期笔记

## 环境要点
- 本机 JDK: C:\Program Files\Java\jdk1.8.0_291（JAVA_HOME 未全局配置，mvn 需手动指定）
- Maven: D:\BaiduNetdiskDownload\apache-maven-3.8.1\bin\mvn.cmd
- Git: C:\Users\hry\.workbuddy\binaries\PortableGit\versions\<版本号>\cmd\git.exe（版本号会变，用 Glob 查）
- Bash 工具 PATH 损坏（dirname/ls 不可用），系统工具用绝对路径 /c/Windows/System32/xxx.exe 调用

## 仓库信息
- GitHub: https://github.com/githu-gif/redis-ticket-seckill（公开，2026-12-10 创建）
- Gitee: https://gitee.com/huyi612/hm-dianping（remote 名 gitee；凭据已失效待用户重新登录）
- GitHub 凭据存于 Windows 凭据管理器，`git credential fill` 可取，推送可用

## 项目概况
- 原型：黑马点评 hm-dianping（Spring Boot 2.3.12 + Java 8 + MyBatis-Plus + Redis/Redisson）
- 用户将优惠券秒杀重构为演出抢票：seckill.lua 原子秒杀 → Redis Stream 异步下单 → Redisson 锁防重；cancel.lua 取消回滚
- 编译验证：cd 项目目录 && JAVA_HOME=... mvn -q -DskipTests compile
