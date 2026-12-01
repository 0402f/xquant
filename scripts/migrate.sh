#!/usr/bin/env bash
# ============================================================
# XQuant 数据库版本迁移脚本
# 按版本顺序执行 xquant-server/src/main/resources/sql/ 下以 RTDX_V 开头的
# 版本目录。版本格式: RTDX_V.<年>.<月>.<主版本>_<当月序号>，如 RTDX_V.26.12.0_01
# 每个版本目录内先执行 DDL/ 下全部脚本，再执行 DML/ 下全部脚本（按文件名排序），
# 已执行过的版本记录在 schema_version 表中，不会重复执行。
#
# 用法:
#   ./scripts/migrate.sh              # 执行所有未执行的版本
#   ./scripts/migrate.sh RTDX_V.26.12.0_01   # 只执行指定版本
#
# 环境变量（默认值适配本地开发）:
#   MYSQL_HOST=127.0.0.1  MYSQL_PORT=3306  MYSQL_USER=xquant
#   MYSQL_PASSWORD=change-me  MYSQL_DB=xquant
#   MYSQL_BIN=mysql       # mysql 客户端路径（不在 PATH 时指定完整路径）
# ============================================================
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "$0")" && pwd)
ROOT_DIR=$(dirname "$SCRIPT_DIR")
SQL_ROOT="${SQL_ROOT:-$ROOT_DIR/xquant-server/src/main/resources/sql}"
VERSIONS_DIR="$SQL_ROOT"

MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-xquant}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-change-me}"
MYSQL_DB="${MYSQL_DB:-xquant}"
MYSQL_BIN="${MYSQL_BIN:-mysql}"

if ! command -v "$MYSQL_BIN" >/dev/null 2>&1 && [ ! -x "$MYSQL_BIN" ]; then
  echo "[ERROR] 未找到 mysql 客户端: $MYSQL_BIN"
  echo "        请安装 MySQL 客户端并加入 PATH，或通过 MYSQL_BIN 指定完整路径"
  exit 1
fi

run_sql() {
  MYSQL_PWD="$MYSQL_PASSWORD" "$MYSQL_BIN" \
    -h"$MYSQL_HOST" -P"$MYSQL_PORT" -u"$MYSQL_USER" \
    --default-character-set=utf8mb4 "$MYSQL_DB"
}

echo "[INFO] 目标数据库: $MYSQL_USER@$MYSQL_HOST:$MYSQL_PORT/$MYSQL_DB"

# 迁移记录表（幂等创建）
echo "CREATE TABLE IF NOT EXISTS schema_version (
  version     VARCHAR(50)  NOT NULL COMMENT '版本号，如 RTDX_V.26.12.0_01',
  description VARCHAR(200) DEFAULT NULL,
  executed_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;" | run_sql

TARGET_VERSION="${1:-}"

for version_dir in $(ls -1 "$VERSIONS_DIR" | sort -V); do
  case "$version_dir" in
    RTDX_V*) ;;
    *) continue ;;
  esac
  version_path="$VERSIONS_DIR/$version_dir"
  [ -d "$version_path" ] || continue

  if [ -n "$TARGET_VERSION" ] && [ "$TARGET_VERSION" != "$version_dir" ]; then
    continue
  fi

  sql_count=$(find "$version_path" -name '*.sql' | wc -l | tr -d '[:space:]')
  if [ "$sql_count" = "0" ]; then
    echo "[SKIP] $version_dir 为空目录（无脚本），不记录版本"
    continue
  fi

  executed=$(echo "SELECT COUNT(*) FROM schema_version WHERE version='$version_dir';" | run_sql | tail -n1 | tr -d '[:space:]')
  if [ "$executed" != "0" ]; then
    echo "[SKIP] $version_dir 已执行过"
    continue
  fi

  echo "[RUN ] $version_dir"
  for sub_dir_name in DDL DML; do
    sub_dir="$version_path/$sub_dir_name"
    [ -d "$sub_dir" ] || continue
    for sql_file in "$sub_dir"/*.sql; do
      [ -f "$sql_file" ] || continue
      echo "       - $sub_dir_name/$(basename "$sql_file")"
      run_sql < "$sql_file"
    done
  done

  echo "INSERT INTO schema_version (version, description) VALUES ('$version_dir', 'upgrade scripts executed');" | run_sql
  echo "[DONE] $version_dir"
done

echo "[INFO] 迁移完成"
