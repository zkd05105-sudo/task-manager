# Contributing

感谢你关注 TaskManager。这个项目适合作为全栈学习和演示项目使用，欢迎反馈问题、改进文档和优化功能。

## 开发建议

1. 新建分支进行修改。
2. 保持后端、前端和文档描述一致。
3. 不纳入仓库本地环境文件、依赖目录、构建产物或日志。
4. 发布前运行后端和前端构建。
5. 涉及权限、登录、任务 CRUD、Dashboard、资讯和 CSV 导出的修改，请手动验证主流程。

## 本地验证

```bash
cd backend
mvn clean package -DskipTests
```

```bash
cd frontend
npm run build
```

## 安全与隐私

请不要在 Issue、PR、截图或示例数据中公开私人姓名、联系方式、真实邮箱、访问密钥、本机路径或非公开组织信息。

