# 照片导入器（iPhone → 画廊）

把 iPhone 相册里的照片批量导入站点「画廊」：自动读取拍摄日期、只挑指定年份、HEIC 自动转 JPG、逐张上传并创建照片记录，重复运行自动跳过已导入的照片。

## 先决条件

- Windows 电脑已安装 Node.js 18+
- 首次使用先安装依赖（在 `scripts/photo-importer` 目录下执行一次）：

```bash
npm install --registry=https://registry.npmmirror.com
```

## 第一步：把 iPhone 照片拷到电脑

iPhone 用 USB 连接电脑并「信任此电脑」后：

1. 打开「此电脑」→ 找到 **Apple iPhone** → **Internal Storage** → **DCIM**
2. 里面是按月份命名的文件夹（如 `202601__`、`202611__`）
3. 把需要的月份文件夹复制到电脑，例如 `D:\iphone-import`（2026 年的照片就是 `2026xx__` 系列文件夹）

## 第二步（可选）：预处理整理

从 iPhone 直接拷出的文件夹可以先用 prepare 整理：按「年-月」分桶、HEIC 转 JPG、提取 EXIF 拍摄日期/GPS，生成 `manifest.json` 元数据清单。

```bash
node prepare.mjs --src D:\iphone-import\raw\2026 --out D:\iphone-import\processed
```

输出结构：

```
D:\iphone-import\processed\
  2026-01\  (照片)
  2026-02\
  ...
  manifest.json   (每张照片的 shotDate / gps / 来源)
```

## 第三步：运行导入

```bash
cd scripts/photo-importer
node import.mjs --dir D:\iphone-import\processed --year 2026 --base http://localhost:5173
```

目录下有 `manifest.json` 时会直接使用其中的拍摄日期（不再依赖图片 EXIF），拍摄日期自动填入照片记录。

- 会提示输入后台账号密码（默认账号 `admin`，也可用环境变量 `XQ_PASS` 传入密码）
- 默认连接 `http://localhost:5173`（本地开发），部署上线后用 `--base https://your-domain.com` 指定站点地址
- 导入完成的照片会出现在后台「相册管理」，拍摄日期已自动填好，补充标题/地点即可

## 常用参数

| 参数 | 说明 |
|---|---|
| `--dir <文件夹>` | 照片目录（必填） |
| `--year 2026` | 只导入该年份拍摄的照片（默认今年） |
| `--base <地址>` | 站点地址，默认 `http://localhost:5173` |
| `--limit <N>` | 最多导入 N 张（试跑用） |
| `--dry-run` | 只预览筛选结果，不上传 |
| `--concurrency 2` | 并发上传数，默认 2 |
| `--user admin` | 后台用户名 |

## 说明

- iPhone 默认 HEIC 格式，脚本自动转为 JPG 再上传（浏览器可直接显示）
- 拍摄日期来自照片 EXIF；没有 EXIF 时用文件修改时间
- 已导入记录保存在照片目录下的 `.xquant-imported.json`，**每次同步重复运行同一命令即可**，已导入的自动跳过
- Live Photo 的视频部分（.MOV）不会导入
- GPS 地点暂未自动反查，可在后台手动填写；后续可接高德逆地理编码自动补全
