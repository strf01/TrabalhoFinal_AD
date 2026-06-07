FROM nginx:alpine

# 1. Copia os ficheiros HTML (login.html, home.html, etc.) para a raiz do servidor
COPY src/main/resources/templates /usr/share/nginx/html

# 2. Copia o CSS e JS TAMBÉM para a raiz (para o HTML os encontrar facilmente)
#    Em vez de copiar a pasta 'static', copiamos o conteúdo para a raiz
COPY src/main/resources/static/style.css /usr/share/nginx/html/style.css
COPY src/main/resources/static/js /usr/share/nginx/html/js


EXPOSE 80