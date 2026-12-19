# 增量开发约定
- 先看 git status 与相关差异；本地无未提交改动且已配置上游时才用 git pull --ff-only 同步。只读本次所需方法，业务问题查 BUSINESS.md。
- 入口 Main、工作台 Pro、编辑与回收站 Manage、库存 Stock、复勘 Rules、SQLite Ledger、相机 CameraFile/Album、备份 Archive、报表 Report、导入 SheetImport，均在 garage/。
- 单机离线；保留包名、签名、旧账、照片及备份兼容。只做必要改动，不重写无关模块。修改后按影响范围跑断言测试，发布前统一构建验签。区分本地测试与真机验证。
- 只暂存明确文件并检查差异。禁止提交密钥、密码、真实业务数据和照片。发布时更新版本号与 CHANGELOG，按授权推送。默认简短汇报结果、风险及下一步。
