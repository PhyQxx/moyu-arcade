# 前台镜像：第一阶段 pnpm install + nuxt generate，第二阶段由 Nginx 托管静态产物。
# 构建上下文为仓库根目录（需要同时访问 frontend/ 与 deploy/nginx.conf）。
# 不使用 BuildKit 专属语法，以便在 BuildKit 缓存异常时回退到旧构建器。
FROM node:22-bookworm-slim AS build
ARG NPM_REGISTRY=https://registry.npmmirror.com
ENV NPM_CONFIG_REGISTRY=${NPM_REGISTRY} \
    NUXT_TELEMETRY_DISABLED=1 \
    CI=true
WORKDIR /app
RUN npm install -g pnpm@11 --registry=${NPM_REGISTRY}
COPY frontend/package.json frontend/pnpm-lock.yaml frontend/pnpm-workspace.yaml ./
RUN pnpm install --frozen-lockfile
COPY frontend/ ./
ARG NUXT_PUBLIC_API_BASE
ARG NUXT_PUBLIC_SITE_URL
ENV NUXT_PUBLIC_API_BASE=${NUXT_PUBLIC_API_BASE} \
    NUXT_PUBLIC_SITE_URL=${NUXT_PUBLIC_SITE_URL}
RUN pnpm generate

FROM nginx:alpine AS runtime
COPY deploy/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build --chown=nginx:nginx /app/.output/public /usr/share/nginx/html
# 构建期校验配置语法（上游地址通过运行时变量解析，此处不依赖 backend 容器）
RUN nginx -t
EXPOSE 80
