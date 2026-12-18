FROM node:24.11.1-alpine3.22@sha256:2867d550cf9d8bb50059a0fff528741f11a84d985c732e60e19e8e75c7239c43

ENV NODE_ENV=production \
    ODM_HOST=0.0.0.0 \
    ODM_ALLOW_LAN=1 \
    ODM_PORT=8420 \
    ODM_STATE_DIR=/run/odm-runtime

WORKDIR /app
COPY --chown=node:node server.cjs index.html ./
USER node
EXPOSE 8420
CMD ["node", "server.cjs"]
