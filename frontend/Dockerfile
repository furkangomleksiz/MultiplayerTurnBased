FROM node:20-alpine
WORKDIR /app
COPY package.json .
COPY package-lock.json* .
RUN npm install
COPY vite.config.ts .
COPY tsconfig.json .
COPY tsconfig.node.json .
COPY index.html .
COPY src ./src
EXPOSE 5173
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]

