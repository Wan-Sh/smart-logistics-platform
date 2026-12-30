FROM node:20-alpine AS build
WORKDIR /app
COPY package.json vite.config.js ./
ENV NODE_OPTIONS="--dns-result-order=ipv4first"
RUN npm install --registry=https://mirrors.cloud.tencent.com/npm/ --no-audit --no-fund --maxsockets=3 --loglevel=info
COPY src src
RUN printf '<!doctype html><html><head><meta charset="UTF-8"><title>智能物流运输平台</title></head><body><div id="app"></div><script type="module" src="/src/main.js"></script></body></html>' > index.html && npm run build
FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
