FROM eclipse-temurin:22-jdk

RUN apt-get update && \
    apt-get install -y \
    libxext6 \
    libxrender1 \
    libxtst6 \
    libxi6 \
    fontconfig && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY Memory.java /app/

RUN javac Memory.java

CMD ["java", "Memory"]
