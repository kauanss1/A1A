FROM node:20-bookworm-slim AS build
WORKDIR /app

# CAs locais (ex.: inspeção HTTPS do Avast). Sem ficheiros .crt, o npm usa só as CAs da imagem.
COPY certs/ /tmp/extra-certs/
RUN set -e; \
    found=0; \
    for f in /tmp/extra-certs/*.crt; do \
      if [ -f "$f" ]; then \
        found=1; \
        cat "$f" >> /etc/ssl/certs/ca-certificates.crt; \
        cat "$f" >> /etc/ssl/extra-certs.pem; \
      fi; \
    done

# typescript, vite e tailwind estão em devDependencies.
ENV NODE_ENV=development
COPY package.json package-lock.json ./
RUN set -e; \
    if [ -f /etc/ssl/extra-certs.pem ]; then export NODE_EXTRA_CA_CERTS=/etc/ssl/extra-certs.pem; fi; \
    npm install --include=dev --no-audit --no-fund; \
    test -x node_modules/.bin/tsc

COPY . .
RUN set -e; \
    if [ -f /etc/ssl/extra-certs.pem ]; then export NODE_EXTRA_CA_CERTS=/etc/ssl/extra-certs.pem; fi; \
    npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
