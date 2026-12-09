# ---------- Etapa 1: compila o Angular ----------
FROM node:20-alpine AS build
WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .
RUN npx ng build --configuration production

# ---------- Etapa 2: Caddy serve os arquivos e faz o HTTPS ----------
FROM caddy:2-alpine
COPY --from=build /app/dist/lar-frontend/browser /srv
COPY Caddyfile /etc/caddy/Caddyfile

EXPOSE 80 443
