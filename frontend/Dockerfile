FROM node:24-alpine AS build
WORKDIR /app/frontend

COPY frontend/package*.json ./
RUN npm ci --no-audit --no-fund

COPY gen/ts /app/gen/ts
COPY frontend/index.html frontend/vite.config.js ./
COPY frontend/src ./src

ARG VITE_API_BASE_URL=http://localhost:8080/gatherbuy/api
ENV VITE_API_BASE_URL=${VITE_API_BASE_URL}
RUN npm run build

FROM caddy:2-alpine
COPY frontend/Caddyfile /etc/caddy/Caddyfile
COPY --from=build /app/frontend/dist /srv
EXPOSE 3000
