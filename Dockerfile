FROM ubuntu
WORKDIR /app
COPY hello-world.txt .
CMD ["cat","hello-world.txt"]

