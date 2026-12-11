# PageTick 上传与推送到 GitHub 操作记录

本文档记录将本地 Android 项目 **PageTick** 初始化并推送至 GitHub 仓库的完整流程、后续日常推送命令以及本次遇到的常见问题排查方法，方便日后查阅或在新项目中复用。

---

## 一、本次上传归档信息

- **日期**：2026-12-11
- **本地项目目录**：`d:\WorkSpace\PageTick`
- **GitHub 仓库主页**：https://github.com/bcb12365/PageTick
- **远程地址（SSH）**：`git@github.com:bcb12365/PageTick.git`
- **主分支**：`main`
- **首次提交记录**：`db9c8e7` — `feat: initial PageTick Android flip clock and focus app`（共 63 个文件，已通过 `.gitignore` 自动排除 `local.properties`、`.gradle` 与 `app/build` 构建产物）

---

## 二、前置检查

1. **在 GitHub 新建空仓库**
   - 打开 GitHub 右上角 **`+` → `New repository`**，填写仓库名（如 `PageTick`）。
   - **不要勾选** `Add a README file`、`.gitignore` 或 `License`，保持为空仓库以避免首次推送产生历史冲突。
2. **确认 `.gitignore` 规则**
   - 确保项目根目录 `.gitignore` 和 `app/.gitignore` 已排除：
     - `local.properties`（包含本机 Android SDK 路径，不应上传）
     - `.gradle`、`/build`、`app/build`（体积较大的编译缓存与 APK 产物）

---

## 三、配置 GitHub SSH 免密认证（每台电脑只需配置一次）

相比 HTTPS（每次可能弹出浏览器授权窗口或受代理/终端会话影响），SSH 公私钥认证更稳定、支持命令行一键免密推送。

1. **查看本机是否已有 SSH 公钥**（PowerShell）：
   ```powershell
   Get-Content "$env:USERPROFILE\.ssh\id_ed25519.pub"
   ```
   *(若尚无密钥，可执行 `ssh-keygen -t ed25519 -C "你的邮箱"` 生成。)*

2. **将公钥添加到 GitHub**：
   - 浏览器打开 https://github.com/settings/ssh/new
   - 若弹出 **Confirm access（sudo mode）** 二次验证页面，可选择 **Use GitHub Mobile** 或点击下方的 **Use your password** 输入登录密码验证。
   - **Title**：填写便于区分的设备名（本次填写为 `mypc`）。
   - **Key type**：保持默认的 **`Authentication Key`**（不要选成 Signing Key）。
   - **Key**：完整粘贴 `id_ed25519.pub` 的整行内容，点击绿色按钮 **`Add SSH key`** 保存。

3. **验证 SSH 认证是否生效**：
   ```powershell
   ssh -T -o StrictHostKeyChecking=accept-new git@github.com
   ```
   出现 `Hi bcb12365! You've successfully authenticated...` 即表示配置成功。

---

## 四、首次初始化并推送到 GitHub

在项目根目录 `d:\WorkSpace\PageTick` 打开 PowerShell 或 Android Studio 底部 Terminal，依次执行：

```powershell
# 1. 初始化本地 Git 仓库并指定默认分支为 main
git init -b main

# 2. 配置当前仓库的提交者身份信息（也可加 --global 全局生效）
git config user.name "bcb12365"
git config user.email "bcb12365@users.noreply.github.com"

# 3. 关联 GitHub 远程仓库（推荐 SSH 地址）
git remote add origin git@github.com:bcb12365/PageTick.git

# 4. 暂存全部代码并检查将要提交的文件列表
git add -A
git status --short

# 5. 创建首次提交
git commit -m "feat: initial PageTick Android flip clock and focus app"

# 6. 推送到远程 main 分支并建立上游追踪关系
git push -u origin main
```

如果此前关联的是 HTTPS 地址，想切换为 SSH 地址，可执行：
```powershell
git remote set-url origin git@github.com:bcb12365/PageTick.git
```

---

## 五、日常更新代码的推送步骤

后续修改代码或新增功能（例如第二阶段的桌面小组件、悬浮时钟）后，只需执行以下 4 条命令：

```powershell
# 查看改动文件
git status

# 暂存所有改动
git add -A

# 提交并写明本次修改内容
git commit -m "feat: 说明本次新增或修复的内容"

# 推送到 GitHub
git push
```

---

## 六、本次排错经验速查

| 遇到的问题 | 原因分析 | 解决方法 |
| :--- | :--- | :--- |
| **`Host key verification failed`** | 首次通过 SSH 连接 `github.com`，`known_hosts` 尚未记录其指纹 | 执行 `ssh -T -o StrictHostKeyChecking=accept-new git@github.com` 自动写入指纹 |
| **HTTPS 推送长时间卡住无输出** | 后台非交互终端无法弹出 `git-credential-manager` 的桌面登录授权窗 | 在可见桌面终端（如 Android Studio Terminal）运行，或直接改用 **SSH 地址**推送 |
| **`git@github.com: Permission denied (publickey)`** | GitHub 账号下未保存对应公钥，或保存为了 Signing Key | 访问 `https://github.com/<用户名>.keys` 检查是否非空；在 SSH Keys 页面确认类型为 `Authentication Key` 且指纹一致，可用 `ssh -v -T git@github.com` 查看调试日志 |

---

## 七、发布 GitHub Release（挂载可安装 APK）

`git push` 只会上传源代码（`build/` 目录被 `.gitignore` 忽略），如果希望在仓库右侧 **Releases** 栏发布版本并提供手机可直接下载的 `.apk` 安装包，按下面两步操作：

### 1. 打版本标签（Tag）并推送到 GitHub
```powershell
# 创建带注释的版本标签（如 v1.0.0）
git tag -a v1.0.0 -m "Release v1.0.0: PageTick 初始版本"

# 将标签推送到 GitHub
git push origin v1.0.0
```

### 2. 在 GitHub 网页创建 Release 并上传 APK
1. 打开仓库右侧 **Releases → Create a new release**（或直接访问 `https://github.com/bcb12365/PageTick/releases/new?tag=v1.0.0`）。
2. **Choose a tag**：选择刚推送的 `v1.0.0`。
3. **Release title**：填写版本标题（例如 `PageTick v1.0.0`）。
4. **Describe this release**：填写本版本更新日志（可点 **Generate release notes** 自动生成）。
5. **Attach binaries**：把本地编译好的 APK（`app\build\outputs\apk\debug\PageTick-v1.0.0.apk`）拖拽到虚线框内上传。
6. 勾选 **Set as the latest release**，点击绿色按钮 **`Publish release`** 即可完成发布！

