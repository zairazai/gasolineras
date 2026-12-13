# Imagen para publicar la API en Render.
# Primero se compila TypeScript a JavaScript y después se arma una imagen solo con lo necesario.
FROM node:20-alpine AS compilacion
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY tsconfig.json tsconfig.build.json ./
COPY src src
RUN npm run build

FROM node:20-alpine
ENV NODE_ENV=production
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --omit=dev
COPY --from=compilacion /app/dist dist
# datos: para cargar las gasolineras la primera vez. publico: los logos.
COPY datos datos
COPY publico publico
USER node
CMD ["node", "dist/main-api.js"]
